package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.OrderEntity
import java.io.File
import java.io.FileOutputStream

data class PicklistRow(
    val sNo: Int,
    val itemName: String,
    val qty: Int
)

object PdfExporter {

    fun exportAndSharePicklistPdf(
        context: Context,
        title: String,
        totalOrders: Int,
        rows: List<PicklistRow>
    ): Intent? {
        return runCatching {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.parseColor("#1E1B4B")
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = Paint().apply {
                color = Color.parseColor("#475569")
                textSize = 11f
            }
            val headerPaint = Paint().apply {
                color = Color.parseColor("#0F172A")
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#1E293B")
                textSize = 11f
            }
            val linePaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                strokeWidth = 1f
            }

            canvas.drawText("Quick_OMS", 32f, 44f, titlePaint)
            canvas.drawText(title, 32f, 64f, subPaint)
            canvas.drawText("Total Orders: $totalOrders", 32f, 88f, headerPaint)
            canvas.drawText("Unique Items: ${rows.size}", 420f, 88f, headerPaint)
            canvas.drawLine(32f, 100f, 563f, 100f, linePaint)

            canvas.drawText("S.No", 36f, 120f, headerPaint)
            canvas.drawText("Item Name", 86f, 120f, headerPaint)
            canvas.drawText("Qty", 510f, 120f, headerPaint)
            canvas.drawLine(32f, 128f, 563f, 128f, linePaint)

            var y = 148f
            rows.take(28).forEach { row ->
                canvas.drawText(row.sNo.toString(), 40f, y, bodyPaint)
                canvas.drawText(row.itemName.take(58), 86f, y, bodyPaint)
                canvas.drawText(row.qty.toString(), 515f, y, headerPaint)
                canvas.drawLine(32f, y + 8f, 563f, y + 8f, linePaint)
                y += 23f
            }

            doc.finishPage(page)

            val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val file = File(dir, "Inventory_Picklist_${System.currentTimeMillis()}.pdf")
            FileOutputStream(file).use { doc.writeTo(it) }
            doc.close()

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }.getOrNull()
    }

    fun exportAndShareLabelsPdf(
        context: Context,
        orders: List<OrderEntity>
    ): Intent? {
        return runCatching {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            val boxPaint = Paint().apply {
                color = Color.parseColor("#0F172A")
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
            }
            val titlePaint = Paint().apply {
                color = Color.parseColor("#0F172A")
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#334155")
                textSize = 10f
            }

            val cols = 2
            val cardW = 255f
            val cardH = 180f
            orders.take(8).forEachIndexed { index, order ->
                val col = index % cols
                val row = index / cols
                val left = 32f + col * (cardW + 20f)
                val top = 36f + row * (cardH + 16f)
                canvas.drawRect(left, top, left + cardW, top + cardH, boxPaint)
                canvas.drawText("${order.storeName} [${order.marketplace}]", left + 10f, top + 22f, titlePaint)
                canvas.drawText("Courier: ${order.courier}", left + 10f, top + 40f, bodyPaint)
                canvas.drawText("AWB: ${order.awb}", left + 10f, top + 58f, titlePaint)
                // Draw simple barcode stripes
                var bx = left + 14f
                order.awb.forEachIndexed { bi, ch ->
                    val w = if (ch.code % 2 == 0) 3f else 1.5f
                    if (bi < 28) {
                        canvas.drawRect(bx, top + 68f, bx + w, top + 106f, titlePaint)
                        bx += w + 3.5f
                    }
                }
                canvas.drawText("SKU: ${order.sku} | Size: ${order.size} | Qty: ${order.qty}", left + 10f, top + 128f, bodyPaint)
                canvas.drawText("Order: ${order.orderId.take(22)}", left + 10f, top + 148f, bodyPaint)
            }

            doc.finishPage(page)

            val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val file = File(dir, "labels_${System.currentTimeMillis()}.pdf")
            FileOutputStream(file).use { doc.writeTo(it) }
            doc.close()

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }.getOrNull()
    }
}
