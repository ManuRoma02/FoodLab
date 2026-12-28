package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.mlkit.common.MlKitException
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

private fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

private fun defaultBarcodeScannerOptions(): GmsBarcodeScannerOptions =
    GmsBarcodeScannerOptions.Builder()
        .setBarcodeFormats(
            Barcode.FORMAT_QR_CODE,
            Barcode.FORMAT_EAN_13,
            Barcode.FORMAT_EAN_8,
            Barcode.FORMAT_UPC_A,
            Barcode.FORMAT_UPC_E,
            Barcode.FORMAT_CODE_128
        )
        .enableAutoZoom()
        .build()

/**
 * Best-effort prefetch of the optional Google Play Services `barcode_ui` module
 * so barcode scanning opens instantly when the user taps the scan button.
 */
fun prefetchBarcodeScannerModule(context: Context, tag: String = "BarcodeScan") {
    try {
        val hostContext = context.findActivity() ?: context.applicationContext ?: context
        val scanner = GmsBarcodeScanning.getClient(hostContext, defaultBarcodeScannerOptions())
        val moduleInstallClient = ModuleInstall.getClient(hostContext)
        moduleInstallClient.areModulesAvailable(scanner)
            .addOnSuccessListener { response ->
                if (!response.areModulesAvailable()) {
                    requestBarcodeModuleInstall(moduleInstallClient, scanner, tag)
                }
            }
            .addOnFailureListener { e ->
                Log.w(tag, "Unable to check barcode module availability", e)
            }
    } catch (e: Exception) {
        Log.w(tag, "Barcode module prefetch skipped", e)
    }
}

private fun requestBarcodeModuleInstall(
    moduleInstallClient: com.google.android.gms.common.moduleinstall.ModuleInstallClient,
    scanner: GmsBarcodeScanner,
    tag: String,
    onResult: ((startedOrInstalled: Boolean) -> Unit)? = null
) {
    try {
        val request = ModuleInstallRequest.newBuilder()
            .addApi(scanner)
            .build()
        moduleInstallClient.installModules(request)
            .addOnSuccessListener { response ->
                val ready = response.areModulesAlreadyInstalled()
                Log.i(tag, "Barcode module install request succeeded (alreadyInstalled=$ready)")
                onResult?.invoke(true)
            }
            .addOnFailureListener { err ->
                Log.w(tag, "Barcode module install request failed", err)
                onResult?.invoke(false)
            }
    } catch (e: Exception) {
        Log.w(tag, "Failed to start barcode module install", e)
        onResult?.invoke(false)
    }
}

internal sealed class BarcodeScanFailureAction {
    data object IgnoreCancelled : BarcodeScanFailureAction()
    data class RequestModuleInstall(val errorCode: Int?) : BarcodeScanFailureAction()
    data class ShowMessage(val message: String) : BarcodeScanFailureAction()
}

internal fun classifyBarcodeScanError(
    mlKitErrorCode: Int?,
    rawMessage: String?
): BarcodeScanFailureAction {
    val rawMsg = rawMessage.orEmpty()

    // Evaluate explicit ML Kit error codes BEFORE substring fallbacks so codes like
    // CODE_SCANNER_APP_NAME_UNAVAILABLE or CODE_SCANNER_CAMERA_PERMISSION_NOT_GRANTED
    // are never misclassified as scanner module download errors.
    when (mlKitErrorCode) {
        MlKitException.CODE_SCANNER_CANCELLED ->
            return BarcodeScanFailureAction.IgnoreCancelled
        MlKitException.CODE_SCANNER_UNAVAILABLE,
        MlKitException.UNAVAILABLE ->
            return BarcodeScanFailureAction.RequestModuleInstall(mlKitErrorCode)
        MlKitException.CODE_SCANNER_TASK_IN_PROGRESS ->
            return BarcodeScanFailureAction.ShowMessage(
                "Scanner già aperto. Chiudi la scansione precedente e riprova."
            )
        MlKitException.CODE_SCANNER_CAMERA_PERMISSION_NOT_GRANTED ->
            return BarcodeScanFailureAction.ShowMessage(
                "Permesso fotocamera negato a Google Play Services. Abilitalo nelle impostazioni."
            )
        MlKitException.CODE_SCANNER_GOOGLE_PLAY_SERVICES_VERSION_TOO_OLD ->
            return BarcodeScanFailureAction.ShowMessage(
                "Google Play Services non aggiornato. Aggiornalo dal Play Store."
            )
        MlKitException.CODE_SCANNER_APP_NAME_UNAVAILABLE ->
            return BarcodeScanFailureAction.ShowMessage(
                "Nome app non leggibile da Google Play Services (cod. $mlKitErrorCode)."
            )
        null -> Unit
        else ->
            return BarcodeScanFailureAction.ShowMessage(
                "Scansione non riuscita (cod. $mlKitErrorCode). Puoi inserire il codice manualmente."
            )
    }

    if (rawMsg.contains("cancel", ignoreCase = true)) {
        return BarcodeScanFailureAction.IgnoreCancelled
    }
    if (
        rawMsg.contains("module", ignoreCase = true) ||
        rawMsg.contains("waiting", ignoreCase = true) ||
        rawMsg.contains("unavailable", ignoreCase = true)
    ) {
        return BarcodeScanFailureAction.RequestModuleInstall(null)
    }

    return BarcodeScanFailureAction.ShowMessage(
        "Scansione non riuscita${if (rawMsg.isNotBlank()) ": $rawMsg" else ""}. Inserisci il codice manualmente."
    )
}

/**
 * Launches Google Code Scanner (Play Services) using an unwrapped Activity context,
 * automatically requesting the `barcode_ui` optional module when unavailable, and
 * surfacing the real ML Kit error code instead of a generic hidden failure.
 */
fun launchGmsBarcodeScan(
    context: Context,
    tag: String,
    onBarcode: (String) -> Unit,
    onError: (String) -> Unit
) {
    val hostContext = context.findActivity() ?: context
    try {
        val scanner = GmsBarcodeScanning.getClient(hostContext, defaultBarcodeScannerOptions())
        scanner.startScan()
            .addOnSuccessListener { barcode ->
                val rawValue = barcode.rawValue
                if (!rawValue.isNullOrBlank()) {
                    onBarcode(rawValue)
                }
            }
            .addOnFailureListener { e ->
                Log.w(tag, "GMS barcode scan failed or cancelled", e)
                val mlKitErrorCode = (e as? MlKitException)?.errorCode
                when (val action = classifyBarcodeScanError(mlKitErrorCode, e.message)) {
                    BarcodeScanFailureAction.IgnoreCancelled -> return@addOnFailureListener
                    is BarcodeScanFailureAction.RequestModuleInstall -> {
                        val installClient = ModuleInstall.getClient(hostContext)
                        requestBarcodeModuleInstall(installClient, scanner, tag) { started ->
                            if (started) {
                                onError(
                                    "Modulo scanner in download tramite Google Play Services " +
                                        "(cod. ${action.errorCode ?: "N/D"}). Attendi qualche secondo e riprova."
                                )
                            } else {
                                onError(
                                    "Modulo scanner non disponibile (cod. ${action.errorCode ?: "N/D"}). " +
                                        "Verifica connessione e Google Play Services, oppure inserisci il codice manualmente."
                                )
                            }
                        }
                    }
                    is BarcodeScanFailureAction.ShowMessage -> onError(action.message)
                }
            }
    } catch (e: Exception) {
        Log.w(tag, "GMS scanner initiation failed", e)
        onError(
            "Scansione non avviabile${e.message?.takeIf { it.isNotBlank() }?.let { ": $it" } ?: ""}. " +
                "Inserisci il codice a barre manualmente."
        )
    }
}
