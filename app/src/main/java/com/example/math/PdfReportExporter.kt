package com.example.math

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.data.CalculationHistory
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportExporter {

    fun generateReport(
        context: Context,
        currentShape: GeometryShape?,
        volume: Double,
        surfaceArea: Double,
        historyList: List<CalculationHistory>
    ): File? {
        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val paint = Paint().apply { isAntiAlias = true }

            // Dark headers representing high fidelity theme
            paint.color = Color.parseColor("#0F1016")
            canvas.drawRect(0f, 0f, 595f, 130f, paint)

            paint.color = Color.parseColor("#00D2FF")
            paint.strokeWidth = 3.5f
            canvas.drawLine(0f, 130f, 595f, 130f, paint)

            // Corporate header titles
            paint.color = Color.WHITE
            paint.textSize = 20f
            paint.isFakeBoldText = true
            canvas.drawText("3D GEOMETRIC & SCI CALCULATOR", 30f, 50f, paint)

            paint.color = Color.parseColor("#7D8287")
            paint.textSize = 10f
            paint.isFakeBoldText = false
            val currentDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            canvas.drawText("LOCAL GEOMETRICS & SYSTEM HISTORY LOG  |  GENERATED: $currentDate", 30f, 75f, paint)
            canvas.drawText("AUTHENTICATION STATE: ANONYMOUS, OFFLINE ENCRYPTED ARCHIVE", 30f, 95f, paint)

            val textPaint = Paint().apply {
                color = Color.BLACK
                textSize = 11f
                isAntiAlias = true
            }
            val titlePaint = Paint().apply {
                color = Color.parseColor("#0F1016")
                textSize = 13f
                isFakeBoldText = true
                isAntiAlias = true
            }
            val accentPaint = Paint().apply {
                color = Color.parseColor("#9B00E8")
                textSize = 11f
                isFakeBoldText = true
                isAntiAlias = true
            }

            var currentY = 165f

            // Section 1: Active 3D Geometry Calculation
            if (currentShape != null) {
                canvas.drawText("ACTIVE 3D COMPONENT REQUISITION", 30f, currentY, titlePaint)
                currentY += 15f

                // Form backing rect
                paint.color = Color.parseColor("#F5F7FA")
                canvas.drawRect(30f, currentY, 565f, currentY + 160f, paint)

                textPaint.isFakeBoldText = true
                canvas.drawText("Shape Component:", 50f, currentY + 30f, textPaint)
                textPaint.isFakeBoldText = false
                canvas.drawText(currentShape.name, 190f, currentY + 30f, textPaint)

                textPaint.isFakeBoldText = true
                canvas.drawText("Volume Formula:", 50f, currentY + 55f, textPaint)
                textPaint.isFakeBoldText = false
                canvas.drawText(currentShape.formulaVolume, 190f, currentY + 55f, textPaint)

                textPaint.isFakeBoldText = true
                canvas.drawText("Surface Area Formula:", 50f, currentY + 80f, textPaint)
                textPaint.isFakeBoldText = false
                canvas.drawText(currentShape.formulaSurface, 190f, currentY + 80f, textPaint)

                val inputStr = currentShape.getInputs().joinToString(", ") { 
                    "${it.label.split("(")[0].trim()} = ${String.format(Locale.US, "%.2f", it.defaultValue)}" 
                }
                textPaint.isFakeBoldText = true
                canvas.drawText("Input Dimensions:", 50f, currentY + 105f, textPaint)
                textPaint.isFakeBoldText = false
                canvas.drawText(inputStr, 190f, currentY + 105f, textPaint)

                accentPaint.textSize = 11f
                canvas.drawText("CALCULATED METRICS:", 50f, currentY + 132f, accentPaint)
                
                val volStr = String.format(Locale.US, "%.5f", volume)
                val areaStr = String.format(Locale.US, "%.5f", surfaceArea)
                textPaint.textSize = 11f
                textPaint.isFakeBoldText = true
                canvas.drawText("Volume: $volStr cu. units   |   Surface Area: $areaStr sq. units", 50f, currentY + 148f, textPaint)

                // Render vector mesh directly inside document
                try {
                    val (vertices, edges) = currentShape.generateMesh()
                    val pX = 465f
                    val pY = currentY + 75f
                    val scale = 36f

                    val pitchRad = 0.52f
                    val yawRad = 0.58f

                    val rotated = vertices.map { vertex ->
                        vertex.rotateX(pitchRad).rotateY(yawRad)
                    }

                    // Vector paths definitions
                    val wirePaint = Paint().apply {
                        color = Color.parseColor("#00B5E2")
                        strokeWidth = 1.3f
                        style = Paint.Style.STROKE
                        isAntiAlias = true
                    }

                    val dotPaint = Paint().apply {
                        color = Color.parseColor("#D300C5")
                        style = Paint.Style.FILL
                        isAntiAlias = true
                    }

                    edges.forEach { edge ->
                        val u = rotated[edge.u]
                        val v = rotated[edge.v]

                        val d = 10.0f
                        val scaleU = scale * (d / (u.z + d))
                        val scaleV = scale * (d / (v.z + d))

                        val x1 = u.x * scaleU + pX
                        val y1 = u.y * scaleU + pY
                        val x2 = v.x * scaleV + pX
                        val y2 = v.y * scaleV + pY

                        canvas.drawLine(x1, y1, x2, y2, wirePaint)
                    }

                    rotated.forEach { u ->
                        val d = 10.0f
                        val scaleU = scale * (d / (u.z + d))
                        val x1 = u.x * scaleU + pX
                        val y1 = u.y * scaleU + pY
                        canvas.drawCircle(x1, y1, 2.5f, dotPaint)
                    }

                } catch (meshEx: Exception) {
                    meshEx.printStackTrace()
                }

                currentY += 195f
            }

            // Section 2: Historic logs from Room Database
            canvas.drawText("HISTORICAL TRANSACTION ARCHIVE", 30f, currentY, titlePaint)
            currentY += 15f

            // Table Header Bar
            paint.color = Color.parseColor("#12141C")
            canvas.drawRect(30f, currentY, 565f, currentY + 25f, paint)

            textPaint.color = Color.WHITE
            textPaint.isFakeBoldText = true
            textPaint.textSize = 9f
            canvas.drawText("CATEGORY", 45f, currentY + 16f, textPaint)
            canvas.drawText("EXPRESSION / DIMENSION", 165f, currentY + 16f, textPaint)
            canvas.drawText("OUTPUT RESULT", 445f, currentY + 16f, textPaint)

            currentY += 25f
            textPaint.color = Color.BLACK
            val maxHistory = historyList.take(15) // Limit single page layout

            if (maxHistory.isEmpty()) {
                textPaint.isFakeBoldText = false
                textPaint.textSize = 10f
                canvas.drawText("No calculation registers logged in standard database configuration.", 50f, currentY + 30f, textPaint)
            } else {
                maxHistory.forEach { log ->
                    currentY += 22f
                    // Prevent overflow of page content heights
                    if (currentY > 790f) return@forEach

                    paint.color = Color.parseColor("#F9F9FB")
                    canvas.drawRect(30f, currentY - 17f, 565f, currentY + 5f, paint)

                    textPaint.textScaleX = 1.0f
                    textPaint.isFakeBoldText = true
                    textPaint.textSize = 8.5f
                    canvas.drawText(log.type, 45f, currentY - 3f, textPaint)

                    textPaint.isFakeBoldText = false
                    val displayExpr = if (log.expression.length > 55) log.expression.take(52) + "..." else log.expression
                    canvas.drawText(displayExpr, 165f, currentY - 3f, textPaint)

                    textPaint.isFakeBoldText = true
                    val displayRes = if (log.result.length > 25) log.result.take(22) + "..." else log.result
                    canvas.drawText(displayRes, 445f, currentY - 3f, textPaint)
                }
            }

            // Report footer borders
            paint.color = Color.parseColor("#E4E7EB")
            canvas.drawRect(0f, 805f, 595f, 842f, paint)

            textPaint.color = Color.GRAY
            textPaint.textSize = 8f
            textPaint.isFakeBoldText = false
            canvas.drawText("3D Sci Calculator Engine • Encrypted Database Summary Report. Zero External Network Requests Made.", 120f, 826f, textPaint)

            pdfDocument.finishPage(page)

            val directory = context.getExternalFilesDir(null) ?: context.cacheDir
            val filename = "GeometricReport_${System.currentTimeMillis()}.pdf"
            val file = File(directory, filename)

            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            outputStream.close()
            pdfDocument.close()

            return file
        } catch (pdfEx: Exception) {
            pdfEx.printStackTrace()
            return null
        }
    }
}
