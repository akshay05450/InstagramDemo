package com.example.instagramdemo

import okhttp3.Call
import okhttp3.Callback
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

object NetworkClient {

    private val client = OkHttpClient()

    fun exchangeCode(
        code: String,
        onResult: (String?) -> Unit
    ) {
        val requestBody = FormBody.Builder()
            .add("client_id", "919688114490674")
            .add("client_secret", "7828ead0be01e2082e884a3df650314c")
            .add("grant_type", "authorization_code")
            .add("redirect_uri", "https://clavicular-nonphenomenal-markus.ngrok-free.dev/auth/instagram/callback")
            .add("code", code)
            .build()

        val request = Request.Builder()
            .url("https://api.instagram.com/oauth/access_token")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                onResult(null)
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                val token = JSONObject(body ?: "").optString("access_token")
                onResult(token)
            }
        })
    }

    fun getUser(token: String, onResult: (String?) -> Unit) {
        val url = "https://graph.instagram.com/me" +
                "?fields=id,username,account_type" +
                "&access_token=$token"

        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                onResult(null)
            }

            override fun onResponse(call: Call, response: Response) {
                onResult(response.body?.string())
            }
        })
    }
}