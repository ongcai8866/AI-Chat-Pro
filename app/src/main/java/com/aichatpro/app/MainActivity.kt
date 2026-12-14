package com.aichatpro.app

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.Charset
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private val executor = Executors.newSingleThreadExecutor()

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.allowFileAccess = true
        webView.settings.allowContentAccess = false
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()
        webView.addJavascriptInterface(AppBridge(), "AndroidBridge")
        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")
    }

    inner class AppBridge {
        @JavascriptInterface
        fun completeChat(requestJson: String, callbackId: String) {
            executor.execute {
                val result = try {
                    val request = JSONObject(requestJson)
                    val baseUrl = request.optString("baseUrl").trim().trimEnd('/')
                    val apiKey = request.optString("apiKey").trim()
                    val model = request.optString("model").trim()
                    val messages = request.optJSONArray("messages") ?: JSONArray()

                    if (baseUrl.isBlank() || apiKey.isBlank() || model.isBlank()) {
                        throw IllegalArgumentException("请先在设置中填写 API 地址、API Key 和模型名称。")
                    }
                    if (!baseUrl.startsWith("https://")) {
                        throw IllegalArgumentException("出于安全考虑，API 地址必须使用 HTTPS。")
                    }

                    val endpoint = if (baseUrl.endsWith("/chat/completions")) {
                        baseUrl
                    } else {
                        "$baseUrl/chat/completions"
                    }

                    val payload = JSONObject()
                        .put("model", model)
                        .put("messages", messages)
                        .put("stream", false)

                    val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        connectTimeout = 20000
                        readTimeout = 60000
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json")
                        setRequestProperty("Authorization", "Bearer $apiKey")
                    }

                    conn.outputStream.use { it.write(payload.toString().toByteArray(Charset.forName("UTF-8"))) }
                    val code = conn.responseCode
                    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                    val body = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    conn.disconnect()

                    if (code !in 200..299) {
                        val detail = try { JSONObject(body).optJSONObject("error")?.optString("message") ?: body } catch (_: Exception) { body }
                        throw RuntimeException("API 请求失败（HTTP $code）：$detail")
                    }
                    val content = JSONObject(body)
                        .getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .optString("content")
                    JSONObject().put("ok", true).put("content", content).toString()
                } catch (e: Exception) {
                    JSONObject().put("ok", false)
                        .put("error", e.message ?: "未知错误").toString()
                }

                runOnUiThread {
                    val safe = JSONObject.quote(result)
                    webView.evaluateJavascript("window.onNativeReply('$callbackId', $safe)", null)
                }
            }
        }
    }

    override fun onDestroy() {
        executor.shutdown()
        webView.removeJavascriptInterface("AndroidBridge")
        webView.destroy()
        super.onDestroy()
    }
}
