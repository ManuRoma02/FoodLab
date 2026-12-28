package com.example.ui

import com.example.data.FoodItem
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

object SearchOptimizer {
    /**
     * Reversible hot-path switch (analogous to FAST_ANYTHING_DISABLE).
     * When true, uses zero-regex single-pass folding, cached food profiles,
     * thread-local Levenshtein buffers with prefix/suffix/row-min pruning,
     * and allocation-free ranking.
     */
    @Volatile
    var fastPathEnabled: Boolean = true

    private val WHITESPACE_REGEX = Regex("\\s+")
    private val DIACRITICS_REGEX = Regex("\\p{M}")
    private val NON_ALPHANUMERIC_REGEX = Regex("[^a-z0-9]")
    private val APOSTROPHE_REGEX = Regex("['\u2018\u2019`]")
    private val GENERIC_BRANDS = setOf("generic", "custom", "openfoodfacts", "crea", "generico")

    // Common Italian food synonyms, abbreviations, and colloquial search terms
    private val SYNONYMS: Map<String, String> = mapOf(
        "evoo" to "olio extravergine oliva",
        "evo" to "olio extravergine oliva",
        "crudo" to "prosciutto crudo",
        "cotto" to "prosciutto cotto",
        "fesa" to "fesa tacchino",
        "parmigiano" to "parmigiano reggiano",
        "grana" to "grana padano",
        "fiocchi" to "fiocchi latte",
        "albume" to "albume uovo",
        "albumi" to "albume uovo",
        "bresaola" to "bresaola valtellina",
        "mac" to "mcdonald",
        "mc" to "mcdonald",
        "bk" to "burger king",
        "kfc" to "kentucky chicken"
    )

    // Category-to-format mappings for semantic Italian food searches (e.g. "pasta" matches "spaghetti", "penne", etc.)
    val CATEGORY_SHAPES: Map<String, Set<String>> = mapOf(
        "pasta" to setOf(
            "spaghetti", "spaghettini", "spaghettoni", "penne", "pennette", "fusilli", "farfalle",
            "rigatoni", "tortiglioni", "maccheroni", "tagliatelle", "bavette", "linguine",
            "sedanini", "sedani", "ditalini", "bucatini", "orecchiette", "lasagne", "gnocchi",
            "ravioli", "tortellini", "vermicelli", "pappardelle", "fettuccine", "cannelloni",
            "mezze maniche", "paccheri", "calamarata", "caserecce", "trofie", "pici", "garganelli",
            "strozzapreti", "capellini", "ziti", "mafaldine", "anellini", "stelline", "maltagliati"
        ),
        "biscotti" to setOf(
            "frollini", "savoiardi", "gocciole", "pan di stelle", "tarallucci", "abbracci",
            "nascondini", "baiocchi", "macine", "campagnole", "batticuori", "spicchi di sole",
            "ritornelli", "galletti", "rigoli", "molinetti", "cuoricini", "krumiri", "amaretti",
            "cantucci", "wafer", "oro saiwa", "biscotto", "frollino"
        ),
        "biscotto" to setOf(
            "frollini", "savoiardi", "gocciole", "pan di stelle", "tarallucci", "abbracci",
            "nascondini", "baiocchi", "macine", "campagnole", "batticuori", "spicchi di sole",
            "ritornelli", "galletti", "rigoli", "molinetti", "cuoricini", "krumiri", "amaretti",
            "cantucci", "wafer", "oro saiwa"
        ),
        "cereali" to setOf(
            "muesli", "granola", "corn flakes", "avena", "fiocchi", "porridge", "cheerios", "special k"
        ),
        "riso" to setOf(
            "basmati", "carnaroli", "arborio", "vialone", "roma", "originario", "parboiled",
            "venere", "rosso", "integrale", "risotto"
        ),
        "pane" to setOf(
            "ciabatta", "baguette", "rosetta", "focaccia", "piadina", "toast", "pancarre",
            "pan bauletto", "michetta", "sfilatino"
        )
    )

    val ITALIAN_STOPWORDS: Set<String> = setOf(
        "il", "lo", "la", "i", "gli", "le",
        "un", "uno", "una", "un'",
        "di", "del", "dello", "della", "dei", "degli", "delle",
        "a", "ad", "al", "allo", "alla", "ai", "agli", "alle",
        "da", "dal", "dallo", "dalla", "dai", "dagli", "dalle",
        "in", "nel", "nello", "nella", "nei", "negli", "nelle",
        "con", "col", "coi",
        "su", "sul", "sullo", "sulla", "sui", "sugli", "sulle",
        "per", "tra", "fra",
        "e", "ed", "o", "od"
    )

    private val SYNONYM_TOKENS: Map<String, List<String>> = SYNONYMS.mapValues { (_, v) ->
        v.split(WHITESPACE_REGEX).filter { it.isNotBlank() }
    }

    private class PreparedCategory(shapes: Set<String>) {
        val exactWords: HashSet<String> = HashSet<String>(shapes.size * 2).apply {
            for (s in shapes) {
                if (!s.contains(' ')) add(s)
            }
        }
        val allShapes: Array<String> = shapes.toTypedArray()
    }

    private val PREPARED_CATEGORIES: Map<String, PreparedCategory> = CATEGORY_SHAPES.mapValues { (_, v) ->
        PreparedCategory(v)
    }

    private val CATEGORY_SHAPE_NEEDLES: Map<String, List<String>> = CATEGORY_SHAPES.mapValues { (_, shapes) ->
        shapes.map { escapeForLikeLegacy(it) }
    }

    private class TextProfile(
        val raw: String,
        val lowerRaw: String,
        val norm: String,
        val compact: String,
        val words: List<String>,
        val alnum: String
    )

    private const val PROFILE_CACHE_MAX = 20_000
    private val textProfileCache = ConcurrentHashMap<String, TextProfile>(4096)

    private val levenshteinScratch = ThreadLocal.withInitial { IntArray(64) }

    fun normalizeQuery(query: String): String {
        if (!fastPathEnabled) return WHITESPACE_REGEX.replace(query.trim(), " ")
        return normalizeQueryFast(query)
    }

    private fun normalizeQueryFast(query: String): String {
        val len = query.length
        var start = 0
        while (start < len && query[start] <= ' ') start++
        var end = len
        while (end > start && query[end - 1] <= ' ') end--
        if (start == end) return ""

        var needsBuild = start > 0 || end < len
        if (!needsBuild) {
            var prevSpace = false
            for (i in start until end) {
                val ch = query[i]
                if (isRegexWhitespace(ch)) {
                    if (ch != ' ' || prevSpace) {
                        needsBuild = true
                        break
                    }
                    prevSpace = true
                } else {
                    prevSpace = false
                }
            }
        }
        if (!needsBuild) return query

        val sb = StringBuilder(end - start)
        var inSpace = false
        for (i in start until end) {
            val ch = query[i]
            if (isRegexWhitespace(ch)) {
                if (!inSpace) {
                    sb.append(' ')
                    inSpace = true
                }
            } else {
                sb.append(ch)
                inSpace = false
            }
        }
        return sb.toString()
    }

    private fun isRegexWhitespace(ch: Char): Boolean {
        return ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r' || ch == '\u000B' || ch == '\u000C'
    }

    fun expandTokens(rawQuery: String): List<String> {
        if (!fastPathEnabled) return expandTokensLegacy(rawQuery)
        if (rawQuery.isEmpty()) return emptyList()

        // Fast single-pass tokenizer if all chars are ASCII/Latin-1 (falls back for rare >U+00FF)
        var hasExtendedUnicode = false
        for (i in rawQuery.indices) {
            val ch = rawQuery[i]
            if (ch >= '\u0100' && ch != '\u2019') {
                hasExtendedUnicode = true
                break
            }
        }
        if (hasExtendedUnicode) return expandTokensLegacy(rawQuery)

        val expanded = ArrayList<String>(6)
        val tokenBuf = StringBuilder(16)
        for (i in rawQuery.indices) {
            val ch = rawQuery[i]
            if (isTokenDelimiter(ch)) {
                if (tokenBuf.isNotEmpty()) {
                    emitExpandedToken(tokenBuf.toString(), expanded)
                    tokenBuf.setLength(0)
                }
            } else {
                tokenBuf.append(foldLatin1Lower(ch))
            }
        }
        if (tokenBuf.isNotEmpty()) {
            emitExpandedToken(tokenBuf.toString(), expanded)
        }
        return expanded
    }

    private fun isTokenDelimiter(ch: Char): Boolean {
        return ch <= ' ' || ch == '/' || ch == '-' || ch == '.' || ch == ',' || ch == '\'' || ch == '\u2018' || ch == '\u2019' || ch == '`'
    }

    private fun emitExpandedToken(token: String, out: MutableList<String>) {
        val synTokens = SYNONYM_TOKENS[token]
        if (synTokens != null) {
            out.addAll(synTokens)
        } else {
            out.add(token)
        }
    }

    private fun expandTokensLegacy(rawQuery: String): List<String> {
        val sanitized = rawQuery
            .replace('/', ' ')
            .replace('-', ' ')
            .replace('.', ' ')
            .replace(',', ' ')
            .replace('\'', ' ')
            .replace('\u2018', ' ')
            .replace('\u2019', ' ')
            .replace('`', ' ')
        val norm = normalizeDiacriticsLegacy(WHITESPACE_REGEX.replace(sanitized.trim(), " ")).lowercase(Locale.ROOT)
        val tokens = norm.split(WHITESPACE_REGEX).filter { it.isNotBlank() }
        val expanded = mutableListOf<String>()
        for (t in tokens) {
            val syn = SYNONYMS[t]
            if (syn != null) {
                expanded.addAll(syn.split(WHITESPACE_REGEX).filter { it.isNotBlank() })
            } else {
                expanded.add(t)
            }
        }
        return expanded
    }

    fun searchTokens(rawQuery: String): List<String> {
        val tokens = expandTokens(rawQuery)
        if (!fastPathEnabled) {
            val content = tokens.filter { token ->
                token !in ITALIAN_STOPWORDS && (token.length >= 2 || token.all { it.isDigit() })
            }
            return content.ifEmpty { tokens }
        }
        if (tokens.isEmpty()) return tokens
        val content = ArrayList<String>(tokens.size)
        for (i in tokens.indices) {
            val token = tokens[i]
            if (token !in ITALIAN_STOPWORDS && (token.length >= 2 || isAllDigits(token))) {
                content.add(token)
            }
        }
        return if (content.isEmpty()) tokens else content
    }

    private fun isAllDigits(s: String): Boolean {
        for (i in s.indices) {
            if (!s[i].isDigit()) return false
        }
        return true
    }

    fun tokenSqlVariants(token: String): List<String> {
        val clean = escapeForLike(token)
        val norm = escapeForLike(normalizeDiacritics(token))
        if (!fastPathEnabled) {
            val variants = linkedSetOf(clean, norm)

            val target = if (norm.isNotBlank()) norm else clean
            if (target.endsWith("e")) {
                val base = target.dropLast(1)
                variants.add("${base}è")
                variants.add("${base}é")
            } else if (target.endsWith("u")) {
                val base = target.dropLast(1)
                variants.add("${base}ù")
                variants.add("${base}ú")
            } else if (target.endsWith("a")) {
                val base = target.dropLast(1)
                variants.add("${base}à")
                variants.add("${base}á")
            } else if (target.endsWith("i")) {
                val base = target.dropLast(1)
                variants.add("${base}ì")
                variants.add("${base}í")
            } else if (target.endsWith("o")) {
                val base = target.dropLast(1)
                variants.add("${base}ò")
                variants.add("${base}ó")
            }
            return variants.filter { it.isNotBlank() }
        }

        val variants = ArrayList<String>(4)
        if (clean.isNotBlank()) variants.add(clean)
        if (norm.isNotBlank() && norm != clean) variants.add(norm)

        val target = if (norm.isNotBlank()) norm else clean
        if (target.isNotEmpty()) {
            val last = target[target.length - 1]
            val accent1: Char
            val accent2: Char
            when (last) {
                'e' -> { accent1 = 'è'; accent2 = 'é' }
                'u' -> { accent1 = 'ù'; accent2 = 'ú' }
                'a' -> { accent1 = 'à'; accent2 = 'á' }
                'i' -> { accent1 = 'ì'; accent2 = 'í' }
                'o' -> { accent1 = 'ò'; accent2 = 'ó' }
                else -> return variants
            }
            val base = target.substring(0, target.length - 1)
            val v1 = base + accent1
            val v2 = base + accent2
            if (v1 !in variants) variants.add(v1)
            if (v2 !in variants) variants.add(v2)
        }
        return variants
    }

    fun cacheKey(query: String): String {
        if (!fastPathEnabled) return WHITESPACE_REGEX.replace(query.trim(), " ").lowercase(Locale.ROOT)
        return normalizeQueryFast(query).lowercase(Locale.ROOT)
    }

    fun shouldSearch(query: String): Boolean {
        return normalizeQuery(query).length >= 2
    }

    fun shouldCacheApiResults(results: List<FoodItem>): Boolean {
        return results.isNotEmpty()
    }

    fun isResponseForActiveQuery(responseQuery: String, activeQuery: String): Boolean {
        return cacheKey(responseQuery) == cacheKey(activeQuery)
    }

    fun categoryShapeNeedles(token: String): List<String> {
        if (!fastPathEnabled) {
            val shapes = CATEGORY_SHAPES[token] ?: return emptyList()
            return shapes.map { escapeForLikeLegacy(it) }
        }
        return CATEGORY_SHAPE_NEEDLES[token] ?: emptyList()
    }

    fun escapeForLike(query: String): String {
        if (!fastPathEnabled) return escapeForLikeLegacy(query)
        val trimmed = query.trim()
        var needsEscape = false
        for (i in trimmed.indices) {
            val ch = trimmed[i]
            if (ch == '\\' || ch == '%' || ch == '_') {
                needsEscape = true
                break
            }
        }
        if (!needsEscape) return trimmed
        val sb = StringBuilder(trimmed.length + 4)
        for (i in trimmed.indices) {
            val ch = trimmed[i]
            if (ch == '\\' || ch == '%' || ch == '_') sb.append('\\')
            sb.append(ch)
        }
        return sb.toString()
    }

    private fun escapeForLikeLegacy(query: String): String {
        return query.trim()
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
    }

    private fun stripSpaces(text: String): String {
        var hasSpace = false
        for (i in text.indices) {
            if (text[i].isWhitespace()) { hasSpace = true; break }
        }
        if (!hasSpace) return text
        val sb = StringBuilder(text.length)
        for (i in text.indices) {
            val ch = text[i]
            if (!ch.isWhitespace()) sb.append(ch)
        }
        return sb.toString()
    }

    private fun splitWords(text: String): List<String> {
        if (text.isEmpty()) return emptyList()
        val result = ArrayList<String>(4)
        var start = -1
        for (i in text.indices) {
            if (text[i].isWhitespace()) {
                if (start >= 0) {
                    result.add(text.substring(start, i))
                    start = -1
                }
            } else if (start < 0) {
                start = i
            }
        }
        if (start >= 0) result.add(text.substring(start))
        return result
    }

    private class PreparedQuery(rawNormalizedQuery: String, fastPath: Boolean) {
        val normQuery: String = if (fastPath) normalizeDiacriticsFast(rawNormalizedQuery) else normalizeDiacriticsLegacy(rawNormalizedQuery)
        val compactQuery: String = stripSpaces(normQuery)
        val tokens: List<String> = splitWords(normQuery)
        val tokenAllDigits: BooleanArray = BooleanArray(tokens.size) { tokens[it].all(Char::isDigit) }
        val tokenCategories: Array<Set<String>?> = if (fastPath) emptyArray() else Array(tokens.size) { CATEGORY_SHAPES[tokens[it]] }
        val preparedCategories: Array<PreparedCategory?> = if (fastPath) Array(tokens.size) { PREPARED_CATEGORIES[tokens[it]] } else emptyArray()
        val tokenSynonyms: Array<List<String>?> = Array(tokens.size) { SYNONYM_TOKENS[tokens[it]] }
    }

    private class ScoredFood(
        val food: FoodItem,
        val score: Int,
        val lowerName: String
    ) : Comparable<ScoredFood> {
        override fun compareTo(other: ScoredFood): Int {
            var cmp = other.score.compareTo(score)
            if (cmp != 0) return cmp
            cmp = other.food.isFavorite.compareTo(food.isFavorite)
            if (cmp != 0) return cmp
            cmp = other.food.useCount.compareTo(food.useCount)
            if (cmp != 0) return cmp
            return lowerName.compareTo(other.lowerName)
        }
    }

    fun rank(localFoods: List<FoodItem>, apiFoods: List<FoodItem>, rawQuery: String): List<FoodItem> {
        if (!fastPathEnabled) return rankLegacy(localFoods, apiFoods, rawQuery)

        val normalizedQuery = cacheKey(rawQuery)
        if (normalizedQuery.isBlank()) {
            val merged = if (apiFoods.isEmpty()) localFoods else deduplicateFast(localFoods, apiFoods)
            return merged.sortedWith(defaultSortFast())
        }

        val merged = if (apiFoods.isEmpty()) localFoods else deduplicateFast(localFoods, apiFoods)
        if (merged.isEmpty()) return emptyList()

        val prepared = PreparedQuery(normalizedQuery, fastPath = true)
        val scored = ArrayList<ScoredFood>(minOf(merged.size, 128))
        for (i in merged.indices) {
            val food = merged[i]
            val nameProfile = getTextProfile(food.name)
            val brandProfile = getTextProfile(food.brand)
            val s = scoreFoodPreparedFast(food, nameProfile, brandProfile, prepared)
            if (s > 0) {
                scored.add(ScoredFood(food, s, nameProfile.lowerRaw))
            }
        }
        if (scored.isEmpty()) return emptyList()
        if (scored.size > 1) scored.sort()
        val out = ArrayList<FoodItem>(scored.size)
        for (i in scored.indices) {
            out.add(scored[i].food)
        }
        return out
    }

    private fun rankLegacy(localFoods: List<FoodItem>, apiFoods: List<FoodItem>, rawQuery: String): List<FoodItem> {
        val normalizedQuery = WHITESPACE_REGEX.replace(rawQuery.trim(), " ").lowercase(Locale.ROOT)
        if (normalizedQuery.isBlank()) {
            if (apiFoods.isEmpty()) {
                return localFoods.sortedWith(defaultSort())
            }
            val merged = deduplicateLegacy(localFoods, apiFoods)
            return merged.sortedWith(defaultSort())
        }

        val merged = if (apiFoods.isEmpty()) localFoods else deduplicateLegacy(localFoods, apiFoods)
        val prepared = PreparedQuery(normalizedQuery, fastPath = false)
        val scored = ArrayList<Pair<FoodItem, Int>>(merged.size)
        for (food in merged) {
            val s = scoreFoodPreparedLegacy(food, prepared)
            if (s > 0) scored.add(food to s)
        }
        scored.sortWith(
            compareByDescending<Pair<FoodItem, Int>> { it.second }
                .thenByDescending { it.first.isFavorite }
                .thenByDescending { it.first.useCount }
                .thenBy { it.first.name.lowercase(Locale.ROOT) }
        )
        return scored.map { it.first }
    }

    private fun defaultSort(): Comparator<FoodItem> {
        return compareByDescending<FoodItem> { it.isFavorite }
            .thenByDescending { it.useCount }
            .thenBy { it.name.lowercase(Locale.ROOT) }
    }

    private fun defaultSortFast(): Comparator<FoodItem> {
        return Comparator { a, b ->
            var cmp = b.isFavorite.compareTo(a.isFavorite)
            if (cmp != 0) return@Comparator cmp
            cmp = b.useCount.compareTo(a.useCount)
            if (cmp != 0) return@Comparator cmp
            getTextProfile(a.name).lowerRaw.compareTo(getTextProfile(b.name).lowerRaw)
        }
    }

    fun normalizeDiacritics(text: String): String {
        if (!fastPathEnabled) return normalizeDiacriticsLegacy(text)
        return normalizeDiacriticsFast(text)
    }

    private fun normalizeDiacriticsLegacy(text: String): String {
        val trimmed = text.trim().lowercase(Locale.ROOT)
        var hasNonAscii = false
        var hasApostrophe = false
        for (i in trimmed.indices) {
            val ch = trimmed[i]
            if (ch.code >= 128) hasNonAscii = true
            if (ch == '\'' || ch == '\u2018' || ch == '\u2019' || ch == '`') hasApostrophe = true
        }
        val withoutAccents = if (!hasNonAscii) {
            trimmed
        } else {
            val nfd = java.text.Normalizer.normalize(trimmed, java.text.Normalizer.Form.NFD)
            DIACRITICS_REGEX.replace(nfd, "")
        }
        return if (hasApostrophe) APOSTROPHE_REGEX.replace(withoutAccents, " ") else withoutAccents
    }

    private fun normalizeDiacriticsFast(text: String): String {
        val len = text.length
        var start = 0
        while (start < len && text[start] <= ' ') start++
        var end = len
        while (end > start && text[end - 1] <= ' ') end--
        if (start == end) return ""

        var needsAlloc = start > 0 || end < len
        for (i in start until end) {
            val ch = text[i]
            if (ch >= '\u0100' && ch != '\u2019') {
                return normalizeDiacriticsLegacy(text)
            }
            if (ch in 'A'..'Z' || ch.code >= 128 || ch == '\'' || ch == '`') {
                needsAlloc = true
            }
        }
        if (!needsAlloc) return text

        val sb = StringBuilder(end - start)
        for (i in start until end) {
            sb.append(foldLatin1Lower(text[i]))
        }
        return sb.toString()
    }

    private fun foldLatin1Lower(ch: Char): Char {
        if (ch in 'a'..'z' || ch in '0'..'9' || ch == ' ') return ch
        if (ch in 'A'..'Z') return (ch.code + 32).toChar()
        if (ch == '\'' || ch == '\u2018' || ch == '\u2019' || ch == '`') return ' '
        val code = ch.code
        if (code < 128) return ch
        return when (code) {
            in 0x00C0..0x00C5, in 0x00E0..0x00E5 -> 'a'
            0x00C7, 0x00E7 -> 'c'
            in 0x00C8..0x00CB, in 0x00E8..0x00EB -> 'e'
            in 0x00CC..0x00CF, in 0x00EC..0x00EF -> 'i'
            0x00D1, 0x00F1 -> 'n'
            in 0x00D2..0x00D6, in 0x00F2..0x00F6 -> 'o'
            in 0x00D9..0x00DC, in 0x00F9..0x00FC -> 'u'
            0x00DD, 0x00FD, 0x00FF -> 'y'
            else -> ch.lowercaseChar()
        }
    }

    fun normalizeAlphanumeric(text: String): String {
        if (!fastPathEnabled) return NON_ALPHANUMERIC_REGEX.replace(normalizeDiacriticsLegacy(text), "")
        return normalizeAlphanumericFast(text)
    }

    private fun normalizeAlphanumericFast(text: String): String {
        val len = text.length
        if (len == 0) return ""
        var needsAlloc = false
        for (i in 0 until len) {
            val ch = text[i]
            if (ch >= '\u0100' && ch != '\u2019') {
                return NON_ALPHANUMERIC_REGEX.replace(normalizeDiacriticsLegacy(text), "")
            }
            if (ch !in 'a'..'z' && ch !in '0'..'9') {
                needsAlloc = true
            }
        }
        if (!needsAlloc) return text

        val sb = StringBuilder(len)
        for (i in 0 until len) {
            val folded = foldLatin1Lower(text[i])
            if (folded in 'a'..'z' || folded in '0'..'9') {
                sb.append(folded)
            }
        }
        return sb.toString()
    }

    private fun getTextProfile(raw: String): TextProfile {
        textProfileCache[raw]?.let { return it }
        val norm = normalizeDiacriticsFast(raw)
        val compact = stripSpaces(norm)
        val words = splitWords(norm)
        val alnum = normalizeAlphanumericFast(raw)
        val lowerRaw = raw.lowercase(Locale.ROOT)
        val profile = TextProfile(raw, lowerRaw, norm, compact, words, alnum)
        if (textProfileCache.size >= PROFILE_CACHE_MAX) {
            textProfileCache.clear()
        }
        textProfileCache[raw] = profile
        return profile
    }

    fun levenshteinDistance(s1: String, s2: String, maxDistance: Int = 2): Int {
        if (!fastPathEnabled) return levenshteinDistanceLegacy(s1, s2, maxDistance)
        return levenshteinDistanceFast(s1, s2, maxDistance)
    }

    private fun levenshteinDistanceLegacy(s1: String, s2: String, maxDistance: Int): Int {
        if (s1 == s2) return 0
        val len1 = s1.length
        val len2 = s2.length
        if (kotlin.math.abs(len1 - len2) > maxDistance) return maxDistance + 1
        if (len1 == 0) return len2
        if (len2 == 0) return len1

        val dp = IntArray(len2 + 1) { it }
        for (i in 1..len1) {
            var prev = dp[0]
            dp[0] = i
            val c1 = s1[i - 1]
            for (j in 1..len2) {
                val temp = dp[j]
                val cost = if (c1 == s2[j - 1]) 0 else 1
                dp[j] = minOf(
                    dp[j] + 1,       // deletion
                    dp[j - 1] + 1,   // insertion
                    prev + cost      // substitution
                )
                prev = temp
            }
        }
        return dp[len2]
    }

    private fun levenshteinDistanceFast(s1: String, s2: String, maxDistance: Int): Int {
        if (s1 == s2) return 0
        var len1 = s1.length
        var len2 = s2.length
        if (kotlin.math.abs(len1 - len2) > maxDistance) return maxDistance + 1
        if (len1 == 0) return len2
        if (len2 == 0) return len1

        // Strip common prefix and suffix to shrink the DP matrix
        var start = 0
        val minLen = if (len1 < len2) len1 else len2
        while (start < minLen && s1[start] == s2[start]) start++
        var end1 = len1
        var end2 = len2
        while (end1 > start && end2 > start && s1[end1 - 1] == s2[end2 - 1]) {
            end1--
            end2--
        }

        var n1 = end1 - start
        var n2 = end2 - start
        if (n1 == 0) return n2
        if (n2 == 0) return n1
        if (n1 == 1 && n2 == 1) return 1

        var a = s1
        var b = s2
        if (n1 < n2) {
            a = s2
            b = s1
            val tmp = n1
            n1 = n2
            n2 = tmp
        }

        var dp = levenshteinScratch.get()
        if (dp == null || dp.size <= n2) {
            dp = IntArray(n2 + 16)
            levenshteinScratch.set(dp)
        }
        for (j in 0..n2) dp[j] = j

        for (i in 1..n1) {
            var prev = dp[0]
            dp[0] = i
            var rowMin = i
            val c1 = a[start + i - 1]
            for (j in 1..n2) {
                val temp = dp[j]
                val sub = if (c1 == b[start + j - 1]) prev else prev + 1
                val del = temp + 1
                val ins = dp[j - 1] + 1
                var cell = if (del < ins) del else ins
                if (sub < cell) cell = sub
                dp[j] = cell
                if (cell < rowMin) rowMin = cell
                prev = temp
            }
            if (rowMin > maxDistance) return maxDistance + 1
        }
        return dp[n2]
    }

    private fun deduplicateFast(localFoods: List<FoodItem>, apiFoods: List<FoodItem>): List<FoodItem> {
        if (apiFoods.isEmpty()) return localFoods
        val result = ArrayList<FoodItem>(localFoods.size + apiFoods.size)
        result.addAll(localFoods)

        // Precompute local food signatures for fast O(1)/O(K) candidate lookup
        val localByKey = HashMap<String, MutableList<FoodItem>>(localFoods.size * 2)
        for (i in localFoods.indices) {
            val local = localFoods[i]
            val key = getTextProfile(local.name).alnum
            val bucket = localByKey[key]
            if (bucket == null) {
                localByKey[key] = ArrayList<FoodItem>(2).apply { add(local) }
            } else {
                bucket.add(local)
            }
        }

        for (i in apiFoods.indices) {
            val remote = apiFoods[i]
            val remoteName = getTextProfile(remote.name).alnum
            val candidates = localByKey[remoteName]
            if (candidates == null) {
                result.add(remote)
                continue
            }

            val remoteBrand = getTextProfile(remote.brand).alnum
            val isRemoteGeneric = remoteBrand.isEmpty() || remoteBrand in GENERIC_BRANDS

            var isDuplicate = false
            for (cIdx in candidates.indices) {
                val local = candidates[cIdx]
                val localBrand = getTextProfile(local.brand).alnum
                val isLocalGeneric = localBrand.isEmpty() || localBrand in GENERIC_BRANDS
                val brandMatch = (isRemoteGeneric && isLocalGeneric) || remoteBrand == localBrand
                val calorieMatch = kotlin.math.abs(local.caloriesPer100g - remote.caloriesPer100g) <= 15
                if (brandMatch && calorieMatch) {
                    isDuplicate = true
                    break
                }
            }

            if (!isDuplicate) {
                result.add(remote)
            }
        }
        return result
    }

    private fun deduplicateLegacy(localFoods: List<FoodItem>, apiFoods: List<FoodItem>): List<FoodItem> {
        if (apiFoods.isEmpty()) return localFoods
        val result = ArrayList<FoodItem>(localFoods.size + apiFoods.size)
        result.addAll(localFoods)

        // Precompute local food signatures for fast O(1)/O(K) candidate lookup
        val localByKey = localFoods.groupBy { NON_ALPHANUMERIC_REGEX.replace(normalizeDiacriticsLegacy(it.name), "") }

        for (remote in apiFoods) {
            val remoteName = NON_ALPHANUMERIC_REGEX.replace(normalizeDiacriticsLegacy(remote.name), "")
            val candidates = localByKey[remoteName]
            if (candidates == null) {
                result.add(remote)
                continue
            }

            val remoteBrand = NON_ALPHANUMERIC_REGEX.replace(normalizeDiacriticsLegacy(remote.brand), "")
            val isRemoteGeneric = remoteBrand.isEmpty() || remoteBrand in GENERIC_BRANDS

            val isDuplicate = candidates.any { local ->
                val localBrand = NON_ALPHANUMERIC_REGEX.replace(normalizeDiacriticsLegacy(local.brand), "")
                val isLocalGeneric = localBrand.isEmpty() || localBrand in GENERIC_BRANDS
                val brandMatch = (isRemoteGeneric && isLocalGeneric) || remoteBrand == localBrand
                val calorieMatch = kotlin.math.abs(local.caloriesPer100g - remote.caloriesPer100g) <= 15
                brandMatch && calorieMatch
            }

            if (!isDuplicate) {
                result.add(remote)
            }
        }
        return result
    }

    fun scoreFood(food: FoodItem, normalizedQuery: String): Int {
        if (!fastPathEnabled) {
            return scoreFoodPreparedLegacy(food, PreparedQuery(normalizedQuery, fastPath = false))
        }
        val prepared = PreparedQuery(normalizedQuery, fastPath = true)
        return scoreFoodPreparedFast(food, getTextProfile(food.name), getTextProfile(food.brand), prepared)
    }

    private fun scoreFoodPreparedFast(
        food: FoodItem,
        nameProfile: TextProfile,
        brandProfile: TextProfile,
        query: PreparedQuery
    ): Int {
        val normQuery = query.normQuery
        val name = nameProfile.norm
        val brand = brandProfile.norm
        val compactQuery = query.compactQuery
        val compactName = nameProfile.compact
        val compactBrand = brandProfile.compact

        val tokens = query.tokens
        val nameWords = nameProfile.words
        val brandWords = brandProfile.words

        var score = 0
        if (name == normQuery) score += 6000
        if (brand == normQuery) score += 4500
        if (name.startsWith(normQuery)) score += 3200
        if (brand.startsWith(normQuery)) score += 2200
        if (name.contains(normQuery)) score += 1800
        if (brand.contains(normQuery)) score += 1000
        if (compactName.contains(compactQuery)) score += 800
        if (compactBrand.contains(compactQuery)) score += 500

        var matchedTokensCount = 0
        var matchedBrandTokensCount = 0

        for (idx in tokens.indices) {
            val token = tokens[idx]
            var tokenMatched = false
            var tokenMatchedBrand = false

            // Brand direct matches (boosted so brand query heavily rewards brand)
            if (brand == token) { score += 700; tokenMatched = true; tokenMatchedBrand = true }
            if (brand.startsWith(token)) { score += 450; tokenMatched = true; tokenMatchedBrand = true }
            if (brandWords.contains(token)) { score += 400; tokenMatched = true; tokenMatchedBrand = true }
            if (brand.contains(token)) { score += 250; tokenMatched = true; tokenMatchedBrand = true }

            // Name direct matches
            if (name == token) { score += 600; tokenMatched = true }
            if (name.startsWith(token)) { score += 520; tokenMatched = true }
            if (nameWords.contains(token)) { score += 300; tokenMatched = true }
            if (name.contains(token)) { score += 230; tokenMatched = true }

            val isDigitToken = query.tokenAllDigits[idx]
            if (isDigitToken && food.defaultServingSize.toString().contains(token)) {
                score += 160
                tokenMatched = true
            }

            if (isDigitToken && token.length >= 6 && food.barcode.isNotEmpty() && food.barcode.contains(token)) {
                score += 5000
                tokenMatched = true
            }

            // Category semantic format match (e.g. token is "pasta" and food name contains "spaghetti", "penne", etc.)
            val preparedCategory = query.preparedCategories[idx]
            if (preparedCategory != null) {
                var catHit = false
                for (wIdx in nameWords.indices) {
                    if (nameWords[wIdx] in preparedCategory.exactWords) {
                        catHit = true
                        break
                    }
                }
                if (!catHit) {
                    val shapes = preparedCategory.allShapes
                    for (sIdx in shapes.indices) {
                        if (name.contains(shapes[sIdx])) {
                            catHit = true
                            break
                        }
                    }
                }
                if (catHit) {
                    score += 750
                    tokenMatched = true
                }
            }

            // Synonym / abbreviation check (e.g. evoo -> olio extravergine oliva)
            val synWords = query.tokenSynonyms[idx]
            if (synWords != null) {
                for (sIdx in synWords.indices) {
                    val sw = synWords[sIdx]
                    if (name.contains(sw) || brand.contains(sw)) {
                        score += 350
                        tokenMatched = true
                        break
                    }
                }
            }

            // Word-level Typo matching with bounded Levenshtein distance (single pass per list)
            if (!tokenMatched && token.length >= 4) {
                val maxDist = if (token.length >= 7) 2 else 1
                var hitNameDist1 = false
                var hitNameDist2 = false
                for (wIdx in nameWords.indices) {
                    val nw = nameWords[wIdx]
                    if (nw.length >= 3) {
                        val d = levenshteinDistanceFast(token, nw, maxDist)
                        if (d <= 1) {
                            hitNameDist1 = true
                            break
                        } else if (d == 2 && nw.length >= 5) {
                            hitNameDist2 = true
                        }
                    }
                }

                if (hitNameDist1) {
                    score += 380
                    tokenMatched = true
                } else {
                    var hitBrandDist1 = false
                    var hitBrandDist2 = false
                    for (wIdx in brandWords.indices) {
                        val bw = brandWords[wIdx]
                        if (bw.length >= 3) {
                            val d = levenshteinDistanceFast(token, bw, maxDist)
                            if (d <= 1) {
                                hitBrandDist1 = true
                                break
                            } else if (d == 2 && bw.length >= 5) {
                                hitBrandDist2 = true
                            }
                        }
                    }

                    if (hitBrandDist1) {
                        score += 320
                        tokenMatched = true
                        tokenMatchedBrand = true
                    } else if (maxDist == 2) {
                        if (hitNameDist2) {
                            score += 200
                            tokenMatched = true
                        } else if (hitBrandDist2) {
                            score += 180
                            tokenMatched = true
                            tokenMatchedBrand = true
                        }
                    }
                }
            }

            if (tokenMatched) {
                matchedTokensCount++
            }
            if (tokenMatchedBrand) {
                matchedBrandTokensCount++
            }
        }

        // Multi-token match across name, brand, category shapes, or synonyms
        if (tokens.size > 1 && matchedTokensCount == tokens.size) {
            score += 2000
            if (matchedBrandTokensCount > 0) {
                score += 1000 // Product/category + brand match synergy bonus
            }
        } else if (tokens.size > 1 && matchedTokensCount > 0) {
            score += (matchedTokensCount * 250)
        }

        if (score <= 0) return 0

        var finalScore = score + (food.useCount * 35)
        if (food.isFavorite) finalScore += 300
        if (food.brand.equals("Recipe", ignoreCase = true)) finalScore += 15
        return if (food.id > 0) finalScore + 10 else finalScore
    }

    private fun scoreFoodPreparedLegacy(food: FoodItem, query: PreparedQuery): Int {
        val normQuery = query.normQuery
        val name = normalizeDiacriticsLegacy(food.name)
        val brand = normalizeDiacriticsLegacy(food.brand)
        val compactQuery = query.compactQuery
        val compactName = stripSpaces(name)
        val compactBrand = stripSpaces(brand)

        val tokens = query.tokens
        val nameWords = splitWords(name)
        val brandWords = splitWords(brand)

        var score = 0
        if (name == normQuery) score += 6000
        if (brand == normQuery) score += 4500
        if (name.startsWith(normQuery)) score += 3200
        if (brand.startsWith(normQuery)) score += 2200
        if (name.contains(normQuery)) score += 1800
        if (brand.contains(normQuery)) score += 1000
        if (compactName.contains(compactQuery)) score += 800
        if (compactBrand.contains(compactQuery)) score += 500

        var matchedTokensCount = 0
        var matchedBrandTokensCount = 0

        for (idx in tokens.indices) {
            val token = tokens[idx]
            var tokenMatched = false
            var tokenMatchedBrand = false

            // Brand direct matches (boosted so brand query heavily rewards brand)
            if (brand == token) { score += 700; tokenMatched = true; tokenMatchedBrand = true }
            if (brand.startsWith(token)) { score += 450; tokenMatched = true; tokenMatchedBrand = true }
            if (brandWords.contains(token)) { score += 400; tokenMatched = true; tokenMatchedBrand = true }
            if (brand.contains(token)) { score += 250; tokenMatched = true; tokenMatchedBrand = true }

            // Name direct matches
            if (name == token) { score += 600; tokenMatched = true }
            if (name.startsWith(token)) { score += 520; tokenMatched = true }
            if (nameWords.contains(token)) { score += 300; tokenMatched = true }
            if (name.contains(token)) { score += 230; tokenMatched = true }

            val isDigitToken = query.tokenAllDigits[idx]
            if (isDigitToken && food.defaultServingSize.toString().contains(token)) {
                score += 160
                tokenMatched = true
            }

            if (isDigitToken && token.length >= 6 && food.barcode.isNotEmpty() && food.barcode.contains(token)) {
                score += 5000
                tokenMatched = true
            }

            // Category semantic format match (e.g. token is "pasta" and food name contains "spaghetti", "penne", etc.)
            val categoryFormats = query.tokenCategories[idx]
            if (categoryFormats != null) {
                if (categoryFormats.any { fmt -> name.contains(fmt) }) {
                    score += 750
                    tokenMatched = true
                }
            }

            // Synonym / abbreviation check (e.g. evoo -> olio extravergine oliva)
            val synWords = query.tokenSynonyms[idx]
            if (synWords != null) {
                for (sw in synWords) {
                    if (name.contains(sw) || brand.contains(sw)) {
                        score += 350
                        tokenMatched = true
                        break
                    }
                }
            }

            // Word-level Typo matching with bounded Levenshtein distance
            if (!tokenMatched && token.length >= 4) {
                // Check distance 1 for tokens >= 4 chars
                val hitNameDist1 = nameWords.any { nw -> nw.length >= 3 && levenshteinDistanceLegacy(token, nw, 1) <= 1 }
                val hitBrandDist1 = brandWords.any { bw -> bw.length >= 3 && levenshteinDistanceLegacy(token, bw, 1) <= 1 }

                if (hitNameDist1) {
                    score += 380
                    tokenMatched = true
                } else if (hitBrandDist1) {
                    score += 320
                    tokenMatched = true
                    tokenMatchedBrand = true
                } else if (token.length >= 7) {
                    // Check distance 2 for tokens >= 7 chars
                    val hitNameDist2 = nameWords.any { nw -> nw.length >= 5 && levenshteinDistanceLegacy(token, nw, 2) <= 2 }
                    val hitBrandDist2 = brandWords.any { bw -> bw.length >= 5 && levenshteinDistanceLegacy(token, bw, 2) <= 2 }
                    if (hitNameDist2) {
                        score += 200
                        tokenMatched = true
                    } else if (hitBrandDist2) {
                        score += 180
                        tokenMatched = true
                        tokenMatchedBrand = true
                    }
                }
            }

            if (tokenMatched) {
                matchedTokensCount++
            }
            if (tokenMatchedBrand) {
                matchedBrandTokensCount++
            }
        }

        // Multi-token match across name, brand, category shapes, or synonyms
        if (tokens.size > 1 && matchedTokensCount == tokens.size) {
            score += 2000
            if (matchedBrandTokensCount > 0) {
                score += 1000 // Product/category + brand match synergy bonus
            }
        } else if (tokens.size > 1 && matchedTokensCount > 0) {
            score += (matchedTokensCount * 250)
        }

        if (score <= 0) return 0

        var finalScore = score + (food.useCount * 35)
        if (food.isFavorite) finalScore += 300
        if (food.brand.equals("Recipe", ignoreCase = true)) finalScore += 15
        return if (food.id > 0) finalScore + 10 else finalScore
    }
}
