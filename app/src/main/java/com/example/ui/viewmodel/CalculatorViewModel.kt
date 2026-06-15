package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CalculationHistory
import com.example.data.HistoryRepository
import com.example.math.ConversionCategory
import com.example.math.GeometryShape
import com.example.math.MathEvaluator
import com.example.math.PdfReportExporter
import com.example.math.UnitConverter
import com.example.math.UnitType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

class CalculatorViewModel(private val repository: HistoryRepository) : ViewModel() {

    // --- Tab Screens State ---
    private val _activeScreen = MutableStateFlow("SCIENTIFIC")
    val activeScreen = _activeScreen.asStateFlow()

    fun setActiveScreen(screen: String) {
        _activeScreen.value = screen
    }

    // --- Dark / Light Mode ---
    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode = _isDarkMode.asStateFlow()

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    // --- Database History ---
    val historyList: StateFlow<List<CalculationHistory>> = repository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun deleteHistoryItem(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteById(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearHistory()
        }
    }

    // --- Scientific Calculator State ---
    private val _inputExpression = MutableStateFlow("")
    val inputExpression = _inputExpression.asStateFlow()

    private val _lastResult = MutableStateFlow("")
    val lastResult = _lastResult.asStateFlow()

    private val _realtimePreview = MutableStateFlow("")
    val realtimePreview = _realtimePreview.asStateFlow()

    private val _isDegrees = MutableStateFlow(true)
    val isDegrees = _isDegrees.asStateFlow()

    private val _scientificMemory = MutableStateFlow(0.0)
    val scientificMemory = _scientificMemory.asStateFlow()

    fun toggleAngleUnit() {
        _isDegrees.value = !_isDegrees.value
        recalculateRealtime()
    }

    fun onScientificButton(action: String) {
        if (_lastResult.value.isNotEmpty() && action != "=" && action != "M+" && action != "M-") {
            val isOperator = action in listOf("+", "-", "÷", "×", "x²", "x³", "xʸ", "1/x")
            if (!isOperator) {
                _inputExpression.value = ""
            }
            _lastResult.value = ""
        }

        when (action) {
            "C" -> {
                _inputExpression.value = ""
                _lastResult.value = ""
                _realtimePreview.value = ""
            }
            "⌫" -> {
                val current = _inputExpression.value
                if (current.isNotEmpty()) {
                    // Check if we are deleting a full function keyword e.g. "sin(", "cos(", "tan(", "log(", "ln(", "sqrt("
                    val keywords = listOf("sin(", "cos(", "tan(", "log(", "ln(", "sqrt(")
                    var deletedKeyword = false
                    for (keyword in keywords) {
                        if (current.endsWith(keyword)) {
                            _inputExpression.value = current.substring(0, current.length - keyword.length)
                            deletedKeyword = true
                            break
                        }
                    }
                    if (!deletedKeyword) {
                        _inputExpression.value = current.dropLast(1)
                    }
                }
            }
            "=" -> {
                calculateScientific()
            }
            "MC" -> {
                _scientificMemory.value = 0.0
            }
            "MR" -> {
                val memVal = formatDouble(_scientificMemory.value)
                _inputExpression.value += memVal
            }
            "M+" -> {
                try {
                    val evalResult = MathEvaluator(_isDegrees.value).evaluate(_lastResult.value.ifEmpty { _inputExpression.value })
                    _scientificMemory.value += evalResult
                } catch (e: Exception) {
                    try {
                        val evalResult = MathEvaluator(_isDegrees.value).evaluate(_inputExpression.value)
                        _scientificMemory.value += evalResult
                    } catch (ex: Exception) {
                        // ignore error
                    }
                }
            }
            "M-" -> {
                try {
                    val evalResult = MathEvaluator(_isDegrees.value).evaluate(_lastResult.value.ifEmpty { _inputExpression.value })
                    _scientificMemory.value -= evalResult
                } catch (e: Exception) {
                    try {
                        val evalResult = MathEvaluator(_isDegrees.value).evaluate(_inputExpression.value)
                        _scientificMemory.value -= evalResult
                    } catch (ex: Exception) {
                        // ignore error
                    }
                }
            }
            "x²" -> {
                _inputExpression.value += "^2"
            }
            "x³" -> {
                _inputExpression.value += "^3"
            }
            "xʸ" -> {
                _inputExpression.value += "^"
            }
            "1/x" -> {
                val cur = _inputExpression.value
                if (cur.isNotEmpty()) {
                    _inputExpression.value = "1/($cur)"
                } else {
                    _inputExpression.value = "1/"
                }
            }
            "sin", "cos", "tan", "log", "ln", "sqrt" -> {
                _inputExpression.value += "$action("
            }
            "π" -> {
                _inputExpression.value += "π"
            }
            "e" -> {
                _inputExpression.value += "e"
            }
            else -> {
                _inputExpression.value += action
            }
        }

        if (action != "=") {
            recalculateRealtime()
        }
    }

    private fun recalculateRealtime() {
        val expr = _inputExpression.value
        if (expr.isEmpty()) {
            _realtimePreview.value = ""
            return
        }

        // We only show real-time preview if the expression actually contains math operations
        val hasOperatorsOrFuncs = expr.any { it in "+-÷×^" } || 
                expr.contains("sin") || expr.contains("cos") || expr.contains("tan") || 
                expr.contains("log") || expr.contains("ln") || expr.contains("sqrt")
        
        if (!hasOperatorsOrFuncs) {
            _realtimePreview.value = ""
            return
        }

        try {
            val evaluator = MathEvaluator(_isDegrees.value)
            val result = evaluator.evaluate(expr)
            val formatted = formatDouble(result)
            if (formatted != expr && !result.isNaN() && !result.isInfinite()) {
                _realtimePreview.value = formatted
            } else {
                _realtimePreview.value = ""
            }
        } catch (e: Exception) {
            _realtimePreview.value = ""
        }
    }

    private fun calculateScientific() {
        val expr = _inputExpression.value
        if (expr.isEmpty()) return
        
        viewModelScope.launch {
            try {
                val evaluator = MathEvaluator(_isDegrees.value)
                val result = evaluator.evaluate(expr)
                val formatted = formatDouble(result)
                _lastResult.value = formatted
                _realtimePreview.value = ""

                // Save standard calculation automatically to Room DB
                repository.insert(
                    CalculationHistory(
                        type = "SCIENTIFIC",
                        expression = expr,
                        result = formatted,
                        details = "Angle unit: " + (if (_isDegrees.value) "Degrees" else "Radians")
                    )
                )
            } catch (e: Exception) {
                _lastResult.value = "Error: " + (e.message ?: "Invalid equation")
                _realtimePreview.value = ""
            }
        }
    }

    // --- Geometry 3D Calculator State ---
    val availableShapes = listOf(
        GeometryShape.Cube(),
        GeometryShape.Cylinder(),
        GeometryShape.Sphere(),
        GeometryShape.Cone(),
        GeometryShape.RectangularPrism(),
        GeometryShape.SquarePyramid(),
        GeometryShape.Torus(),
        GeometryShape.TriangularPrism()
    )

    private val _activeShape = MutableStateFlow<GeometryShape>(availableShapes[0])
    val activeShape = _activeShape.asStateFlow()

    private val _shapeInputValues = MutableStateFlow<Map<String, Double>>(
        availableShapes[0].getInputs().associate { it.key to it.defaultValue }
    )
    val shapeInputValues = _shapeInputValues.asStateFlow()

    private val _volumeResult = MutableStateFlow(0.0)
    val volumeResult = _volumeResult.asStateFlow()

    private val _surfaceAreaResult = MutableStateFlow(0.0)
    val surfaceAreaResult = _surfaceAreaResult.asStateFlow()

    // 3D rotations angles modulated by dragging the 3D Canvas
    private val _pitch = MutableStateFlow(0.4f) // rotation about X
    val pitch = _pitch.asStateFlow()

    private val _yaw = MutableStateFlow(0.5f) // rotation about Y
    val yaw = _yaw.asStateFlow()

    init {
        recalculateGeometry()
    }

    fun update3DRotations(dragX: Float, dragY: Float) {
        // Continuous rotation bounds manipulation
        _yaw.value = (_yaw.value + dragX * 0.007f) % (2 * Math.PI.toFloat())
        _pitch.value = (_pitch.value + dragY * 0.007f).coerceIn(-1.5f, 1.5f)
    }

    fun onShapeSelected(shape: GeometryShape) {
        _activeShape.value = shape
        val defaultInputs = shape.getInputs().associate { it.key to it.defaultValue }
        _shapeInputValues.value = defaultInputs
        recalculateGeometry()
    }

    fun onShapeInputValueChanged(key: String, value: Double) {
        val currentInputs = _shapeInputValues.value.toMutableMap()
        currentInputs[key] = value
        _shapeInputValues.value = currentInputs
        recalculateGeometry()
    }

    fun saveGeometryToHistory() {
        val shape = _activeShape.value
        val vol = _volumeResult.value
        val sa = _surfaceAreaResult.value
        val inputStr = shape.getInputs().joinToString(", ") { 
            "${it.label.split("(")[0].trim()} = ${String.format(Locale.US, "%.2f", it.defaultValue)}" 
        }

        viewModelScope.launch(Dispatchers.IO) {
            repository.insert(
                CalculationHistory(
                    type = "GEOMETRY",
                    expression = shape.name,
                    result = "V: ${formatDouble(vol)} | A: ${formatDouble(sa)}",
                    details = inputStr
                )
            )
        }
    }

    private fun recalculateGeometry() {
        val currentShape = _activeShape.value
        val currentInputs = _shapeInputValues.value
        val configuredShape = currentShape.withInputs(currentInputs)
        _activeShape.value = configuredShape
        _volumeResult.value = configuredShape.calculateVolume()
        _surfaceAreaResult.value = configuredShape.calculateSurfaceArea()
    }

    // --- Unit Converter State ---
    private val categories = ConversionCategory.categories
    fun getCategories() = categories

    private val _activeCategory = MutableStateFlow<ConversionCategory>(categories[0])
    val activeCategory = _activeCategory.asStateFlow()

    private val _convertFromUnit = MutableStateFlow<UnitType>(categories[0].units[0])
    val convertFromUnit = _convertFromUnit.asStateFlow()

    private val _convertToUnit = MutableStateFlow<UnitType>(categories[0].units[1])
    val convertToUnit = _convertToUnit.asStateFlow()

    private val _converterInput = MutableStateFlow("1")
    val converterInput = _converterInput.asStateFlow()

    private val _converterOutput = MutableStateFlow("")
    val converterOutput = _converterOutput.asStateFlow()

    init {
        recalculateUnitConversion()
    }

    fun onCategorySelected(category: ConversionCategory) {
        _activeCategory.value = category
        _convertFromUnit.value = category.units[0]
        _convertToUnit.value = if (category.units.size > 1) category.units[1] else category.units[0]
        recalculateUnitConversion()
    }

    fun onConvertFromUnitSelected(unit: UnitType) {
        _convertFromUnit.value = unit
        recalculateUnitConversion()
    }

    fun onConvertToUnitSelected(unit: UnitType) {
        _convertToUnit.value = unit
        recalculateUnitConversion()
    }

    fun onConverterInputChanged(value: String) {
        _converterInput.value = value
        recalculateUnitConversion()
    }

    fun saveConversionToHistory() {
        val fromText = _converterInput.value
        val fromSym = _convertFromUnit.value.symbol
        val toText = _converterOutput.value
        val toSym = _convertToUnit.value.symbol
        val displayExpr = "$fromText $fromSym → $toSym"
        val displayRes = "$toText $toSym"

        viewModelScope.launch(Dispatchers.IO) {
            repository.insert(
                CalculationHistory(
                    type = "CONVERSION",
                    expression = displayExpr,
                    result = displayRes,
                    details = _activeCategory.value.name + " Conversion"
                )
            )
        }
    }

    private fun recalculateUnitConversion() {
        val inputStr = _converterInput.value
        if (inputStr.isEmpty()) {
            _converterOutput.value = ""
            return
        }
        val valueDouble = inputStr.toDoubleOrNull()
        if (valueDouble == null) {
            _converterOutput.value = "Invalid input"
            return
        }

        try {
            val converted = UnitConverter.convert(
                value = valueDouble,
                from = _convertFromUnit.value,
                to = _convertToUnit.value,
                categoryName = _activeCategory.value.name
            )
            _converterOutput.value = formatDouble(converted)
        } catch (e: Exception) {
            _converterOutput.value = "Error"
        }
    }

    // --- PDF Report Export State ---
    private val _pdfExportStatus = MutableStateFlow<String?>(null)
    val pdfExportStatus = _pdfExportStatus.asStateFlow()

    fun clearPdfStatus() {
        _pdfExportStatus.value = null
    }

    fun exportPdfReport(context: Context) {
        _pdfExportStatus.value = "GENERATING"
        viewModelScope.launch(Dispatchers.IO) {
            val history = historyList.value
            val currentGeomShape = if (_activeScreen.value == "GEOMETRY_3D") _activeShape.value else null
            val vol = _volumeResult.value
            val area = _surfaceAreaResult.value
            
            val pdfFile = PdfReportExporter.generateReport(
                context = context,
                currentShape = currentGeomShape,
                volume = vol,
                surfaceArea = area,
                historyList = history
            )

            if (pdfFile != null && pdfFile.exists()) {
                _pdfExportStatus.value = "SUCCESS: " + pdfFile.absolutePath
            } else {
                _pdfExportStatus.value = "FAILED"
            }
        }
    }

    // --- Helper Number Formatter ---
    private fun formatDouble(d: Double): String {
        if (d.isNaN()) return "NaN"
        if (d.isInfinite()) return if (d > 0) "Infinity" else "-Infinity"
        val absD = Math.abs(d)
        if (absD > 0 && absD < 1e-6 || absD > 1e7) {
            // Use scientific notation for extreme scale metrics
            return String.format(Locale.US, "%.5e", d)
        }
        val formatted = String.format(Locale.US, "%.6f", d)
        return formatted.trimEnd('0').trimEnd('.')
    }
}

class CalculatorViewModelFactory(private val repository: HistoryRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CalculatorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CalculatorViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
