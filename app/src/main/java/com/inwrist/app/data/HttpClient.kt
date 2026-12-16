package com.inwrist.app.data

import java.io.InputStream
import java.net.HttpURLConnection

class HttpClient(
    private val defaultHeaders: Map<String, String> = emptyMap(),
    private val connectTimeoutMs: Int = 15000,
    private val readTimeoutMs: Int = 20000
) {

    class Response(val code: Int, val body: String)

    fun get(url: UrlQuery, headers: Map<String, String> = emptyMap()): Response =
        execute("GET", url, headers, null, null)

    fun postForm(url: UrlQuery, form: QueryStringBuilder, headers: Map<String, String> = emptyMap()): Response =
        execute("POST", url, headers, FORM_CONTENT_TYPE, form.build())

    private fun execute(
        method: String,
        url: UrlQuery,
        headers: Map<String, String>,
        contentType: String?,
        body: String?
    ): Response {
        val connection = url.toURL().openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = connectTimeoutMs
            connection.readTimeout = readTimeoutMs
            (defaultHeaders + headers).forEach { (name, value) -> connection.setRequestProperty(name, value) }
            if (body != null) {
                connection.doOutput = true
                if (contentType != null) connection.setRequestProperty("Content-Type", contentType)
                connection.outputStream.use { it.write(body.toByteArray()) }
            }
            val code = connection.responseCode
            val stream = if (code >= 400) connection.errorStream else connection.inputStream
            return Response(code, readAll(stream))
        } finally {
            connection.disconnect()
        }
    }

    private fun readAll(stream: InputStream?): String =
        stream?.use { it.readBytes().toString(Charsets.UTF_8) } ?: ""

    private companion object {
        const val FORM_CONTENT_TYPE = "application/x-www-form-urlencoded"
    }
}
