package com.example.noteapp.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.noteapp.R

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val tvLogo = findViewById<TextView>(R.id.tvLogo)
        val tvAppName = findViewById<TextView>(R.id.tvAppName)

        // Load animations
        val bounceAnim = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        val slideUpAnim = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)

        tvLogo.startAnimation(bounceAnim)
        tvAppName.startAnimation(slideUpAnim)

        // Delay of 2 seconds then move to MainActivity
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 2000)
    }
}