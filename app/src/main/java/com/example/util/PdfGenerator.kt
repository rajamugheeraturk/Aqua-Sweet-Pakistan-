package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.BomComponentItem
import com.example.data.model.Invoice
import com.example.data.model.InvoiceLineItem
import com.example.data.model.PlantAssembly
import com.example.data.model.PublicSettings
import com.example.data.model.Quotation
import com.example.data.model.formatPkr
import com.example.data.model.mapBomComponents
import com.example.data.model.mapInvoiceLines
import java.io.File
import java.io.FileOutputStream

object PdfGenerator {
    private const val PAGE_W = 595 // A4 pt
    private const val PAGE_H = 842
    private const val MARGIN = 36f
    private val NAVY = Color.rgb(11, 37, 69)
    private val SKY = Color.rgb(14, 165, 233)
    private val SKY_BG = Color.rgb(224, 242, 254)
    private val SLATE = Color.rgb(82, 101, 125)
    private val BORDER = Color.rgb(213, 223, 235)
    private val TEXT = Color.rgb(15, 30, 51)
    private val ROW_ALT = Color.rgb(246, 249, 252)

    fun generateAndShareInvoicePdf(
        context: Context,
        invoice: Invoice,
        settings: PublicSettings,
        logoBitmap: Bitmap?,
        jazzCashQrBitmap: Bitmap?
    ): File {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 1).create()
        val page = doc.startPage(pageInfo)
        val c = page.canvas

        var y = drawBrandHeader(context, c, settings, logoBitmap, "INVOICE", invoice.invoiceNumber)

        // Meta box
        val metaPaint = Paint().apply { color = ROW_ALT }
        c.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + 76f), 6f, 6f, metaPaint)
        val stroke = Paint().apply { color = BORDER; style = Paint.Style.STROKE; strokeWidth = 1f }
        c.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + 76f), 6f, 6f, stroke)

        val lbl = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SLATE; textSize = 8.5f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val valP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = TEXT; textSize = 10f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL) }
        val valBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NAVY; textSize = 10.5f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }

        c.drawText("BILL TO", MARGIN + 12f, y + 18f, lbl)
        c.drawText(invoice.customerName, MARGIN + 12f, y + 34f, valBold)
        c.drawText(invoice.customerPhone, MARGIN + 12f, y + 49f, valP)
        c.drawText(invoice.customerAddress.take(48), MARGIN + 12f, y + 64f, valP)

        val rightX = 365f
        c.drawText("INVOICE DATE:", rightX, y + 20f, lbl)
        c.drawText(invoice.invoiceDate, rightX + 82f, y + 20f, valP)
        c.drawText("DUE DATE:", rightX, y + 38f, lbl)
        c.drawText(invoice.dueDate.ifBlank { "On Receipt" }, rightX + 82f, y + 38f, valP)
        c.drawText("STATUS:", rightX, y + 58f, lbl)
        c.drawText(invoice.paymentStatus, rightX + 82f, y + 58f, valBold)

        y += 96f
        val lines: List<InvoiceLineItem> = mapInvoiceLines(invoice.lineItems)
        y = drawLineItemsTable(c, y, lines)

        // Totals + Optional SINGLE JazzCash QR
        val totalsTop = y + 14f
        if (settings.jazzCashQrEnabled && jazzCashQrBitmap != null) {
            val qrBox = RectF(MARGIN, totalsTop, MARGIN + 124f, totalsTop + 142f)
            c.drawRoundRect(qrBox, 8f, 8f, Paint().apply { color = Color.WHITE })
            c.drawRoundRect(qrBox, 8f, 8f, stroke)
            val qrLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = NAVY; textSize = 9.5f; textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            c.drawText(settings.jazzCashQrLabel.ifBlank { "JazzCash" }, qrBox.centerX(), totalsTop + 16f, qrLabel)
            val dest = Rect((MARGIN + 10f).toInt(), (totalsTop + 22f).toInt(), (MARGIN + 114f).toInt(), (totalsTop + 126f).toInt())
            c.drawBitmap(jazzCashQrBitmap, null, dest, Paint(Paint.FILTER_BITMAP_FLAG))
            val scanHint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SLATE; textSize = 7.5f; textAlign = Paint.Align.CENTER }
            c.drawText("Scan to Pay", qrBox.centerX(), totalsTop + 136f, scanHint)
        }

        val tx = 345f
        val rx = PAGE_W - MARGIN - 8f
        val rAlign = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = TEXT; textSize = 10f; textAlign = Paint.Align.RIGHT }
        val rBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 11.5f; textAlign = Paint.Align.RIGHT; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }

        var ty = totalsTop + 14f
        c.drawText("Subtotal", tx, ty, valP); c.drawText(formatPkr(invoice.subtotal), rx, ty, rAlign); ty += 18f
        if (invoice.discount > 0.0) {
            c.drawText("Discount", tx, ty, valP); c.drawText("- ${formatPkr(invoice.discount)}", rx, ty, rAlign); ty += 18f
        }
        if (invoice.taxAmount > 0.0) {
            c.drawText("Tax", tx, ty, valP); c.drawText(formatPkr(invoice.taxAmount), rx, ty, rAlign); ty += 18f
        }
        c.drawRoundRect(RectF(tx - 10f, ty - 14f, PAGE_W - MARGIN, ty + 12f), 5f, 5f, Paint().apply { color = NAVY })
        c.drawText("Grand Total", tx, ty + 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 10.5f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) })
        c.drawText(formatPkr(invoice.grandTotal), rx, ty + 2f, rBold)
        ty += 28f
        c.drawText("Amount Paid", tx, ty, valP); c.drawText(formatPkr(invoice.amountPaid), rx, ty, rAlign); ty += 18f
        c.drawText("Balance Due", tx, ty, valBold); c.drawText(formatPkr(invoice.balanceDue), rx, ty, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NAVY; textSize = 10.5f; textAlign = Paint.Align.RIGHT; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) })

        if (invoice.notes.isNotBlank()) {
            val ny = maxOf(totalsTop + 162f, ty + 28f)
            c.drawText("NOTES", MARGIN, ny, lbl)
            c.drawText(invoice.notes.take(110), MARGIN, ny + 14f, valP)
        }

        drawFooter(c, settings)
        doc.finishPage(page)

        val file = savePdf(context, "invoices", "Invoice_${invoice.invoiceNumber.replace(Regex("[^a-zA-Z0-9_-]"), "_")}.pdf", doc)
        doc.close()
        return file
    }

    fun generateAndShareQuotationPdf(
        context: Context,
        quote: Quotation,
        settings: PublicSettings,
        logoBitmap: Bitmap?
    ): File {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 1).create())
        val c = page.canvas

        var y = drawBrandHeader(context, c, settings, logoBitmap, "QUOTATION", quote.quoteNumber)
        val lbl = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SLATE; textSize = 8.5f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val valP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = TEXT; textSize = 10f }
        val valBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NAVY; textSize = 10.5f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }

        c.drawText("PREPARED FOR", MARGIN, y + 12f, lbl)
        c.drawText("${quote.customerName}  •  ${quote.customerPhone}", MARGIN, y + 28f, valBold)
        c.drawText("Project: ${quote.projectTitle}", MARGIN, y + 44f, valP)
        if (quote.validUntil.isNotBlank()) {
            c.drawText("Valid Until: ${quote.validUntil}", MARGIN, y + 58f, valP)
        }
        y += 74f
        val lines = mapInvoiceLines(quote.items)
        if (lines.isNotEmpty()) {
            y = drawLineItemsTable(c, y, lines)
            y += 18f
            val rx = PAGE_W - MARGIN - 8f
            c.drawRoundRect(RectF(340f, y - 14f, PAGE_W - MARGIN, y + 12f), 5f, 5f, Paint().apply { color = NAVY })
            c.drawText("Total Quote", 352f, y + 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 10.5f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) })
            c.drawText(formatPkr(quote.totalAmount), rx, y + 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 11f; textAlign = Paint.Align.RIGHT; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) })
            y += 28f
        }
        if (quote.requirements.isNotBlank()) {
            c.drawText("TECHNICAL SCOPE & REQUIREMENTS", MARGIN, y + 10f, lbl)
            c.drawText(quote.requirements.take(100), MARGIN, y + 26f, valP)
        }
        drawFooter(c, settings)
        doc.finishPage(page)

        val file = savePdf(context, "quotes", "Quote_${quote.quoteNumber.replace(Regex("[^a-zA-Z0-9_-]"), "_")}.pdf", doc)
        doc.close()
        return file
    }

    fun generateAndShareBomPdf(
        context: Context,
        bom: PlantAssembly,
        settings: PublicSettings,
        logoBitmap: Bitmap?
    ): File {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 1).create())
        val c = page.canvas

        var y = drawBrandHeader(context, c, settings, logoBitmap, "INTERNAL BOM REPORT", bom.plantCode)
        val lbl = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SLATE; textSize = 8.5f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val valP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = TEXT; textSize = 9.5f }
        val boldP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NAVY; textSize = 10f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }

        c.drawText("CONFIDENTIAL — ADMIN INTERNAL RECORD ONLY", MARGIN, y + 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(185, 28, 28); textSize = 8.5f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) })
        y += 22f
        c.drawText("${bom.plantName} (${bom.plantCapacity})", MARGIN, y + 6f, boldP)
        c.drawText("Status: ${bom.status}  •  Date: ${bom.assemblyDate}  •  Order: ${bom.orderNumber.ifBlank { "-" }}", MARGIN, y + 20f, valP)
        y += 34f

        val comps: List<BomComponentItem> = mapBomComponents(bom.components)
        val lines = comps.map { InvoiceLineItem("${it.name} [${it.bucket.label}]", it.qty, it.unitCost) }
        y = drawLineItemsTable(c, y, lines)
        y += 18f

        c.drawText("COST SUMMARY", MARGIN, y, lbl); y += 14f
        val costs = listOf(
            "Membranes" to bom.membraneCost,
            "Pumps" to bom.pumpCost,
            "Filters" to bom.filterCost,
            "Fittings" to bom.fittingsCost,
            "Tanks/Vessels" to bom.tankCost,
            "Electrical" to bom.electricalCost,
            "Other Materials" to bom.otherMaterialCost,
            "Labour" to bom.labourCost,
            "Transportation" to bom.transportationCost,
            "Other Expenses" to bom.otherExpenses
        ).filter { it.second > 0.0 }
        for ((k, v) in costs) {
            c.drawText(k, MARGIN, y, valP)
            c.drawText(formatPkr(v), 260f, y, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = TEXT; textSize = 9.5f; textAlign = Paint.Align.RIGHT })
            y += 14f
        }
        y += 6f
        c.drawRoundRect(RectF(MARGIN, y - 12f, 270f, y + 12f), 5f, 5f, Paint().apply { color = NAVY })
        c.drawText("TOTAL ASSEMBLY COST", MARGIN + 8f, y + 3f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 9.5f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) })
        c.drawText(formatPkr(bom.totalAssemblyCost), 262f, y + 3f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 10f; textAlign = Paint.Align.RIGHT; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) })

        drawFooter(c, settings)
        doc.finishPage(page)

        val file = savePdf(context, "exports", "BOM_${bom.plantCode.replace(Regex("[^a-zA-Z0-9_-]"), "_")}.pdf", doc)
        doc.close()
        return file
    }

    fun sharePdf(context: Context, file: File, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun drawBrandHeader(
        context: Context,
        c: Canvas,
        settings: PublicSettings,
        logoBitmap: Bitmap?,
        docType: String,
        docNumber: String
    ): Float {
        c.drawRect(0f, 0f, PAGE_W.toFloat(), 108f, Paint().apply { color = NAVY })
        c.drawRect(0f, 108f, PAGE_W.toFloat(), 112f, Paint().apply { color = SKY })

        val logo = logoBitmap ?: try {
            BitmapFactory.decodeResource(context.resources, R.drawable.img_aqua_logo_icon)
        } catch (_: Exception) { null }

        if (logo != null) {
            c.drawBitmap(logo, null, Rect(MARGIN.toInt(), 22, (MARGIN + 62).toInt(), 84), Paint(Paint.FILTER_BITMAP_FLAG))
        }

        val nameX = MARGIN + 74f
        c.drawText(settings.companyName, nameX, 42f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 15f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) })
        c.drawText(settings.tagline, nameX, 57f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(186, 230, 253); textSize = 8.5f; letterSpacing = 0.08f })
        val contacts = listOfNotNull(
            "${settings.phonePrimary}  |  ${settings.phoneSecondary}",
            settings.email,
            settings.websiteUrl.takeIf { it.isNotBlank() }
        )
        var cy = 72f
        val cp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(226, 232, 240); textSize = 8f }
        for (line in contacts) {
            c.drawText(line, nameX, cy, cp); cy += 11f
        }

        c.drawText(docType, PAGE_W - MARGIN, 44f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(56, 189, 248); textSize = 16f; textAlign = Paint.Align.RIGHT; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) })
        c.drawText("# $docNumber", PAGE_W - MARGIN, 62f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 10f; textAlign = Paint.Align.RIGHT })

        return 130f
    }

    private fun drawLineItemsTable(c: Canvas, startY: Float, items: List<InvoiceLineItem>): Float {
        var y = startY
        c.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + 24f), 4f, 4f, Paint().apply { color = SKY_BG })
        val hp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = NAVY; textSize = 9f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val hpR = Paint(hp).apply { textAlign = Paint.Align.RIGHT }
        c.drawText("DESCRIPTION", MARGIN + 10f, y + 15f, hp)
        c.drawText("QTY", 355f, y + 15f, hpR)
        c.drawText("UNIT PRICE", 448f, y + 15f, hpR)
        c.drawText("AMOUNT", PAGE_W - MARGIN - 10f, y + 15f, hpR)
        y += 28f

        val rp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = TEXT; textSize = 9.5f }
        val rpR = Paint(rp).apply { textAlign = Paint.Align.RIGHT }
        val div = Paint().apply { color = BORDER; strokeWidth = 0.7f }

        items.take(18).forEachIndexed { idx, line ->
            if (idx % 2 == 1) {
                c.drawRect(MARGIN, y - 4f, PAGE_W - MARGIN, y + 18f, Paint().apply { color = ROW_ALT })
            }
            val desc = if (line.isService) "[Service] ${line.description}" else line.description
            c.drawText(desc.take(46), MARGIN + 10f, y + 10f, rp)
            val qtyStr = if (line.qty % 1.0 == 0.0) line.qty.toInt().toString() else String.format("%.1f", line.qty)
            c.drawText(qtyStr, 355f, y + 10f, rpR)
            c.drawText(formatPkr(line.unitPrice), 448f, y + 10f, rpR)
            c.drawText(formatPkr(line.amount), PAGE_W - MARGIN - 10f, y + 10f, rpR)
            y += 22f
            c.drawLine(MARGIN, y - 4f, PAGE_W - MARGIN, y - 4f, div)
        }
        return y
    }

    private fun drawFooter(c: Canvas, settings: PublicSettings) {
        c.drawLine(MARGIN, PAGE_H - 46f, PAGE_W - MARGIN, PAGE_H - 46f, Paint().apply { color = BORDER; strokeWidth = 1f })
        val fp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SLATE; textSize = 8f; textAlign = Paint.Align.CENTER }
        c.drawText(
            "${settings.companyName}  •  ${settings.phonePrimary} / ${settings.phoneSecondary}  •  ${settings.email}",
            PAGE_W / 2f,
            PAGE_H - 30f,
            fp
        )
        c.drawText("Thank you for choosing Aqua Sweet Pakistan — Water Purification Technologies.", PAGE_W / 2f, PAGE_H - 18f, fp)
    }

    private fun savePdf(context: Context, folder: String, fileName: String, doc: PdfDocument): File {
        val dir = File(context.cacheDir, folder).apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { doc.writeTo(it) }
        return file
    }
}
