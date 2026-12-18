package com.example.data.repository

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.core.localization.AppLanguage
import com.example.data.model.LegalDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class PdfGeneratorService(private val context: Context) {

    suspend fun generateDocumentPdf(
        document: LegalDocument,
        language: AppLanguage
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "legal_pdfs").apply { mkdirs() }
        val file = File(dir, "${document.id}_${language.code}.pdf")

        val title = when (language) {
            AppLanguage.ENGLISH -> document.titleEn
            AppLanguage.HINDI -> document.titleHi
            AppLanguage.GUJARATI -> document.titleGu
        }
        val body = when (language) {
            AppLanguage.ENGLISH -> document.fullTextEn
            AppLanguage.HINDI -> document.fullTextHi
            AppLanguage.GUJARATI -> document.fullTextGu
        }

        val pageWidth = 595
        val pageHeight = 842
        val margin = 44f
        val contentWidth = (pageWidth - margin * 2).toInt()

        val pdf = PdfDocument()

        val headerBgPaint = Paint().apply { color = Color.rgb(13, 32, 65) }
        val goldLinePaint = Paint().apply {
            color = Color.rgb(197, 155, 39)
            strokeWidth = 3f
        }
        val sampleBgPaint = Paint().apply { color = Color.rgb(249, 241, 216) }
        val footerPaint = TextPaint().apply {
            color = Color.rgb(100, 116, 139)
            textSize = 9.5f
        }
        val brandPaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 14f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val sampleBadgePaint = TextPaint().apply {
            color = Color.rgb(62, 45, 0)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val titlePaint = TextPaint().apply {
            color = Color.rgb(13, 32, 65)
            textSize = 18f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val metaPaint = TextPaint().apply {
            color = Color.rgb(71, 85, 105)
            textSize = 11f
        }
        val bodyPaint = TextPaint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 12f
        }

        // Prepare body lines for pagination
        val bodyLayout = StaticLayout.Builder
            .obtain(body, 0, body.length, bodyPaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(4f, 1.15f)
            .build()

        var lineIndex = 0
        var pageNum = 1

        while (lineIndex < bodyLayout.lineCount || pageNum == 1) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            var cursorY = margin
            if (pageNum == 1) {
                // Header banner
                canvas.drawRect(0f, 0f, pageWidth.toFloat(), 62f, headerBgPaint)
                canvas.drawLine(0f, 62f, pageWidth.toFloat(), 62f, goldLinePaint)
                canvas.drawText("BHARAT LEGAL AI  •  CITIZEN LEGAL REFERENCE", margin, 38f, brandPaint)

                cursorY = 82f

                // Sample notice banner
                canvas.drawRect(margin, cursorY, pageWidth - margin, cursorY + 26f, sampleBgPaint)
                canvas.drawText(
                    "SAMPLE DATA — INFORMATIONAL ONLY, NOT OFFICIAL GAZETTE OR LEGAL ADVICE",
                    margin + 10f,
                    cursorY + 17f,
                    sampleBadgePaint
                )
                cursorY += 42f

                val titleLayout = StaticLayout.Builder
                    .obtain(title, 0, title.length, titlePaint, contentWidth)
                    .build()
                canvas.save()
                canvas.translate(margin, cursorY)
                titleLayout.draw(canvas)
                canvas.restore()
                cursorY += titleLayout.height + 10f

                val metaText = "${document.jurisdictionName}  |  ${document.citation}  |  ${document.effectiveOrJudgmentDate}"
                val metaLayout = StaticLayout.Builder
                    .obtain(metaText, 0, metaText.length, metaPaint, contentWidth)
                    .build()
                canvas.save()
                canvas.translate(margin, cursorY)
                metaLayout.draw(canvas)
                canvas.restore()
                cursorY += metaLayout.height + 14f

                canvas.drawLine(margin, cursorY, pageWidth - margin, cursorY, goldLinePaint)
                cursorY += 16f
            } else {
                canvas.drawText("Bharat Legal AI — $title", margin, cursorY, metaPaint)
                cursorY += 20f
            }

            val bottomLimit = pageHeight - 54f
            while (lineIndex < bodyLayout.lineCount) {
                val lineHeight = (bodyLayout.getLineBottom(lineIndex) - bodyLayout.getLineTop(lineIndex)).toFloat()
                if (cursorY + lineHeight > bottomLimit) {
                    break
                }
                val start = bodyLayout.getLineStart(lineIndex)
                val end = bodyLayout.getLineEnd(lineIndex)
                val lineStr = body.substring(start, end).trimEnd('\n')
                canvas.drawText(lineStr, margin, cursorY - bodyLayout.getLineAscent(lineIndex), bodyPaint)
                cursorY += lineHeight
                lineIndex++
            }

            canvas.drawText(
                "Page $pageNum  •  General Indian Legal Information (Sample Entry) — Not Legal Advice",
                margin,
                pageHeight - 24f,
                footerPaint
            )
            pdf.finishPage(page)
            pageNum++
            if (lineIndex >= bodyLayout.lineCount) break
        }

        FileOutputStream(file).use { out ->
            pdf.writeTo(out)
        }
        pdf.close()
        file
    }
}
