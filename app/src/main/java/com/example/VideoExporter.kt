package com.example

import android.content.ContentValues
import android.content.Context
import android.graphics.*
import android.media.*
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer

object VideoExporter {

    /**
     * Converts a standard ARGB Bitmap to YUV420SemiPlanar (NV12) format for MediaCodec.
     */
    private fun convertBitmapToYUV420SP(width: Int, height: Int, bitmap: Bitmap, yuv: ByteArray) {
        val frameSize = width * height
        var yIndex = 0
        var uvIndex = frameSize

        val argb = IntArray(frameSize)
        bitmap.getPixels(argb, 0, width, 0, 0, width, height)

        for (j in 0 until height) {
            for (i in 0 until width) {
                val index = j * width + i
                val r = (argb[index] and 0xff0000) shr 16
                val g = (argb[index] and 0xff00) shr 8
                val b = argb[index] and 0xff

                var y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
                var u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                var v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128

                y = y.coerceIn(0, 255)
                u = u.coerceIn(0, 255)
                v = v.coerceIn(0, 255)

                yuv[yIndex++] = y.toByte()
                if (j % 2 == 0 && i % 2 == 0) {
                    if (uvIndex < yuv.size - 1) {
                        yuv[uvIndex++] = u.toByte()
                        yuv[uvIndex++] = v.toByte()
                    }
                }
            }
        }
    }

    /**
     * Wraps and chunks lines of text to fit within a given maximum width on a Canvas.
     */
    private fun wrapText(text: String, paint: Paint, maxWidth: Int): List<String> {
        val wrapped = mutableListOf<String>()
        val rawLines = text.split("\n")
        for (rawLine in rawLines) {
            if (rawLine.isBlank()) {
                wrapped.add("")
                continue
            }
            val words = rawLine.split(" ")
            var line = StringBuilder()
            for (word in words) {
                val testLine = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(testLine) <= maxWidth) {
                    line.append(if (line.isEmpty()) word else " $word")
                } else {
                    wrapped.add(line.toString())
                    line = StringBuilder(word)
                }
            }
            if (line.isNotEmpty()) {
                wrapped.add(line.toString())
            }
        }
        return wrapped
    }

    /**
     * Generates a high-definition H.264 MP4 video displaying the quote text with beautiful, slowly animating
     * Islamic aesthetic overlays (pulsing glow, slowly rotating golden Islamic geometric stars), embedding
     * the custom OGG audio track if it exists, and shares the result.
     */
    suspend fun generateIslamicVideo(
        context: Context,
        quoteText: String,
        audioFile: File?, // OGG or other audio file if available
        effectStyleIndex: Int = 0, // Selection from 30 styles
        resolutionIndex: Int = 1, // 0: 480p, 1: 720p, 2: 1080p, 3: 2K-1440p
        filterIndex: Int = 0,
        onProgress: (Float) -> Unit,
        onStatus: (String) -> Unit,
        showExportHijriDate: Boolean = false,
        showExportGregorianDate: Boolean = false,
        hijriDateStr: String = "",
        gregorianDateStr: String = "",
        customHeaderTitle: String = "قَالَ الإمَامُ عَلِيٌّ ﴿؏﴾",
        customFooterChannel: String = "@TechCsl | @wwgtr",
        starRotationSpeedMultiplier: Float = 1.0f,
        cinematicCameraZoomEnabled: Boolean = true,
        liveParticlesEnabled: Boolean = true,
        cinematicTextColorIndex: Int = 0,
        cinematicTextLayoutAlignment: Int = 0
    ): Uri? = withContext(Dispatchers.IO) {
        var width = 720
        var height = 1280
        var bitRate = 2500000
        when (resolutionIndex) {
            0 -> { // 480p
                width = 480
                height = 854
                bitRate = 1200000
            }
            1 -> { // 720p (HD)
                width = 720
                height = 1280
                bitRate = 2500000
            }
            2 -> { // 1080p (Full HD)
                width = 1080
                height = 1920
                bitRate = 5000000
            }
            3 -> { // 1440p (2K Ultra)
                width = 1440
                height = 2560
                bitRate = 8000000
            }
        }
        val frameRate = 30
        val seconds = 8 // 8 seconds of spiritual loops
        val totalFrames = frameRate * seconds
        val scaleFactor = width.toFloat() / 720f

        // Support Sadr/Ajuz on separate lines for poems
        val isOriginallyPoem = quoteText.contains("❊") || quoteText.contains("❀")
        val formattedQuoteText = if (isOriginallyPoem) {
            val rawLines = quoteText.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
            val formattedParts = mutableListOf<String>()
            for (line in rawLines) {
                val parts = when {
                    line.contains("❊") -> line.split("❊")
                    line.contains("❀") -> line.split("❀")
                    else -> listOf(line)
                }
                for (part in parts) {
                    val trimmed = part.trim()
                    if (trimmed.isNotEmpty()) {
                        formattedParts.add(trimmed)
                    }
                }
            }
            formattedParts.joinToString("\n")
        } else {
            quoteText
        }

        // Recognize word count and decide dynamic text size
        val words = formattedQuoteText.split("\\s+".toRegex()).filter { it.isNotBlank() }
        val wordCount = words.size
        val dynamicFontSize = when {
            wordCount < 12 -> 42f
            wordCount < 24 -> 34f
            wordCount < 40 -> 28f
            else -> 23f
        }
        
        val outputDirectory = File(context.cacheDir, "videos").apply { if (!exists()) mkdirs() }
        val tempVideoFile = File(outputDirectory, "imam_ali_video_${System.currentTimeMillis()}.mp4")
        
        onStatus("جاري تحضير الخلفية الصوتية المناسبة...")
        onProgress(0.02f)

        // Pre-resolve and download audio if needed so we can extract its format before MediaMuxer starts
        val finalAudioFile = if (audioFile != null && audioFile.exists()) {
            audioFile
        } else {
            val cachedDefault = File(context.cacheDir, "default_spiritual_instrumental.mp3")
            if (!cachedDefault.exists() || cachedDefault.length() == 0L) {
                try {
                    val url = java.net.URL("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3")
                    val conn = url.openConnection().apply {
                        connectTimeout = 8000
                        readTimeout = 8000
                    }
                    conn.getInputStream().use { input ->
                        FileOutputStream(cachedDefault).use { output ->
                            input.copyTo(output)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            if (cachedDefault.exists() && cachedDefault.length() > 0L) cachedDefault else null
        }

        // Setup Audio Extractor and format prior to creating starting muxer
        var audioExtractor: MediaExtractor? = null
        var audioFormat: MediaFormat? = null
        if (finalAudioFile != null && finalAudioFile.exists()) {
            try {
                audioExtractor = MediaExtractor().apply {
                    setDataSource(finalAudioFile.absolutePath)
                }
                for (i in 0 until audioExtractor.trackCount) {
                    val f = audioExtractor.getTrackFormat(i)
                    val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
                    if (mime.startsWith("audio/")) {
                        audioExtractor.selectTrack(i)
                        audioFormat = f
                        break
                    }
                }
                if (audioFormat == null) {
                    audioExtractor.release()
                    audioExtractor = null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                audioExtractor = null
                audioFormat = null
            }
        }

        onStatus("جاري تحضير ملف الفيديو عالي الدقة...")
        onProgress(0.05f)

        var mediaCodec: MediaCodec? = null
        var mediaMuxer: MediaMuxer? = null
        
        try {
            // Setup Video Format
            val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar)
                setInteger(MediaFormat.KEY_BIT_RATE, bitRate)
                setInteger(MediaFormat.KEY_FRAME_RATE, frameRate)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            mediaCodec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC).apply {
                configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                start()
            }

            mediaMuxer = MediaMuxer(tempVideoFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            
            val codec = mediaCodec!!
            val muxer = mediaMuxer!!

            // Setup custom paints & resources for drawing
            val customTypeface = try {
                androidx.core.content.res.ResourcesCompat.getFont(context, R.font.amiri_regular)
            } catch (e: Exception) {
                Typeface.SERIF
            }

            val bgPaint = Paint().apply { 
                isAntiAlias = true 
                colorFilter = getAndroidFilter(filterIndex)
            }
            val borderPaint = Paint().apply {
                isAntiAlias = true
                color = 0xFFE2C391.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 6f * scaleFactor
            }
            val titlePaint = Paint().apply {
                isAntiAlias = true
                color = 0xFFE2C391.toInt()
                textSize = 42f * scaleFactor
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(customTypeface, Typeface.BOLD)
            }
            val quotePaint = Paint().apply {
                isAntiAlias = true
                color = 0xFFFFFDD0.toInt()
                textSize = dynamicFontSize * scaleFactor
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(customTypeface, Typeface.NORMAL)
            }
            val footerPaint = Paint().apply {
                isAntiAlias = true
                color = 0xFFE2C391.toInt()
                textSize = 24f * scaleFactor
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(customTypeface, Typeface.BOLD)
                alpha = 200
            }
            
            val frameBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(frameBitmap)
            val yuvData = ByteArray(width * height * 3 / 2)

            var videoTrackIndex = -1
            var audioTrackIndex = -1
            var isMuxerStarted = false
            val bufferInfo = MediaCodec.BufferInfo()
            var isEncoderDone = false
            var inputFrameIndex = 0

            val startMuxingSafely = {
                if (videoTrackIndex == -1) {
                    try {
                        videoTrackIndex = muxer.addTrack(codec.outputFormat)
                        if (audioFormat != null) {
                            try {
                                audioTrackIndex = muxer.addTrack(audioFormat!!)
                            } catch (e: Throwable) {
                                e.printStackTrace()
                                try {
                                    audioExtractor?.release()
                                } catch (ex: Throwable) {}
                                
                                val cachedDefault = File(context.cacheDir, "default_spiritual_instrumental.mp3")
                                if (cachedDefault.exists() && cachedDefault.length() > 0L) {
                                    try {
                                        val defaultExtractor = MediaExtractor().apply {
                                            setDataSource(cachedDefault.absolutePath)
                                        }
                                        var defaultFormat: MediaFormat? = null
                                        for (i in 0 until defaultExtractor.trackCount) {
                                            val f = defaultExtractor.getTrackFormat(i)
                                            val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
                                            if (mime.startsWith("audio/")) {
                                                defaultExtractor.selectTrack(i)
                                                defaultFormat = f
                                                break
                                            }
                                        }
                                        if (defaultFormat != null) {
                                            audioExtractor = defaultExtractor
                                            audioFormat = defaultFormat
                                            audioTrackIndex = muxer.addTrack(defaultFormat)
                                        } else {
                                            audioTrackIndex = -1
                                            audioFormat = null
                                            audioExtractor = null
                                        }
                                    } catch (ex: Throwable) {
                                        audioTrackIndex = -1
                                        audioFormat = null
                                        audioExtractor = null
                                    }
                                } else {
                                    audioTrackIndex = -1
                                    audioFormat = null
                                    audioExtractor = null
                                }
                            }
                        }
                        muxer.start()
                        isMuxerStarted = true
                    } catch (e: Throwable) {
                        e.printStackTrace()
                    }
                }
            }

            onStatus("جاري تحضير التأثيرات والزخارف الـ (٣٠) الروحانية...")
            
            // Loop through all frames
            while (!isEncoderDone) {
                if (inputFrameIndex < totalFrames) {
                    val inputBufferIndex = codec.dequeueInputBuffer(10000)
                    if (inputBufferIndex >= 0) {
                        val inputBuffer = codec.getInputBuffer(inputBufferIndex) ?: continue
                        inputBuffer.clear()

                        // Configure colors based on selected visual style (30 options)
                        val bgColors = when (effectStyleIndex) {
                            0 -> intArrayOf(0xFF0C0202.toInt(), 0xFF240404.toInt(), 0xFF050101.toInt()) // Crimson Gem
                            1 -> intArrayOf(0xFF021B0B.toInt(), 0xFF063A1D.toInt(), 0xFF010E05.toInt()) // Emerald
                            2 -> intArrayOf(0xFF02071F.toInt(), 0xFF05114A.toInt(), 0xFF010312.toInt()) // Celestial Lapis
                            3 -> intArrayOf(0xFF1F1C02.toInt(), 0xFF4A4205.toInt(), 0xFF121001.toInt()) // Golden Aura
                            4 -> intArrayOf(0xFF000000.toInt(), 0xFF1C1C1C.toInt(), 0xFF050505.toInt()) // Royal Black
                            5 -> intArrayOf(0xFF15021F.toInt(), 0xFF31054A.toInt(), 0xFF0A0112.toInt()) // Amethyst
                            6 -> intArrayOf(0xFF021B1C.toInt(), 0xFF053E40.toInt(), 0xFF011213.toInt()) // Turquoise
                            7 -> intArrayOf(0xFF280C01.toInt(), 0xFF581F04.toInt(), 0xFF1A0701.toInt()) // Sunset Dawn
                            8 -> intArrayOf(0xFF2A111F.toInt(), 0xFF5D2D49.toInt(), 0xFF1A0A13.toInt()) // Rose Gold
                            9 -> intArrayOf(0xFF1F1702.toInt(), 0xFF443507.toInt(), 0xFF120E01.toInt()) // Oasis
                            10 -> intArrayOf(0xFF021F24.toInt(), 0xFF054854.toInt(), 0xFF011417.toInt()) // Deep Sea
                            11 -> intArrayOf(0xFF1A212E.toInt(), 0xFF35445E.toInt(), 0xFF11151D.toInt()) // Evening Mist
                            12 -> intArrayOf(0xFF2E0914.toInt(), 0xFF5E172B.toInt(), 0xFF19040A.toInt()) // Damascene Cherry
                            13 -> intArrayOf(0xFF0B0E26.toInt(), 0xFF1A2157.toInt(), 0xFF050714.toInt()) // Heavenly Dusk
                            14 -> intArrayOf(0xFF241C15.toInt(), 0xFF4D3D2F.toInt(), 0xFF140F0B.toInt()) // Nejd Desert
                            15 -> intArrayOf(0xFF011F1D.toInt(), 0xFF044D48.toInt(), 0xFF001413.toInt()) // Mihrab Cyan
                            16 -> intArrayOf(0xFF101C11.toInt(), 0xFF233B26.toInt(), 0xFF0A120A.toInt()) // Sage Green
                            17 -> intArrayOf(0xFF1E140B.toInt(), 0xFF3E2C1B.toInt(), 0xFF130D08.toInt()) // Yemen Agate
                            18 -> intArrayOf(0xFF08080C.toInt(), 0xFF16161A.toInt(), 0xFF020204.toInt()) // Classic Black/Gold
                            19 -> intArrayOf(0xFF020F26.toInt(), 0xFF052B6B.toInt(), 0xFF010A1A.toInt()) // Halo Navy
                            20 -> intArrayOf(0xFF0F1B2E.toInt(), 0xFF203B66.toInt(), 0xFF0A121F.toInt()) // Blue Waves
                            21 -> intArrayOf(0xFF15181F.toInt(), 0xFF2A313E.toInt(), 0xFF0B0D11.toInt()) // Vintage Charcoal
                            22 -> intArrayOf(0xFF0B021F.toInt(), 0xFF1B0745.toInt(), 0xFF050114.toInt()) // Nebula Space
                            23 -> intArrayOf(0xFF012015.toInt(), 0xFF045136.toInt(), 0xFF00140D.toInt()) // Tablet Emerald
                            24 -> intArrayOf(0xFF2E261A.toInt(), 0xFF5E4E3A.toInt(), 0xFF1C1710.toInt()) // Pearl Dawn
                            25 -> intArrayOf(0xFF032224.toInt(), 0xFF0C4D52.toInt(), 0xFF011414.toInt()) // Jewel Teal
                            26 -> intArrayOf(0xFF0D1C1B.toInt(), 0xFF1E3A39.toInt(), 0xFF081211.toInt()) // Calm Mint
                            27 -> intArrayOf(0xFF261D0D.toInt(), 0xFF57411E.toInt(), 0xFF140F06.toInt()) // Kufa Kufa
                            28 -> intArrayOf(0xFF1B222E.toInt(), 0xFF3E4E69.toInt(), 0xFF11161F.toInt()) // Shield Steel
                            29 -> intArrayOf(0xFF021B10.toInt(), 0xFF053E24.toInt(), 0xFF01110A.toInt()) // Paradise Gardens
                            else -> intArrayOf(0xFF0C0202.toInt(), 0xFF240404.toInt(), 0xFF050101.toInt())
                        }
                        
                        val activeGoldColor = when (effectStyleIndex) {
                            1 -> 0xFF8AE09E.toInt() // Emerald Green
                            2 -> 0xFF8ECDFD.toInt() // Sapphire Blue
                            3, 23, 24 -> 0xFFFFE57F.toInt() // Light Gold
                            5 -> 0xFFD28AFD.toInt() // Amethyst Purple
                            6 -> 0xFF82F7FF.toInt() // Turquoise Blue
                            8 -> 0xFFFFB6C1.toInt() // Rose Soft Pink
                            12 -> 0xFFFF4500.toInt() // Shiny Orange-red
                            15, 25 -> 0xFF40E0D0.toInt() // Cyan Accent
                            28 -> 0xFFB0C4DE.toInt() // Light Steel
                            else -> 0xFFE2C391.toInt() // Classic Warm Gold
                        }

                        val activeTextColor = when (effectStyleIndex) {
                            18 -> 0xFFFFD700.toInt() // Radiant Gold Letters
                            4 -> 0xFFEEEEEE.toInt()  // Pure White
                            else -> 0xFFFFFDD0.toInt() // Cream
                        }

                        // --- Draw the magnificent Islamic frame ---
                        // 1. Draw Royal and customized themed Gradient Background
                        canvas.save()
                        if (cinematicCameraZoomEnabled) {
                            val zoomProgress = inputFrameIndex.toFloat() / totalFrames
                            val zoomScale = 1.0f + 0.12f * zoomProgress
                            canvas.scale(zoomScale, zoomScale, width / 2f, height / 2f)
                        }
                        val shader = LinearGradient(
                            0f, 0f, 0f, height.toFloat(),
                            bgColors, null, Shader.TileMode.CLAMP
                        )
                        bgPaint.shader = shader
                        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
                        canvas.restore()

                        // 1B. Beautiful Real-time Sparkling Particle Overlay System
                        if (liveParticlesEnabled) {
                            for (pIdx in 0 until 20) {
                                val px = ((pIdx * 197) % width).toFloat()
                                val verticalSpeed = 1.5f + (pIdx % 3) * 0.8f
                                val py = ((pIdx * 313 - inputFrameIndex * verticalSpeed) % height + height) % height
                                val pRadius = (2.5f + (pIdx % 4) * 1.5f) * scaleFactor
                                
                                val pPaint = Paint().apply {
                                    isAntiAlias = true
                                    color = activeGoldColor
                                    val shimmer = 40 + (pIdx % 4) * 30 + (15 * Math.sin(inputFrameIndex * 0.1 + pIdx)).toInt()
                                    alpha = shimmer.coerceIn(20, 210)
                                    style = Paint.Style.FILL
                                }
                                canvas.drawCircle(px, py, pRadius, pPaint)
                            }
                        }

                        // 2. Animate Slow Spinning Islamic Star / Shapes Ornament in Background
                        val angle = inputFrameIndex * (0.3f + (effectStyleIndex % 5) * 0.15f) * starRotationSpeedMultiplier
                        canvas.save()
                        canvas.translate(width / 2f, height / 2f)
                        if (cinematicCameraZoomEnabled) {
                            val zoomProgress = inputFrameIndex.toFloat() / totalFrames
                            val zoomScale = 1.0f + 0.15f * zoomProgress
                            canvas.scale(zoomScale, zoomScale)
                        }
                        canvas.rotate(angle)
                        
                        // Draw spinning sacred geometry
                        borderPaint.color = activeGoldColor
                        borderPaint.alpha = 30 + (effectStyleIndex % 4) * 10
                        borderPaint.strokeWidth = 3f
                        
                        when (effectStyleIndex % 5) {
                            0 -> { // Spinning Star Lattice
                                for (idx in 0 until 4) {
                                    val rect = RectF(-260f, -260f, 260f, 260f)
                                    canvas.drawRoundRect(rect, 40f, 40f, borderPaint)
                                    canvas.rotate(45f)
                                }
                            }
                            1 -> { // Multiple Concentric Wisdom Rings
                                for (idx in 1..4) {
                                    canvas.drawCircle(0f, 0f, idx * 80f, borderPaint)
                                }
                            }
                            2 -> { // Dual Nested Hexagons
                                for (idx in 1..3) {
                                    canvas.save()
                                    val r = idx * 95f
                                    val rect = RectF(-r, -r, r, r)
                                    canvas.drawRoundRect(rect, 15f, 15f, borderPaint)
                                    canvas.rotate(30f)
                                    canvas.drawRoundRect(rect, 15f, 15f, borderPaint)
                                    canvas.restore()
                                }
                            }
                            3 -> { // Radiating Ray Beams
                                for (idx in 0 until 12) {
                                    canvas.drawLine(0f, -280f, 0f, -220f, borderPaint)
                                    canvas.rotate(30f)
                                }
                            }
                            4 -> { // Shimmering Diamond Shields
                                val pulseScale = 1.0f + 0.08f * Math.sin(inputFrameIndex * 0.08).toFloat()
                                canvas.scale(pulseScale, pulseScale)
                                for (i in 0 until 4) {
                                    val r = 160f + i * 45f
                                    val path = Path().apply {
                                        moveTo(0f, -r)
                                        lineTo(r, 0f)
                                        lineTo(0f, r)
                                        lineTo(-r, 0f)
                                        close()
                                    }
                                    canvas.drawPath(path, borderPaint)
                                }
                            }
                        }
                        canvas.restore()

                        // 3. Draw border frame with dynamic breathing glow intensity
                        val pulse = Math.abs(Math.sin(inputFrameIndex * 0.08)).toFloat()
                        val pulseAlpha = (150 + (pulse * 105)).toInt().coerceIn(0, 255)
                        borderPaint.color = activeGoldColor
                        borderPaint.strokeWidth = 6f
                        borderPaint.alpha = pulseAlpha
                        canvas.drawRect(50f, 50f, width - 50f, height - 50f, borderPaint)
                        
                        borderPaint.strokeWidth = 2f
                        borderPaint.alpha = pulseAlpha / 2
                        canvas.drawRect(65f, 65f, width - 65f, height - 65f, borderPaint)

                        // Corner circles
                        val circlePaint = Paint().apply {
                            isAntiAlias = true
                            color = activeGoldColor
                            style = Paint.Style.FILL
                            alpha = pulseAlpha
                        }
                        canvas.drawCircle(50f * scaleFactor, 50f * scaleFactor, 10f * scaleFactor, circlePaint)
                        canvas.drawCircle(width - 50f * scaleFactor, 50f * scaleFactor, 10f * scaleFactor, circlePaint)
                        canvas.drawCircle(50f * scaleFactor, height - 50f * scaleFactor, 10f * scaleFactor, circlePaint)
                        canvas.drawCircle(width - 50f * scaleFactor, height - 50f * scaleFactor, 10f * scaleFactor, circlePaint)

                        // 4. Draw Header text
                        titlePaint.color = activeGoldColor
                        titlePaint.alpha = 255
                        canvas.drawText(customHeaderTitle, width / 2f, 180f * scaleFactor, titlePaint)
                        
                        // Title divider
                        canvas.drawLine(width / 2f - 180f * scaleFactor, 220f * scaleFactor, width / 2f + 180f * scaleFactor, 220f * scaleFactor, borderPaint)
                        canvas.drawCircle(width / 2f, 220f * scaleFactor, 8f * scaleFactor, circlePaint)

                        // 5. Wrap and draw quote text body
                        val maxTextWidth = (width - 180f * scaleFactor).toInt()
                        
                        val resolvedTextColor = when (cinematicTextColorIndex) {
                            0 -> 0xFFFFFDD0.toInt() // Classic Cream
                            1 -> 0xFFFFFFFF.toInt() // Pure White
                            2 -> 0xFFFFE57F.toInt() // Radiant Gold
                            3 -> 0xFFCAF0D5.toInt() // Islamic Soft Mint Green
                            4 -> 0xFFFFC0CB.toInt() // Rose Soft Pink
                            5 -> 0xFFE0F7FA.toInt() // Sky Cyan Flow
                            else -> activeTextColor
                        }
                        quotePaint.color = resolvedTextColor
                        
                        var resolvedFontSize = dynamicFontSize * scaleFactor
                        val minFontSize = 12f * scaleFactor
                        quotePaint.textSize = resolvedFontSize
                        var listLines = wrapText(formattedQuoteText, quotePaint, maxTextWidth)
                        var spacing = resolvedFontSize * 1.5f
                        val usableHeight = (height - 300f * scaleFactor) - (260f * scaleFactor)
                        
                        val isPoem = isOriginallyPoem || formattedQuoteText.contains("\n") || formattedQuoteText.contains("ء") && formattedQuoteText.split("\n").size > 1
                        val explanation = if (isPoem) "" else getQuoteExplanation(formattedQuoteText)
                        
                        // Shrink to fit!
                        while (resolvedFontSize > minFontSize) {
                            listLines = wrapText(formattedQuoteText, quotePaint, maxTextWidth)
                            spacing = resolvedFontSize * 1.5f
                            var totalHeight = listLines.size * spacing
                            if (explanation.isNotBlank()) {
                                val expPaint = Paint().apply {
                                    isAntiAlias = true
                                    textSize = resolvedFontSize * 0.65f
                                }
                                val expLines = wrapText(explanation, expPaint, (width - 160f * scaleFactor).toInt())
                                totalHeight += 105f * scaleFactor + expLines.size * (resolvedFontSize * 0.65f * 1.5f)
                            }
                            if (totalHeight <= usableHeight) {
                                break
                            }
                            resolvedFontSize *= 0.9f
                            quotePaint.textSize = resolvedFontSize
                        }

                        val totalContentHeight = listLines.size * spacing
                        val usableTop = 260f * scaleFactor
                        val usableBottom = height - 250f * scaleFactor
                        val centerY = usableTop + (usableBottom - usableTop) / 2f
                        var textY = centerY - (totalContentHeight / 2f) + (resolvedFontSize * 0.8f)

                        quotePaint.alpha = 255
                        quotePaint.textAlign = when (cinematicTextLayoutAlignment) {
                            1 -> Paint.Align.RIGHT
                            2 -> Paint.Align.LEFT
                            else -> Paint.Align.CENTER
                        }
                        for (wrappedLine in listLines) {
                            val lineX = when (cinematicTextLayoutAlignment) {
                                1 -> width - 90f * scaleFactor
                                2 -> 90f * scaleFactor
                                else -> width / 2f
                            }
                            canvas.drawText(wrappedLine, lineX, textY, quotePaint)
                            textY += spacing
                        }

                        if (explanation.isNotBlank()) {
                            // Separator line
                            borderPaint.alpha = 60
                            canvas.drawLine(width / 2f - 120f * scaleFactor, textY + 10f * scaleFactor, width / 2f + 120f * scaleFactor, textY + 10f * scaleFactor, borderPaint)
                            
                            // "الشرح والتدبر"
                            val expTitlePaint = Paint().apply {
                                isAntiAlias = true
                                color = 0xFFE2C391.toInt()
                                textSize = resolvedFontSize * 0.75f
                                textAlign = Paint.Align.CENTER
                                typeface = Typeface.create(customTypeface, Typeface.BOLD)
                            }
                            canvas.drawText("الشرح والتدبُّر:", width / 2f, textY + 60f * scaleFactor, expTitlePaint)

                            // Wrap and draw explanation lines
                            val expPaint = Paint().apply {
                                isAntiAlias = true
                                color = 0xFFCCCCCC.toInt()
                                textSize = resolvedFontSize * 0.6f
                                textAlign = Paint.Align.CENTER
                                typeface = Typeface.create(customTypeface, Typeface.NORMAL)
                                alpha = 200
                            }
                            val expLines = wrapText(explanation, expPaint, (width - 160f * scaleFactor).toInt())
                            var expY = textY + 105f * scaleFactor
                            val expSpacing = resolvedFontSize * 0.6f * 1.5f
                            for (lStr in expLines) {
                                if (expY < height - 200f * scaleFactor) {
                                    canvas.drawText(lStr, width / 2f, expY, expPaint)
                                    expY += expSpacing
                                }
                            }
                        }

                        // 6. Draw footer info
                        footerPaint.alpha = 200
                        canvas.drawText("درر وحكم الإمام علي ﴿؏﴾", width / 2f, height - 150f * scaleFactor, footerPaint)
                        footerPaint.textSize = 20f * scaleFactor
                        canvas.drawText(customFooterChannel, width / 2f, height - 100f * scaleFactor, footerPaint)
                        footerPaint.textSize = 24f * scaleFactor

                        // Draw optional dates if enabled
                        if (showExportHijriDate || showExportGregorianDate) {
                            val datePaint = Paint().apply {
                                isAntiAlias = true
                                color = 0xFFE2C391.toInt()
                                textSize = 18f * scaleFactor
                                textAlign = Paint.Align.CENTER
                                typeface = Typeface.create(customTypeface, Typeface.NORMAL)
                                alpha = 160
                            }
                            val dateParts = mutableListOf<String>()
                            if (showExportHijriDate) {
                                val hStr = if (hijriDateStr.isNotEmpty()) hijriDateStr else "١٨ ذو الحجة ١٤٤٧ هـ"
                                dateParts.add(hStr.toArabicNumbers())
                            }
                            if (showExportGregorianDate) {
                                val gStr = if (gregorianDateStr.isNotEmpty()) gregorianDateStr else {
                                    val fStr = java.text.SimpleDateFormat("yyyy / MM / dd", java.util.Locale("en")).format(java.util.Date()) + " م"
                                    fStr
                                }
                                dateParts.add(formatGregorianToYMD(gStr).toArabicNumbers())
                            }
                            val combined = dateParts.joinToString("  •  ")
                            if (combined.isNotEmpty()) {
                                canvas.drawText("﴿ $combined ﴾", width / 2f, height - 60f * scaleFactor, datePaint)
                            }
                        }

                        // Convert bitmap to YUV and put in buffer
                        convertBitmapToYUV420SP(width, height, frameBitmap, yuvData)
                        inputBuffer.put(yuvData)

                        val presentationTimeUs = (inputFrameIndex * 1000000L) / frameRate
                        codec.queueInputBuffer(inputBufferIndex, 0, yuvData.size, presentationTimeUs, 0)
                        inputFrameIndex++

                        // Update export progress
                        onProgress(0.05f + (0.75f * (inputFrameIndex.toFloat() / totalFrames)))
                    }
                } else {
                    // Signal EOF
                    val inputBufferIndex = codec.dequeueInputBuffer(10000)
                    if (inputBufferIndex >= 0) {
                        codec.queueInputBuffer(inputBufferIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                        isEncoderDone = true
                    }
                }

                // Dequeue output buffer
                val outputBufferIndex = codec.dequeueOutputBuffer(bufferInfo, 10000)
                if (outputBufferIndex >= 0) {
                    val encodedData = codec.getOutputBuffer(outputBufferIndex) ?: continue
                    if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                        bufferInfo.size = 0
                    }
                    if (bufferInfo.size != 0) {
                        if (videoTrackIndex == -1) {
                            startMuxingSafely()
                        }
                        encodedData.position(bufferInfo.offset)
                        encodedData.limit(bufferInfo.offset + bufferInfo.size)
                        muxer.writeSampleData(videoTrackIndex, encodedData, bufferInfo)
                    }
                    codec.releaseOutputBuffer(outputBufferIndex, false)
                    if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                        break
                    }
                } else if (outputBufferIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    if (videoTrackIndex == -1) {
                        startMuxingSafely()
                    }
                }
            }

            // Cleanup encoder
            mediaCodec?.stop()
            mediaCodec?.release()
            mediaCodec = null

            // Mux Audio Track if provided and valid
            val currentMuxer = mediaMuxer
            val currentExtractor = audioExtractor
            val currentFormat = audioFormat
            if (currentMuxer != null && currentExtractor != null && audioTrackIndex != -1) {
                onStatus("جاري دمج الخلفية والمناجاة الصوتية...")
                try {
                    var maxBufferSize = if (currentFormat != null && currentFormat.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                        currentFormat.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE)
                    } else {
                        256 * 1024
                    }
                    if (maxBufferSize <= 0) {
                        maxBufferSize = 256 * 1024
                    } else if (maxBufferSize > 1024 * 1024) {
                        maxBufferSize = 1024 * 1024
                    }
                    val buffer = ByteBuffer.allocate(maxBufferSize)
                    val audioBufferInfo = MediaCodec.BufferInfo()
                    var lastSampleTime = -1L

                    while (true) {
                        audioBufferInfo.offset = 0
                        audioBufferInfo.size = currentExtractor.readSampleData(buffer, 0)
                        if (audioBufferInfo.size < 0) {
                            break
                        }
                        var sampleTime = currentExtractor.sampleTime
                        if (sampleTime < 0) {
                            sampleTime = 0L
                        }
                        if (sampleTime <= lastSampleTime) {
                            sampleTime = lastSampleTime + 1000L // Ensure strictly monotonic increasing
                        }
                        lastSampleTime = sampleTime
                        audioBufferInfo.presentationTimeUs = sampleTime
                        audioBufferInfo.flags = MediaCodec.BUFFER_FLAG_KEY_FRAME // Simple default
                        
                        currentMuxer.writeSampleData(audioTrackIndex, buffer, audioBufferInfo)
                        currentExtractor.advance()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    try {
                        currentExtractor.release()
                    } catch (e: Exception) {}
                }
            } else {
                onStatus("تم التصدير بدون مسار تفاعلي للصوت.")
            }

            try {
                if (isMuxerStarted) {
                    mediaMuxer.stop()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            try {
                mediaMuxer.release()
            } catch (e: Exception) {}
            mediaMuxer = null

            frameBitmap.recycle()
            
            onStatus("جاري حفظ الفيديو إلى الاستوديو...")
            onProgress(0.95f)

            // Save the encoded video directly to MediaStore
            val sharedUri = saveVideoToGallery(context, tempVideoFile)
            onProgress(1.0f)
            return@withContext sharedUri

        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext null
        } finally {
            try {
                mediaCodec?.release()
            } catch (e: Exception) {}
            try {
                mediaMuxer?.release()
            } catch (e: Exception) {}
        }
    }

    /**
     * Extracts and muxes the audio track from the OGG (or MP3/AAC) audio file into the existing MediaMuxer.
     */
    private fun muxAudioTrack(audioFile: File, muxer: MediaMuxer) {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(audioFile.absolutePath)
            var audioTrackIndex = -1
            var format: MediaFormat? = null

            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    extractor.selectTrack(i)
                    format = f
                    break
                }
            }

            if (format != null) {
                audioTrackIndex = muxer.addTrack(format)
                // Note: The muxer must already be started by the video track or started here.
                // In our layout, video track usually starts first. If it didn't start, start it.
                
                var maxBufferSize = if (format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                    format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE)
                } else {
                    64 * 1024
                }
                if (maxBufferSize <= 0) {
                    maxBufferSize = 64 * 1024
                } else if (maxBufferSize > 1024 * 1024) {
                    maxBufferSize = 1024 * 1024
                }
                val buffer = ByteBuffer.allocate(maxBufferSize)
                val bufferInfo = MediaCodec.BufferInfo()
                var lastSampleTime = -1L

                while (true) {
                    bufferInfo.offset = 0
                    bufferInfo.size = extractor.readSampleData(buffer, 0)
                    if (bufferInfo.size < 0) {
                        break
                    }
                    var sampleTime = extractor.sampleTime
                    if (sampleTime < 0) {
                        sampleTime = 0L
                    }
                    if (sampleTime <= lastSampleTime) {
                        sampleTime = lastSampleTime + 1000L // Ensure strictly monotonic increasing
                    }
                    lastSampleTime = sampleTime
                    bufferInfo.presentationTimeUs = sampleTime
                    bufferInfo.flags = MediaCodec.BUFFER_FLAG_KEY_FRAME // Simple default
                    
                    muxer.writeSampleData(audioTrackIndex, buffer, bufferInfo)
                    extractor.advance()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            extractor.release()
        }
    }

    /**
     * Saves a temporary video file to the user's Downloads/Gallery folder.
     */
    private fun saveVideoToGallery(context: Context, videoFile: File): Uri? {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, "imam_ali_darajah_${System.currentTimeMillis()}.mp4")
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/ImamAli")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
        }

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }

        val videoUri = resolver.insert(collection, contentValues)
        if (videoUri != null) {
            try {
                resolver.openOutputStream(videoUri).use { outputStream ->
                    FileInputStream(videoFile).use { inputStream ->
                        inputStream.copyTo(outputStream!!)
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    contentValues.clear()
                    contentValues.put(MediaStore.Video.Media.IS_PENDING, 0)
                    resolver.update(videoUri, contentValues, null, null)
                }
                return videoUri
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return null
    }

    /**
     * Set of 50 spiritual/aesthetic image filters using Android ColorMatrix
     */
    fun getAndroidFilter(filterIndex: Int): android.graphics.ColorFilter? {
        if (filterIndex <= 0) return null
        val matrix = android.graphics.ColorMatrix()
        when (filterIndex) {
            1 -> matrix.setSaturation(0f) // Monochrome
            2 -> { // Sepia Vintage
                val arr = floatArrayOf(
                    0.393f, 0.769f, 0.189f, 0f, 0f,
                    0.349f, 0.686f, 0.168f, 0f, 0f,
                    0.272f, 0.534f, 0.131f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
                matrix.set(arr)
            }
            3 -> { // Warm Amber
                val arr = floatArrayOf(
                    1.2f, 0f, 0f, 0f, 15f,
                    0f, 1.0f, 0f, 0f, 0f,
                    0f, 0f, 0.8f, 0f, -10f,
                    0f, 0f, 0f, 1f, 0f
                )
                matrix.set(arr)
            }
            4 -> { // Cool Cobalt
                val arr = floatArrayOf(
                    0.8f, 0f, 0f, 0f, -10f,
                    0f, 1.0f, 0f, 0f, 0f,
                    0f, 0f, 1.3f, 0f, 20f,
                    0f, 0f, 0f, 1f, 0f
                )
                matrix.set(arr)
            }
            5 -> { // Rose Petal
                val arr = floatArrayOf(
                    1.2f, 0f, 0f, 0f, 20f,
                    0f, 0.9f, 0f, 0f, 0f,
                    0f, 0f, 1.0f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f
                )
                matrix.set(arr)
            }
            6 -> { // Cinematic Orange/Teal
                val arr = floatArrayOf(
                    1.1f, 0f, 0f, 0f, 10f,
                    0f, 1.0f, 0f, 0f, 0f,
                    0f, 0f, 1.2f, 0f, 15f,
                    0f, 0f, 0f, 1f, 0f
                )
                matrix.set(arr)
            }
            7 -> { // Forest Green
                val arr = floatArrayOf(
                    0.9f, 0f, 0f, 0f, 0f,
                    0f, 1.2f, 0f, 0f, 15f,
                    0f, 0f, 0.9f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
                matrix.set(arr)
            }
            8 -> { // High Contrast Glow
                val arr = floatArrayOf(
                    1.4f, 0f, 0f, 0f, -20f,
                    0f, 1.4f, 0f, 0f, -20f,
                    0f, 0f, 1.4f, 0f, -20f,
                    0f, 0f, 0f, 1f, 0f
                )
                matrix.set(arr)
            }
            9 -> { // Neon Purple
                val arr = floatArrayOf(
                    1.2f, 0f, 0f, 0f, 30f,
                    0f, 0.7f, 0f, 0f, -10f,
                    0f, 0f, 1.4f, 0f, 40f,
                    0f, 0f, 0f, 1f, 0f
                )
                matrix.set(arr)
            }
            10 -> { // Spiritual Glow
                val arr = floatArrayOf(
                    1.15f, 0f, 0f, 0f, 10f,
                    0f, 1.05f, 0f, 0f, 10f,
                    0f, 0f, 0.9f, 0f, -10f,
                    0f, 0f, 0f, 1f, 0f
                )
                matrix.set(arr)
            }
            else -> {
                // Synthesize unique visual configuration for rest of 50 presets (indexes 11 to 49)
                val ratioRed = 1.0f + ((filterIndex % 5) * 0.05f) - 0.1f
                val ratioGreen = 1.0f + (((filterIndex + 2) % 5) * 0.05f) - 0.1f
                val ratioBlue = 1.0f + (((filterIndex + 4) % 5) * 0.05f) - 0.1f
                val offsetRed = ((filterIndex % 7) * 8f) - 20f
                val offsetGreen = (((filterIndex + 3) % 7) * 8f) - 20f
                val offsetBlue = (((filterIndex + 5) % 7) * 8f) - 20f
                
                val arr = floatArrayOf(
                    ratioRed, 0f, 0f, 0f, offsetRed,
                    0f, ratioGreen, 0f, 0f, offsetGreen,
                    0f, 0f, ratioBlue, 0f, offsetBlue,
                    0f, 0f, 0f, 1f, 0f
                )
                matrix.set(arr)
            }
        }
        return android.graphics.ColorMatrixColorFilter(matrix)
    }
}
