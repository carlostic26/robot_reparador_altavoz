package com.robotlimpiadorsonido.blogspot.screens

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.media.MediaPlayer
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.robotlimpiadorsonido.blogspot.R

class LoadingScreenActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var loadingText: TextView
    private lateinit var continueButton: Button
    private lateinit var appNameTextView: TextView
    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var bannerAd: AdView

    private var isMinimumTimePassed = false
    private var isFullDurationPassed = false

    private var countDownTimer: CountDownTimer? = null

    private val totalDuration = 2000L
    private val enableButtonDelay = 2000L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_loading_screen)

        initViews()
        setupButtonListener()
        loadBanner()
        startLoadingTimer()
    }

    private fun initViews() {
        progressBar = findViewById(R.id.progressBar)
        loadingText = findViewById(R.id.loadingTextView)
        continueButton = findViewById(R.id.continueButton)
        appNameTextView = findViewById(R.id.appNameTextView)
        mediaPlayer = MediaPlayer.create(this, R.raw.splash)

        continueButton.isEnabled = false
        continueButton.backgroundTintList = ContextCompat.getColorStateList(this, R.color.disabledButtonTint)
        appNameTextView.visibility = TextView.VISIBLE

        progressBar.max = (totalDuration / 100L).toInt()
        progressBar.progress = 0
    }

    private fun loadBanner() {
        MobileAds.initialize(this) {}
        bannerAd = findViewById(R.id.bannerAdView)
        bannerAd.loadAd(AdRequest.Builder().build())
    }

    private fun setupButtonListener() {
        continueButton.setOnClickListener {
            // SIMPLEMENTE navegar al tutorial cuando el usuario presione el botón
            navigateToTutorial()
        }
    }

    private fun startLoadingTimer() {
        countDownTimer = object : CountDownTimer(totalDuration, 100L) {
            override fun onTick(millisUntilFinished: Long) {
                val progress = ((totalDuration - millisUntilFinished) / 100L).toInt()
                progressBar.progress = progress

                if (!isMinimumTimePassed && millisUntilFinished <= (totalDuration - enableButtonDelay)) {
                    isMinimumTimePassed = true
                    continueButton.isEnabled = true
                    continueButton.backgroundTintList = ContextCompat.getColorStateList(
                        this@LoadingScreenActivity,
                        android.R.color.white
                    )
                }
            }

            override fun onFinish() {
                isFullDurationPassed = true
                mediaPlayer.start()
                loadingText.text = "Completado"
                continueButton.isEnabled = true
                continueButton.backgroundTintList = ContextCompat.getColorStateList(
                    this@LoadingScreenActivity,
                    android.R.color.white
                )
            }
        }.start()
    }

    private fun navigateToTutorial() {
        if (isFinishing || isDestroyed) return

        countDownTimer?.cancel()

        try {
            if (mediaPlayer.isPlaying) {
                mediaPlayer.stop()
            }
            mediaPlayer.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val intent = Intent(this@LoadingScreenActivity, TutorialActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
        if (::bannerAd.isInitialized) bannerAd.destroy()
        try {
            if (::mediaPlayer.isInitialized) {
                if (mediaPlayer.isPlaying) {
                    mediaPlayer.stop()
                }
                mediaPlayer.release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}