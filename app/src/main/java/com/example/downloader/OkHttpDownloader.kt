package com.example.downloader

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request as NpRequest
import org.schabi.newpipe.extractor.downloader.Response
import java.util.concurrent.TimeUnit

class OkHttpDownloader : Downloader() {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    override fun execute(request: NpRequest): Response {
        val builder = Request.Builder().url(request.url())
        request.headers().forEach { (k, vals) ->
            vals.forEach { v -> builder.addHeader(k, v) }
        }
        val body = request.dataToSend()?.toRequestBody()
        builder.method(request.httpMethod(), body)
        val res = client.newCall(builder.build()).execute()
        val resBody = res.body?.string().orEmpty()
        return Response(res.code, res.message, res.headers.toMultimap(), resBody, res.request.url.toString())
    }
}
