package com.ripple.filemanager.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

sealed class DocumentSource {
    data class Pdf(val file: File) : DocumentSource()
    data class Docx(val file: File) : DocumentSource()
    data class Txt(val file: File) : DocumentSource()
    data class Markdown(val file: File) : DocumentSource()
}

interface DocumentRenderer : AutoCloseable {
    val pageCount: Int
    suspend fun renderPage(pageIndex: Int, width: Int): Bitmap?
}

class NativePdfRenderer(private val file: File) : DocumentRenderer {
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var pdfRenderer: PdfRenderer? = null
    
    init {
        try {
            fileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            pdfRenderer = PdfRenderer(fileDescriptor!!)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override val pageCount: Int
        get() = pdfRenderer?.pageCount ?: 0

    override suspend fun renderPage(pageIndex: Int, width: Int): Bitmap? = withContext(Dispatchers.IO) {
        val renderer = pdfRenderer ?: return@withContext null
        if (pageIndex < 0 || pageIndex >= renderer.pageCount) return@withContext null

        synchronized(renderer) {
            try {
                val page = renderer.openPage(pageIndex)
                // Calculate height to maintain aspect ratio
                val height = (width.toFloat() / page.width * page.height).toInt()
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                // Fill with white background
                val canvas = Canvas(bitmap)
                canvas.drawColor(Color.WHITE)
                
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                return@withContext bitmap
            } catch (e: Exception) {
                e.printStackTrace()
                return@withContext null
            }
        }
    }

    override fun close() {
        pdfRenderer?.close()
        fileDescriptor?.close()
    }
}

class SyntheticDocumentRenderer(
    private val context: Context,
    private val file: File,
    private val type: DocumentSource
) : DocumentRenderer {
    
    // A4 Aspect ratio ~ 1.414
    private val PAGE_ASPECT_RATIO = 1.414f
    
    private var pages: List<CharSequence> = emptyList()
    
    // Default synthetic width for rendering (will scale down for thumbnails)
    private val RENDER_WIDTH = 1200
    private val RENDER_HEIGHT = (RENDER_WIDTH * PAGE_ASPECT_RATIO).toInt()
    
    private val textPaint = TextPaint().apply {
        isAntiAlias = true
        textSize = 40f
        color = Color.BLACK
        typeface = Typeface.DEFAULT
    }

    private val margin = 80
    private val contentWidth = RENDER_WIDTH - (margin * 2)
    private val contentHeight = RENDER_HEIGHT - (margin * 2)

    init {
        // We load synchronously here just to initialize pageCount
        // In a real large-scale app, we might paginate asynchronously
        loadAndPaginate()
    }

    private fun loadAndPaginate() {
        val fullText = try {
            when (type) {
                is DocumentSource.Docx -> parseDocx()
                else -> parseText()
            }
        } catch (t: Throwable) {
            "Error loading document: ${t.localizedMessage ?: "Unknown error"}"
        }
        
        if (fullText.isBlank()) {
            pages = listOf("Empty Document")
            return
        }

        val newPages = mutableListOf<CharSequence>()
        var currentIndex = 0
        
        while (currentIndex < fullText.length) {
            val staticLayout = StaticLayout.Builder.obtain(fullText, currentIndex, fullText.length, textPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0f, 1.2f)
                .setIncludePad(false)
                .build()
                
            var linesToFit = 0
            var currentHeight = 0
            
            for (i in 0 until staticLayout.lineCount) {
                currentHeight = staticLayout.getLineBottom(i)
                if (currentHeight > contentHeight) {
                    break
                }
                linesToFit = i + 1
            }
            
            if (linesToFit <= 0) {
                linesToFit = 1
            }
            
            val endOffset = staticLayout.getLineEnd(linesToFit - 1)
            if (endOffset > currentIndex) {
                newPages.add(fullText.subSequence(currentIndex, endOffset))
                currentIndex = endOffset
            } else {
                // Safeguard against infinite loop if character does not fit on page
                val nextAdvance = (currentIndex + 1).coerceAtMost(fullText.length)
                newPages.add(fullText.subSequence(currentIndex, nextAdvance))
                currentIndex = nextAdvance
            }
        }
        
        pages = if (newPages.isEmpty()) listOf("Empty Document") else newPages
    }

    private fun isBinaryFile(file: File): Boolean {
        val ext = file.extension.lowercase(Locale.getDefault())
        if (ext in setOf("xlsx", "xls", "pptx", "ppt", "doc", "ods", "odp", "zip", "rar", "7z", "tar", "gz", "apk", "exe", "bin", "so", "class")) {
            return true
        }
        return try {
            file.inputStream().use { input ->
                val buffer = ByteArray(512)
                val read = input.read(buffer)
                if (read > 0) {
                    buffer.take(read).any { it == 0.toByte() }
                } else false
            }
        } catch (e: Exception) {
            false
        }
    }

    private fun parseText(): CharSequence {
        if (isBinaryFile(file)) {
            val ext = file.extension.uppercase(Locale.getDefault())
            return "This file ($ext) is a binary document format and cannot be displayed as plain text.\n\nPlease open this file using a compatible app (such as Google Sheets, Microsoft 365, or WPS Office)."
        }
        return try {
            file.readText()
        } catch (e: Exception) {
            "Error reading file: ${e.message}"
        }
    }

    private fun parseDocx(): CharSequence {
        return try {
            java.util.zip.ZipFile(file).use { zip ->
                val entry = zip.getEntry("word/document.xml") 
                    ?: return@use "Document structure not recognized (missing word/document.xml)."
                
                zip.getInputStream(entry).use { inputStream ->
                    val parser = android.util.Xml.newPullParser()
                    parser.setInput(inputStream, "UTF-8")
                    val sb = StringBuilder()
                    var eventType = parser.eventType

                    while (eventType != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                        val name = parser.name?.substringAfter(':') ?: ""
                        when (eventType) {
                            org.xmlpull.v1.XmlPullParser.START_TAG -> {
                                when (name) {
                                    "t" -> {
                                        val text = try { parser.nextText() } catch (e: Exception) { "" }
                                        sb.append(text)
                                    }
                                    "br", "cr" -> sb.append("\n")
                                    "tab" -> sb.append("\t")
                                }
                            }
                            org.xmlpull.v1.XmlPullParser.END_TAG -> {
                                when (name) {
                                    "p" -> sb.append("\n\n")
                                    "tr" -> sb.append("\n")
                                    "tc" -> sb.append("  |  ")
                                }
                            }
                        }
                        eventType = try { parser.next() } catch (e: Exception) { org.xmlpull.v1.XmlPullParser.END_DOCUMENT }
                    }
                    val cleanText = sb.toString().trim()
                    if (cleanText.isEmpty()) "This document contains no readable text." else cleanText
                }
            }
        } catch (t: Throwable) {
            android.util.Log.e("DocumentRenderer", "Failed to parse DOCX file", t)
            "Unable to parse DOCX: ${t.localizedMessage ?: "Invalid file structure"}"
        }
    }

    override val pageCount: Int
        get() = pages.size

    override suspend fun renderPage(pageIndex: Int, width: Int): Bitmap? = withContext(Dispatchers.IO) {
        if (pageIndex < 0 || pageIndex >= pages.size) return@withContext null

        val text = pages[pageIndex]
        
        val height = (width * PAGE_ASPECT_RATIO).toInt()
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val scale = width.toFloat() / RENDER_WIDTH.toFloat()
        canvas.scale(scale, scale)

        val staticLayout = StaticLayout.Builder.obtain(text, 0, text.length, textPaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, 1.2f)
            .setIncludePad(false)
            .build()
            
        canvas.translate(margin.toFloat(), margin.toFloat())
        staticLayout.draw(canvas)
        
        return@withContext bitmap
    }

    override fun close() {
        // Nothing to close
    }
}
