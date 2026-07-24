package com.pratyush.infoapp.utils

import android.os.Build
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

object ReviewSender {

    private const val SCRIPT_URL =
        "https://script.google.com/macros/s/AKfycbzM-p3z6TmEWREM71zKVQQrQtoY6oONOlcxyd9wM3WjDmVGCi3SIS8tSycCXrQxyfei/exec"

    private val client = OkHttpClient()

    fun sendReview(
        rating: Int,
        feedback: String,
        appVersion: String = "1.0",
        onResult: (Boolean) -> Unit
    ) {

        Thread {

            try {

                val json = JSONObject().apply {

                    put("rating", rating)
                    put("feedback", feedback)
                    put("appVersion", appVersion)
                    put("androidVersion", Build.VERSION.RELEASE)
                    put(
                        "device",
                        "${Build.MANUFACTURER} ${Build.MODEL}"
                    )
                }

                val body = json.toString()
                    .toRequestBody(
                        "application/json".toMediaType()
                    )

                val request = Request.Builder()
                    .url(SCRIPT_URL)
                    .post(body)
                    .build()

                client.newCall(request)
                    .execute()
                    .use { response ->

                        onResult(response.isSuccessful)
                    }

            } catch (e: Exception) {

                e.printStackTrace()
                onResult(false)
            }

        }.start()
    }
}