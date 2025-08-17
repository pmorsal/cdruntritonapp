package com.example.cdruntriton.ui.common

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import java.io.File
import java.io.FileOutputStream
import java.util.Date
import java.util.Locale

object ReceiptPdf {

    // Debe coincidir con el <provider> del AndroidManifest:
    // android:authorities="${applicationId}.fileprovider"
    private const val AUTHORITY_SUFFIX = ".fileprovider"

    enum class Footer { TIENDA, CUOTAS }

    private fun qrBitmap(text: String, size: Int = 512): Bitmap {
        val matrix: BitMatrix = MultiFormatWriter().encode(text, BarcodeFormat.QR_CODE, size, size)
        return Bitmap.createBitmap(matrix.width, matrix.height, Bitmap.Config.ARGB_8888).apply {
            for (x in 0 until matrix.width) {
                for (y in 0 until matrix.height) {
                    setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
        }
    }

    /** Recibo de cuota */
    fun generarReciboCuota(
        context: Context,
        refId: String,
        socioNombre: String?,
        socioId: String?,
        importe: Double,
        fecha: Date = Date(),
        logo: Bitmap? = null,
        footer: Footer = Footer.CUOTAS
    ): Uri {
        val width = 595; val height = 842
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(width, height, 1).create())
        val c = page.canvas

        val pTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK; textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
        }
        val pText = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 12f }
        val pGray = Paint().apply { color = Color.LTGRAY }

        // Encabezado
        c.drawRect(0f, 0f, width.toFloat(), 70f, pGray)
        logo?.let { c.drawBitmap(Bitmap.createScaledBitmap(it, 60, 60, true), 20f, 5f, null) }
        c.drawText("RECIBO DE CUOTA · C.D. RUNTRITON", 90f, 30f, pTitle)
        c.drawText("Comprobante de pago para uso del carnet", 90f, 50f, pText)

        // Datos
        var y = 100f
        val eur = String.format(Locale("es", "ES"), "%.2f €", importe)
        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es","ES"))

        fun line(label: String, value: String) {
            c.drawText(label, 30f, y, pText)
            c.drawText(value, 220f, y, pText)
            y += 22f
        }
        line("Referencia:", refId)
        line("Fecha:", sdf.format(fecha))
        line("Socio:", socioNombre.orEmpty())
        line("N.º de socio:", socioId.orEmpty())
        line("Importe:", eur)

        y += 16f
        c.drawText("Instrucciones:", 30f, y, pTitle); y += 20f
        c.drawText("Guarde este comprobante y muéstrelo con su identificación.", 30f, y, pText); y += 18f
        c.drawText("Puede usar su carnet digital desde la app. Consultas en tesorería.", 30f, y, pText)

        // QR
        val qr = qrBitmap("RUNTRITON|CUOTA|$refId|$eur|$socioId")
        c.drawBitmap(Bitmap.createScaledBitmap(qr, 200, 200, true), 360f, 140f, null)

        // Pie
        val footY = height - 80f
        c.drawLine(30f, footY, width - 30f, footY, Paint().apply { color = Color.DKGRAY })
        val pie = when (footer) {
            Footer.CUOTAS -> "Tesorería · tesorera.runtriton@gmail.com · runtriton.com"
            Footer.TIENDA -> "Vestuario · K’laito Boutique · 10–14h L–S · 968 50 82 61 · vestuario.runtriton@gmail.com"
        }
        c.drawText(pie, 30f, footY + 20f, pText)

        doc.finishPage(page)

        val base = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
        val dir = File(base, "recibos").apply { mkdirs() }
        val outFile = File(dir, "ReciboCuota_${refId}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}$AUTHORITY_SUFFIX",
            outFile
        )
    }

    /** Ticket de evento */
    fun generarTicketEvento(
        context: Context,
        refId: String,
        eventoNombre: String,
        socioNombre: String?,
        socioNumero: String?,
        importe: Double,
        fecha: Date = Date(),
        logo: Bitmap? = null
    ): Uri {
        val width = 595; val height = 842
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(width, height, 1).create())
        val c = page.canvas

        val pTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 20f; typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD) }
        val pText  = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 12f }
        val pGray  = Paint().apply { color = Color.LTGRAY }

        // Header
        c.drawRect(0f, 0f, width.toFloat(), 70f, pGray)
        logo?.let { c.drawBitmap(Bitmap.createScaledBitmap(it, 60, 60, true), 20f, 5f, null) }
        c.drawText("TICKET DE INSCRIPCIÓN · C.D. RUNTRITON", 90f, 30f, pTitle)
        c.drawText("Comprobante de pago de evento", 90f, 50f, pText)

        var y = 100f
        val eur = String.format(Locale("es","ES"), "%.2f €", importe)
        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es","ES"))

        fun line(l: String, v: String) { c.drawText(l, 30f, y, pText); c.drawText(v, 220f, y, pText); y += 22f }
        line("Referencia:", refId)
        line("Fecha:", sdf.format(fecha))
        line("Evento:", eventoNombre)
        line("Socio:", socioNombre.orEmpty())
        line("Nº de socio:", socioNumero.orEmpty())
        line("Importe:", eur)

        y += 14f
        c.drawText("Instrucciones:", 30f, y, pTitle); y += 20f
        c.drawText("Presenta este ticket en el control del evento junto a tu identificación.", 30f, y, pText)

        val qr = qrBitmap("RUNTRITON|EVENTO|$refId|$eventoNombre|$eur")
        c.drawBitmap(Bitmap.createScaledBitmap(qr, 200, 200, true), 360f, 140f, null)

        val footY = height - 80f
        c.drawLine(30f, footY, width - 30f, footY, Paint().apply { color = Color.DKGRAY })
        c.drawText("Tesorería · tesorera.runtriton@gmail.com · runtriton.com", 30f, footY + 20f, pText)

        doc.finishPage(page)

        val base = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
        val dir  = File(base, "tickets").apply { mkdirs() }
        val safeEvent = eventoNombre.replace(Regex("[^\\w\\-]+"), "_")
        val outFile = File(dir, "Ticket_${safeEvent}_${refId}.pdf")

        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}$AUTHORITY_SUFFIX",
            outFile
        )
    }
    fun enviarPorEmail(context: Context, pdfUri: Uri, para: String? = null) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, pdfUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            putExtra(Intent.EXTRA_SUBJECT, "Comprobante de cuota")
            para?.let { putExtra(Intent.EXTRA_EMAIL, arrayOf(it)) }
        }
        context.startActivity(Intent.createChooser(send, "Enviar comprobante"))
    }


    fun abrirPdf(context: Context, uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Abrir PDF"))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No hay visor de PDF instalado", Toast.LENGTH_LONG).show()
        }
    }
}