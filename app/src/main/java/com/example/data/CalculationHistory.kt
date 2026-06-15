package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class CalculationHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "SCIENTIFIC", "GEOMETRY", "CONVERSION"
    val expression: String, // e.g. "5 + cos(pi/3)" or "Cylinder"
    val result: String, // e.g. "5.5" or "V = 150.8, A = 188.5"
    val details: String = "", // Detailed input dimensions/formulas or unit names
    val timestamp: Long = System.currentTimeMillis()
)
