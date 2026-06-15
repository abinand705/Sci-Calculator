package com.example.math

data class UnitType(val label: String, val symbol: String, val baseMultiplier: Double)

sealed class ConversionCategory(val name: String, val units: List<UnitType>) {
    
    class Length : ConversionCategory("Length", listOf(
        UnitType("Meter", "m", 1.0),
        UnitType("Kilometer", "km", 1000.0),
        UnitType("Centimeter", "cm", 0.01),
        UnitType("Millimeter", "mm", 0.001),
        UnitType("Inch", "in", 0.0254),
        UnitType("Foot", "ft", 0.3048),
        UnitType("Yard", "yd", 0.9144),
        UnitType("Mile", "mi", 1609.344)
    ))

    class Area : ConversionCategory("Area", listOf(
        UnitType("Square Meter", "m²", 1.0),
        UnitType("Square Kilometer", "km²", 1e6),
        UnitType("Square Centimeter", "cm²", 0.0001),
        UnitType("Square Foot", "ft²", 0.092903),
        UnitType("Square Inch", "in²", 0.00064516),
        UnitType("Acre", "ac", 4046.8560),
        UnitType("Hectare", "ha", 10000.0)
    ))

    class Volume : ConversionCategory("Volume", listOf(
        UnitType("Liter", "L", 0.001),
        UnitType("Milliliter", "mL", 1e-6),
        UnitType("Cubic Meter", "m³", 1.0),
        UnitType("Gallon (US)", "gal", 0.00378541),
        UnitType("Quart (US)", "qt", 0.000946353),
        UnitType("Pint (US)", "pt", 0.000473176),
        UnitType("Cup (US)", "cup", 0.000236588),
        UnitType("Cubic Inch", "in³", 1.63871e-5)
    ))

    class Mass : ConversionCategory("Weight / Mass", listOf(
        UnitType("Kilogram", "kg", 1.0),
        UnitType("Gram", "g", 0.001),
        UnitType("Milligram", "mg", 1e-6),
        UnitType("Pound", "lb", 0.45359237),
        UnitType("Ounce", "oz", 0.028349523),
        UnitType("Ton (Metric)", "t", 1000.0)
    ))

    class Speed : ConversionCategory("Speed", listOf(
        UnitType("Meters per sec", "m/s", 1.0),
        UnitType("Kilometers per hour", "km/h", 0.277778),
        UnitType("Miles per hour", "mph", 0.44704),
        UnitType("Knots", "kt", 0.514444)
    ))

    class Temperature : ConversionCategory("Temperature", listOf(
        UnitType("Celsius", "°C", 1.0),
        UnitType("Fahrenheit", "°F", 1.0),
        UnitType("Kelvin", "K", 1.0)
    ))

    companion object {
        val categories = listOf(Length(), Area(), Volume(), Mass(), Speed(), Temperature())
    }
}

object UnitConverter {
    fun convert(value: Double, from: UnitType, to: UnitType, categoryName: String): Double {
        if (from == to) return value
        
        if (categoryName == "Temperature") {
            val celsiusValue = when (from.symbol) {
                "°C" -> value
                "°F" -> (value - 32.0) * 5.0 / 9.0
                "K" -> value - 273.15
                else -> value
            }
            return when (to.symbol) {
                "°C" -> celsiusValue
                "°F" -> (celsiusValue * 9.0 / 5.0) + 32.0
                "K" -> celsiusValue + 273.15
                else -> celsiusValue
            }
        } else {
            val baseValue = value * from.baseMultiplier
            return baseValue / to.baseMultiplier
        }
    }
}
