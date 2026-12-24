package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.AgreementEntity
import com.example.data.BusinessProfileEntity
import com.example.data.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object BillGenerator {

    private const val PAGE_W = 1200
    private const val PAGE_H = 1696

    fun renderAgreementBitmap(
        agreement: AgreementEntity,
        profile: BusinessProfileEntity,
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(PAGE_W, PAGE_H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawAgreementPage(canvas, agreement, profile, scale = 2f)
        return bitmap
    }

    private fun drawAgreementPage(
        canvas: Canvas,
        a: AgreementEntity,
        p: BusinessProfileEntity,
        scale: Float,
    ) {
        canvas.save()
        canvas.scale(scale, scale)

        val bg = Paint().apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, 600f, 848f, bg)

        val green = Color.parseColor("#087447")
        val greenDark = Color.parseColor("#14583D")
        val borderColor = Color.parseColor("#B8CBBD")
        val cellBg = Color.parseColor("#F5F8F5")
        val cellBorder = Color.parseColor("#CBD8CE")
        val ink = Color.parseColor("#20382C")
        val goldBg = Color.parseColor("#FFF4CF")
        val goldBorder = Color.parseColor("#D8B94D")
        val goldText = Color.parseColor("#9E8022")

        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = borderColor
            strokeWidth = 1.5f
        }
        canvas.drawRect(18f, 18f, 582f, 830f, strokePaint)

        fun textPaint(size: Float, bold: Boolean = false, col: Int = ink) =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = col
                textSize = size
                typeface = if (bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT
            }

        // Header banner
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = greenDark }
        canvas.drawRect(28f, 28f, 572f, 80f, fillPaint)
        val titlePaint = textPaint(20f, bold = true, col = Color.WHITE).apply {
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(p.businessName.uppercase(), 300f, 61f, titlePaint)

        val subPaint = textPaint(13f, bold = true, col = green).apply {
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("FARMER AGREEMENT BILL", 300f, 102f, subPaint)

        val metaPaint = textPaint(9.5f, bold = true, col = ink).apply {
            textAlign = Paint.Align.CENTER
        }
        val mobilePart = if (p.mobile.isNotBlank()) "  |  Mobile: ${p.mobile}" else ""
        canvas.drawText("Owner: ${p.ownerName}$mobilePart  |  ${p.address}", 300f, 120f, metaPaint)

        // Bill No & Date strip
        canvas.drawLine(28f, 132f, 572f, 132f, strokePaint)
        canvas.drawText("Bill Number: #${a.billNo}", 36f, 152f, textPaint(11f, bold = true, col = greenDark))
        val datePaint = textPaint(11f, bold = true, col = ink).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("Date: ${Formatters.formatDate(a.date)}", 564f, 152f, datePaint)

        fun sectionBar(title: String, topY: Float) {
            fillPaint.color = greenDark
            canvas.drawRect(28f, topY, 572f, topY + 24f, fillPaint)
            canvas.drawText(title, 38f, topY + 16f, textPaint(10.5f, bold = true, col = Color.WHITE))
        }

        fun cell(label: String, value: String, left: Float, top: Float, width: Float = 272f) {
            val rect = RectF(left, top, left + width, top + 40f)
            fillPaint.color = cellBg
            canvas.drawRect(rect, fillPaint)
            val cp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = cellBorder
                strokeWidth = 1f
            }
            canvas.drawRect(rect, cp)
            canvas.drawText(label, left + 10f, top + 15f, textPaint(9f, bold = true, col = Color.parseColor("#486454")))
            val displayVal = value.ifBlank { "-" }.take(34)
            canvas.drawText(displayVal, left + 10f, top + 31f, textPaint(11.5f, bold = false, col = ink))
        }

        // Farmer Details
        sectionBar("FARMER DETAILS", 168f)
        cell("Farmer Name", a.name, 28f, 196f)
        cell("Mobile Number", a.phone, 300f, 196f)
        cell("Village / Address", a.village, 28f, 238f)
        cell("Witness Name", a.witness, 300f, 238f)

        // Garden Details
        sectionBar("COCONUT GARDEN DETAILS", 294f)
        cell("Number of Trees", a.trees.toString(), 28f, 322f)
        cell("Agreement Period (Years)", a.years.toString(), 300f, 322f)
        cell("Start Date", Formatters.formatDate(a.date), 28f, 364f)
        cell("End Date / Expiry", Formatters.formatDate(a.expiry), 300f, 364f)

        // Payment Details
        sectionBar("PAYMENT DETAILS", 420f)
        val totalRect = RectF(28f, 450f, 572f, 502f)
        fillPaint.color = goldBg
        canvas.drawRect(totalRect, fillPaint)
        val goldStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = goldBorder
            strokeWidth = 2f
        }
        canvas.drawRect(totalRect, goldStroke)
        canvas.drawText("TOTAL AMOUNT:", 42f, 482f, textPaint(15f, bold = true, col = ink))
        val amtPaint = textPaint(19f, bold = true, col = greenDark).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText(Formatters.money(a.total), 556f, 483f, amtPaint)

        cell("Advance Paid", Formatters.money(a.advance), 28f, 510f)
        cell("Remaining Balance", Formatters.money(a.balance), 300f, 510f)
        cell("Payment Mode", a.paymentMode, 28f, 552f, width = 544f)

        // Notes / Terms
        if (a.notes.isNotBlank()) {
            sectionBar("NOTES / TERMS", 608f)
            val noteRect = RectF(28f, 636f, 572f, 696f)
            fillPaint.color = cellBg
            canvas.drawRect(noteRect, fillPaint)
            canvas.drawRect(noteRect, strokePaint)
            val lines = a.notes.chunked(78).take(3)
            lines.forEachIndexed { idx, line ->
                canvas.drawText(line, 38f, 654f + idx * 16f, textPaint(10.5f, col = ink))
            }
        }

        // Signature lines
        canvas.drawLine(46f, 758f, 220f, 758f, strokePaint)
        canvas.drawLine(380f, 758f, 554f, 758f, strokePaint)
        val sigPaint = textPaint(10f, bold = true, col = Color.parseColor("#486454")).apply {
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Farmer Signature", 133f, 774f, sigPaint)
        canvas.drawText("Authorized Signature", 467f, 774f, sigPaint)

        val tyPaint = textPaint(12f, bold = true, col = goldText).apply { textAlign = Paint.Align.CENTER }
        canvas.drawText("THANK YOU", 300f, 808f, tyPaint)

        canvas.restore()
    }

    suspend fun shareAgreementText(
        context: Context,
        a: AgreementEntity,
        p: BusinessProfileEntity,
    ) {
        val text = buildString {
            appendLine(p.businessName.uppercase())
            appendLine("FARMER AGREEMENT BILL")
            appendLine()
            appendLine("Bill Number: #${a.billNo}")
            appendLine("Farmer: ${a.name}")
            if (a.village.isNotBlank()) appendLine("Village: ${a.village}")
            appendLine("Trees: ${a.trees} | Period: ${a.years} yr")
            appendLine("Total: ${Formatters.money(a.total)}")
            appendLine("Advance: ${Formatters.money(a.advance)}")
            appendLine("Balance: ${Formatters.money(a.balance)}")
            appendLine("Mode: ${a.paymentMode}")
            appendLine("Start: ${Formatters.formatDate(a.date)} | End: ${Formatters.formatDate(a.expiry)}")
            if (a.notes.isNotBlank()) appendLine("Notes: ${a.notes}")
        }
        val digits = a.phone.filter { it.isDigit() }
        val normalized = when {
            digits.length == 10 -> "91$digits"
            digits.length >= 11 -> digits
            else -> ""
        }
        if (normalized.isNotBlank()) {
            val waIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://wa.me/$normalized?text=${Uri.encode(text)}"),
            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            val canOpen = waIntent.resolveActivity(context.packageManager) != null
            if (canOpen) {
                context.startActivity(waIntent)
                return
            }
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${p.businessName} – Bill #${a.billNo}")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(
            Intent.createChooser(sendIntent, "Share Agreement")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    suspend fun shareBillPhoto(
        context: Context,
        a: AgreementEntity,
        p: BusinessProfileEntity,
    ) = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "bills").apply { mkdirs() }
        val file = File(dir, "Bill-${a.billNo}.png")
        val bitmap = renderAgreementBitmap(a, p)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bitmap.recycle()
        shareFile(context, file, "image/png", "Share Bill Photo")
    }

    suspend fun shareAgreementPdf(
        context: Context,
        a: AgreementEntity,
        p: BusinessProfileEntity,
    ) = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "bills").apply { mkdirs() }
        val file = File(dir, "Bill-${a.billNo}.pdf")
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(600, 848, 1).create()
        val page = pdf.startPage(pageInfo)
        drawAgreementPage(page.canvas, a, p, scale = 1f)
        pdf.finishPage(page)
        FileOutputStream(file).use { out -> pdf.writeTo(out) }
        pdf.close()
        shareFile(context, file, "application/pdf", "Share Agreement PDF")
    }

    suspend fun shareSummaryReportPdf(
        context: Context,
        agreements: List<AgreementEntity>,
        totalFarmerAdv: Double,
        totalLabourAdv: Double,
        totalCoconuts: Int,
        p: BusinessProfileEntity,
    ) = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "Coconut-Traders-Summary.pdf")
        val pdf = PdfDocument()
        val greenDark = Color.parseColor("#14583D")
        val ink = Color.parseColor("#20382C")
        val border = Color.parseColor("#C8D9CD")

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = border
            strokeWidth = 1f
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val headerText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val boldText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 9.5f
        }

        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        var page = pdf.startPage(pageInfo)
        var c = page.canvas

        fillPaint.color = greenDark
        c.drawRect(24f, 24f, 571f, 70f, fillPaint)
        c.drawText(p.businessName.uppercase(), 38f, 53f, headerText)

        var y = 96f
        c.drawText("Account Summary Report  ·  ${Formatters.timestampDisplay(System.currentTimeMillis())}", 26f, y, boldText)
        y += 22f

        val agrTotal = agreements.sumOf { it.total }
        val agrAdv = agreements.sumOf { it.advance }
        val agrBal = agreements.sumOf { it.balance }
        val summaryItems = listOf(
            "Agreement Total: ${Formatters.money(agrTotal)}",
            "Agreement Advance: ${Formatters.money(agrAdv)}",
            "Balance: ${Formatters.money(agrBal)}",
            "Farmer Advances: ${Formatters.money(totalFarmerAdv)}",
            "Labour Advances: ${Formatters.money(totalLabourAdv)}",
            "Total Coconuts Cut: ${Formatters.count(totalCoconuts)}",
        )
        summaryItems.chunked(3).forEach { row ->
            row.forEachIndexed { idx, txt ->
                c.drawText(txt, 26f + idx * 185f, y, bodyText)
            }
            y += 18f
        }

        y += 14f
        fillPaint.color = Color.parseColor("#EDF5EF")
        c.drawRect(24f, y - 14f, 571f, y + 6f, fillPaint)
        c.drawText("Bill", 30f, y, boldText)
        c.drawText("Farmer", 72f, y, boldText)
        c.drawText("Date", 240f, y, boldText)
        c.drawText("Total", 325f, y, boldText)
        c.drawText("Advance", 408f, y, boldText)
        c.drawText("Balance", 492f, y, boldText)
        y += 20f

        var pageNum = 1
        agreements.forEach { a ->
            if (y > 795f) {
                pdf.finishPage(page)
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNum).create())
                c = page.canvas
                y = 44f
            }
            c.drawText("#${a.billNo}", 30f, y, bodyText)
            c.drawText(a.name.take(24), 72f, y, bodyText)
            c.drawText(Formatters.formatDate(a.date), 240f, y, bodyText)
            c.drawText(Formatters.money(a.total), 325f, y, bodyText)
            c.drawText(Formatters.money(a.advance), 408f, y, bodyText)
            c.drawText(Formatters.money(a.balance), 492f, y, bodyText)
            c.drawLine(24f, y + 6f, 571f, y + 6f, linePaint)
            y += 20f
        }

        pdf.finishPage(page)
        FileOutputStream(file).use { out -> pdf.writeTo(out) }
        pdf.close()
        shareFile(context, file, "application/pdf", "Share Summary PDF")
    }

    private fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
