package com.example.instagramdemo

import android.app.Activity
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent

object InstagramAuthManager {
    private const val CLIENT_ID = "919688114490674"
    private const val REDIRECT_URI = "https://clavicular-nonphenomenal-markus.ngrok-free.dev/auth/instagram/callback"
    private const val AUTH_URL = "https://api.instagram.com/oauth/authorize"

    fun startLogin(activity: Activity) {
        val url = "$AUTH_URL" +
                "?client_id=$CLIENT_ID" +
                "&redirect_uri=$REDIRECT_URI" +
                "&scope=user_profile,user_media" +
                "&response_type=code"

        val intent = CustomTabsIntent.Builder().build()
        intent.launchUrl(activity, Uri.parse(url))
    }

    fun extractCode(uri: Uri?): String? {
        return uri?.getQueryParameter("code")
    }
}