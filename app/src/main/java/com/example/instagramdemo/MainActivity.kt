package com.example.instagramdemo

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.Button
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import java.security.MessageDigest

class MainActivity : ComponentActivity() {
    lateinit var  btnInstagram: Button
    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        enableEdgeToEdge()


        btnInstagram = findViewById<Button>(R.id.btn_instagram)

        btnInstagram.setOnClickListener {
            InstagramAuthManager.startLogin(this)
        }

        handleIntent(intent)

        printKeyHash(this)
    }

    @RequiresApi(Build.VERSION_CODES.P)
    fun printKeyHash(context: Context) {
        try {
            val info = context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNING_CERTIFICATES
            )

            info.signingInfo?.let {
                for (signature in it.apkContentsSigners) {
                    val md = MessageDigest.getInstance("SHA")
                    md.update(signature.toByteArray())
                    val keyHash = Base64.encodeToString(md.digest(), Base64.DEFAULT)
                    Log.d("KeyHash", keyHash)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleIntent(intent: Intent?) {
        val uri: Uri? = intent?.data

        if (uri != null && uri.toString().startsWith("https://clavicular-nonphenomenal-markus.ngrok-free.dev/auth/instagram/callback")) {
            val code = InstagramAuthManager.extractCode(uri)

            code?.let {
                NetworkClient.exchangeCode(it) { token ->
                    runOnUiThread {
                        btnInstagram.text = "Token: $token"
                    }

                    token?.let { t ->
                        NetworkClient.getUser(t) { user ->
                            runOnUiThread {
                                btnInstagram.append("\nUser: $user")
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }
}