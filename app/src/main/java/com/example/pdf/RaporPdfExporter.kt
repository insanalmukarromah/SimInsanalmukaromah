package com.example.pdf

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.RaporRecord
import com.example.data.model.RaporStatus
import com.example.data.model.SchoolProfile
import com.example.domain.HijriCalendar
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.Locale

object RaporPdfExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    fun writePdfToStream(
        context: Context,
        rapor: RaporRecord,
        school: SchoolProfile,
        outputStream: OutputStream
    ) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        drawRaporPage(context, page.canvas, rapor, school)
        document.finishPage(page)
        document.writeTo(outputStream)
        document.close()
    }

    fun exportToCacheAndShareIntent(
        context: Context,
        rapor: RaporRecord,
        school: SchoolProfile
    ): Intent {
        val dir = File(context.cacheDir, "rapor").apply { mkdirs() }
        val safeName = rapor.studentName.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val file = File(dir, "Rapor_${safeName}_${rapor.id}.pdf")
        FileOutputStream(file).use { out ->
            writePdfToStream(context, rapor, school, out)
        }
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "e-Rapor Santri - ${rapor.studentName}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

    fun printRapor(
        context: Context,
        rapor: RaporRecord,
        school: SchoolProfile
    ) {
        val activity = context.findActivity() ?: context
        val printManager = activity.getSystemService(Context.PRINT_SERVICE) as PrintManager
        val jobName = "eRapor_${rapor.studentName.replace(Regex("[^a-zA-Z0-9_-]"), "_")}"
        val adapter = object : PrintDocumentAdapter() {
            private var pdfDocument: PrintedPdfDocument? = null

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                pdfDocument?.close()
                pdfDocument = PrintedPdfDocument(activity, newAttributes)
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val doc = pdfDocument ?: run {
                    callback.onWriteFailed("Dokumen cetak belum siap")
                    return
                }
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
                val page = doc.startPage(pageInfo)
                if (cancellationSignal?.isCanceled == true) {
                    doc.close()
                    pdfDocument = null
                    callback.onWriteCancelled()
                    return
                }
                drawRaporPage(activity, page.canvas, rapor, school)
                doc.finishPage(page)
                try {
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        doc.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.localizedMessage)
                } finally {
                    doc.close()
                    pdfDocument = null
                }
            }

            override fun onFinish() {
                pdfDocument?.close()
                pdfDocument = null
            }
        }
        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .build()
        printManager.print(jobName, adapter, attrs)
    }

    private fun drawRaporPage(
        context: Context,
        canvas: Canvas,
        rapor: RaporRecord,
        school: SchoolProfile
    ) {
        val blueColor = Color.rgb(0, 90, 141)
        val darkBlue = Color.rgb(0, 59, 94)
        val goldColor = Color.rgb(200, 147, 18)
        val softBlue = Color.rgb(237, 244, 250)
        val inkColor = Color.rgb(15, 37, 55)
        val mutedColor = Color.rgb(74, 96, 115)

        val bgPaint = Paint().apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

        // Top Blue Banner
        val headerPaint = Paint().apply { color = blueColor }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 116f, headerPaint)

        // Gold Accent Bar
        val goldPaint = Paint().apply { color = goldColor }
        canvas.drawRect(0f, 116f, PAGE_WIDTH.toFloat(), 122f, goldPaint)

        // Logo
        val rawLogo = BitmapFactory.decodeResource(context.resources, R.drawable.logo_insan_al_mukaromah)
        if (rawLogo != null) {
            val scaledLogo = Bitmap.createScaledBitmap(rawLogo, 72, 72, true)
            canvas.drawBitmap(scaledLogo, 34f, 22f, null)
        }

        // Header Text
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            color = Color.rgb(225, 242, 252)
            textSize = 11f
            isAntiAlias = true
        }
        canvas.drawText(school.schoolName.uppercase(Locale.getDefault()), 122f, 44f, titlePaint)
        canvas.drawText("LAPORAN HASIL BELAJAR & PERKEMBANGAN SANTRI (e-RAPOR)", 122f, 64f, subtitlePaint)
        canvas.drawText("Alamat: ${school.address}  •  NSLPQ: ${school.nslpq.ifBlank { "-" }}", 122f, 82f, subtitlePaint)
        canvas.drawText("Tahun Ajaran: ${rapor.academicYear}", 122f, 99f, subtitlePaint)

        // Student Info Box
        val cardPaint = Paint().apply { color = softBlue }
        val borderPaint = Paint().apply {
            color = Color.rgb(213, 227, 238)
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
        }
        val infoRect = RectF(34f, 142f, PAGE_WIDTH - 34f, 228f)
        canvas.drawRoundRect(infoRect, 10f, 10f, cardPaint)
        canvas.drawRoundRect(infoRect, 10f, 10f, borderPaint)

        val labelPaint = Paint().apply {
            color = mutedColor
            textSize = 11f
            isAntiAlias = true
        }
        val valuePaint = Paint().apply {
            color = inkColor
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        canvas.drawText("Nama Santri", 50f, 166f, labelPaint)
        canvas.drawText(": ${rapor.studentName}", 145f, 166f, valuePaint)
        canvas.drawText("ID Santri", 50f, 188f, labelPaint)
        canvas.drawText(": ${rapor.studentCode.ifBlank { rapor.studentId }}", 145f, 188f, valuePaint)
        canvas.drawText("Kelas / Rombel", 50f, 210f, labelPaint)
        canvas.drawText(": ${rapor.className}", 145f, 210f, valuePaint)

        val todayKey = HijriCalendar.todayDateKey()
        val hijri = HijriCalendar.toHijri(todayKey, school.hijriOffsetDays.toInt())
        canvas.drawText("Tanggal Cetak", 345f, 166f, labelPaint)
        canvas.drawText(": ${HijriCalendar.formatGregorianIndonesian(todayKey)}", 430f, 166f, valuePaint)
        canvas.drawText("Kalender Hijriyah", 345f, 188f, labelPaint)
        canvas.drawText(": ${hijri.formatted()}", 430f, 188f, valuePaint)
        canvas.drawText("Status Rapor", 345f, 210f, labelPaint)
        canvas.drawText(": ${rapor.statusEnum.label}", 430f, 210f, valuePaint)

        // Scores Table Header
        val sectionTitle = Paint().apply {
            color = darkBlue
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("CAPAIAN KOMPETENSI AKADEMIK & KARAKTER", 34f, 260f, sectionTitle)

        var y = 276f
        canvas.drawRect(34f, y, PAGE_WIDTH - 34f, y + 30f, headerPaint)
        val thPaint = Paint().apply {
            color = Color.WHITE
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("No", 46f, y + 19f, thPaint)
        canvas.drawText("Aspek Penilaian", 82f, y + 19f, thPaint)
        canvas.drawText("Nilai", 380f, y + 19f, thPaint)
        canvas.drawText("Predikat", 455f, y + 19f, thPaint)
        y += 30f

        val rows = listOf(
            "Bacaan Al-Qur'an / Iqro (Hanca)" to rapor.quranScore,
            "Hafalan Al-Qur'an & Do'a Harian" to rapor.memorizationScore,
            "Fiqh Ibadah Praktis" to rapor.fiqhScore,
            "Sejarah Islam & Kisah Teladan" to rapor.historyScore,
            "Akhlak & Kedisiplinan Ibadah" to rapor.characterScore
        )

        val rowTextPaint = Paint().apply {
            color = inkColor
            textSize = 11.5f
            isAntiAlias = true
        }

        rows.forEachIndexed { idx, (subject, score) ->
            val rowBg = if (idx % 2 == 0) Color.WHITE else Color.rgb(248, 251, 254)
            canvas.drawRect(34f, y, PAGE_WIDTH - 34f, y + 32f, Paint().apply { color = rowBg })
            canvas.drawRect(34f, y, PAGE_WIDTH - 34f, y + 32f, borderPaint)
            canvas.drawText("${idx + 1}", 48f, y + 20f, rowTextPaint)
            canvas.drawText(subject, 82f, y + 20f, rowTextPaint)
            canvas.drawText(score.toString(), 385f, y + 20f, valuePaint)
            canvas.drawText(scorePredikat(score), 455f, y + 20f, rowTextPaint)
            y += 32f
        }

        // Average Row
        val avg = String.format(Locale.US, "%.1f", rapor.averageScore)
        canvas.drawRect(34f, y, PAGE_WIDTH - 34f, y + 32f, Paint().apply { color = Color.rgb(255, 243, 206) })
        canvas.drawRect(34f, y, PAGE_WIDTH - 34f, y + 32f, borderPaint)
        canvas.drawText("Rata-Rata Keseluruhan", 82f, y + 20f, valuePaint)
        canvas.drawText(avg, 382f, y + 20f, valuePaint)
        canvas.drawText(scorePredikat(rapor.averageScore.toLong()), 455f, y + 20f, valuePaint)
        y += 58f

        // Teacher Note
        canvas.drawText("CATATAN PERKEMBANGAN KARAKTER & PESAN GURU", 34f, y, sectionTitle)
        y += 14f
        val noteRect = RectF(34f, y, PAGE_WIDTH - 34f, y + 115f)
        canvas.drawRoundRect(noteRect, 10f, 10f, cardPaint)
        canvas.drawRoundRect(noteRect, 10f, 10f, borderPaint)
        drawWrappedText(
            canvas,
            rapor.teacherNote.ifBlank { "Terus tingkatkan semangat belajar dan murojaah bersama orang tua di rumah." },
            48f,
            y + 24f,
            PAGE_WIDTH - 96f,
            rowTextPaint
        )
        y += 145f

        // Signatures
        canvas.drawText("Mengetahui,", 56f, y, labelPaint)
        canvas.drawText("Wali Kelas,", 380f, y, labelPaint)
        y += 16f
        canvas.drawText("Kepala Madrasah", 56f, y, valuePaint)
        canvas.drawText(rapor.className, 380f, y, valuePaint)

        if (rapor.statusEnum == RaporStatus.APPROVED) {
            val sealPaint = Paint().apply {
                color = Color.rgb(30, 126, 72)
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
            }
            val sealRect = RectF(54f, y + 12f, 235f, y + 52f)
            canvas.drawRoundRect(sealRect, 6f, 6f, sealPaint)
            val sealText = Paint().apply {
                color = Color.rgb(30, 126, 72)
                textSize = 10f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            canvas.drawText("DISAHKAN SECARA DIGITAL", 64f, y + 29f, sealText)
            canvas.drawText(rapor.approvedAtText.ifBlank { "Terverifikasi" }, 64f, y + 43f, sealText)
        }

        y += 74f
        canvas.drawText(
            rapor.approvedByName.ifBlank { school.headmasterName.ifBlank { "(..................................)" } },
            56f,
            y,
            valuePaint
        )
        canvas.drawText(
            rapor.teacherName.ifBlank { "(..................................)" },
            380f,
            y,
            valuePaint
        )

        // Footer Gold Line
        canvas.drawRect(34f, PAGE_HEIGHT - 44f, PAGE_WIDTH - 34f, PAGE_HEIGHT - 42f, goldPaint)
        canvas.drawText(
            "SIM-IAM • Sistem Informasi Madrasah Insan Al Mukaromah (Paperless & Real-Time)",
            34f,
            PAGE_HEIGHT - 24f,
            labelPaint
        )
    }

    private fun scorePredikat(score: Long): String = when {
        score >= 90 -> "Mumtaz (A)"
        score >= 80 -> "Jayyid Jiddan (B)"
        score >= 70 -> "Jayyid (C)"
        else -> "Perlu Bimbingan (D)"
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        startX: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint
    ) {
        val words = text.split(" ")
        var line = StringBuilder()
        var y = startY
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) > maxWidth) {
                canvas.drawText(line.toString(), startX, y, paint)
                line = StringBuilder(word)
                y += 18f
            } else {
                line = StringBuilder(candidate)
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line.toString(), startX, y, paint)
        }
    }
}
