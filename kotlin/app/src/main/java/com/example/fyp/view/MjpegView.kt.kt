package com.example.fyp.view

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.util.AttributeSet
import android.util.Log
import androidx.appcompat.widget.AppCompatImageView
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

class MjpegView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var isRunning = false

    private var call: Call? = null
    private var currentUrl: String? = null

    init {
        scaleType = ScaleType.CENTER_CROP
        setBackgroundColor(Color.rgb(158, 158, 158))
    }

    fun startStream(url: String) {
        if (url.isBlank()) return

        if (isRunning && currentUrl == url) {
            return
        }

        stopStream()

        currentUrl = url
        isRunning = true

        thread(start = true) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("Cache-Control", "no-cache")
                    .build()

                val localCall = client.newCall(request)
                call = localCall

                val response = localCall.execute()

                if (!response.isSuccessful) {
                    Log.e("MjpegView", "Stream failed: ${response.code}")
                    response.close()
                    isRunning = false
                    return@thread
                }

                val body = response.body
                if (body == null) {
                    Log.e("MjpegView", "Stream body is null")
                    response.close()
                    isRunning = false
                    return@thread
                }

                val inputStream = BufferedInputStream(body.byteStream(), 8192)

                while (isRunning) {
                    val jpegBytes = readJpegFrame(inputStream) ?: break

                    val bitmap = BitmapFactory.decodeByteArray(
                        jpegBytes,
                        0,
                        jpegBytes.size
                    )

                    if (bitmap != null) {
                        post {
                            if (isRunning) {
                                setImageBitmap(bitmap)
                            }
                        }
                    }
                }

                response.close()

            } catch (e: Exception) {
                if (isRunning) {
                    Log.e("MjpegView", "Stream error: ${e.message}", e)
                }
            } finally {
                isRunning = false
            }
        }
    }

    fun stopStream() {
        isRunning = false

        try {
            call?.cancel()
        } catch (_: Exception) {
        }

        call = null
    }

    private fun readJpegFrame(inputStream: BufferedInputStream): ByteArray? {
        val output = ByteArrayOutputStream()

        var previous = -1
        var current: Int

        // Find JPEG start: FF D8
        while (isRunning) {
            current = inputStream.read()
            if (current == -1) return null

            if (previous == 0xFF && current == 0xD8) {
                output.write(0xFF)
                output.write(0xD8)
                break
            }

            previous = current
        }

        previous = -1

        // Read until JPEG end: FF D9
        while (isRunning) {
            current = inputStream.read()
            if (current == -1) return null

            output.write(current)

            if (previous == 0xFF && current == 0xD9) {
                return output.toByteArray()
            }

            previous = current
        }

        return null
    }

    override fun onDetachedFromWindow() {
        stopStream()
        super.onDetachedFromWindow()
    }
}