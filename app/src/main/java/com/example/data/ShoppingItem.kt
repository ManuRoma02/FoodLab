package com.example.data

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

@Immutable
@Entity(tableName = "shopping_items")
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = "Pantry",
    val isChecked: Boolean = false,
    val quantity: String = "1",
    val timestamp: Long = System.currentTimeMillis()
)
