package com.example

import org.junit.Assert.*
import org.junit.Test
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testTtsApi() {
    val tempDir = java.nio.file.Files.createTempDirectory("tts_test_").toFile()
    
    kotlinx.coroutines.runBlocking {
        val client = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()

        val connectionId = java.util.UUID.randomUUID().toString().replace("-", "")
        
        val combinations = listOf(
            "1. Original format (uppercase ConnectionId)" to Pair(
                "wss://speech.platform.bing.com/consumer/speech/synthesize/readaloud/cognitive/v1?TrustedClientToken=6A5AA1D4EAFF4E9FB37E23D68491D6F4&ConnectionId=$connectionId",
                listOf(
                    "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 Edg/120.0.0.0",
                    "Origin" to "chrome-extension://jdiccldimpdaamgdkbcolocofhnkihpe"
                )
            ),
            "2. No ConnectionId param" to Pair(
                "wss://speech.platform.bing.com/consumer/speech/synthesize/readaloud/cognitive/v1?TrustedClientToken=6A5AA1D4EAFF4E9FB37E23D68491D6F4",
                listOf(
                    "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 Edg/120.0.0.0",
                    "Origin" to "chrome-extension://jdiccldimpdaamgdkbcolocofhnkihpe"
                )
            ),
            "3. Lowercase connectionId param" to Pair(
                "wss://speech.platform.bing.com/consumer/speech/synthesize/readaloud/cognitive/v1?TrustedClientToken=6A5AA1D4EAFF4E9FB37E23D68491D6F4&connectionId=$connectionId",
                listOf(
                    "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 Edg/120.0.0.0",
                    "Origin" to "chrome-extension://jdiccldimpdaamgdkbcolocofhnkihpe"
                )
            ),
            "4. No Origin header" to Pair(
                "wss://speech.platform.bing.com/consumer/speech/synthesize/readaloud/cognitive/v1?TrustedClientToken=6A5AA1D4EAFF4E9FB37E23D68491D6F4&ConnectionId=$connectionId",
                listOf(
                    "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 Edg/120.0.0.0"
                )
            ),
            "5. Chromium 130 User Agent" to Pair(
                "wss://speech.platform.bing.com/consumer/speech/synthesize/readaloud/cognitive/v1?TrustedClientToken=6A5AA1D4EAFF4E9FB37E23D68491D6F4&ConnectionId=$connectionId",
                listOf(
                    "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36 Edg/130.0.0.0",
                    "Origin" to "chrome-extension://jdiccldimpdaamgdkbcolocofhnkihpe",
                    "Pragma" to "no-cache",
                    "Cache-Control" to "no-cache"
                )
            )
        )

        for ((name, setup) in combinations) {
            val (url, headers) = setup
            println("\n--- Testing Setup: $name ---")
            println("URL: $url")
            val reqBuilder = Request.Builder().url(url)
            for ((k, v) in headers) {
                reqBuilder.header(k, v)
            }
            val request = reqBuilder.build()
            
            val deferred = kotlinx.coroutines.CompletableDeferred<Boolean>()
            
            val ws = client.newWebSocket(request, object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    println("  SUCCESS: Connected successfully!")
                    webSocket.close(1000, "test done")
                    deferred.complete(true)
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    println("  FAILED: Response code: ${response?.code}, Message: ${response?.message}, Error: ${t.message}")
                    deferred.complete(false)
                }
            })
            
            kotlinx.coroutines.withTimeoutOrNull(4000) {
                deferred.await()
            }
        }
        
        // Fail so we can see output
        fail("Exploratory test complete. See standard output for results.")
    }
  }
}

