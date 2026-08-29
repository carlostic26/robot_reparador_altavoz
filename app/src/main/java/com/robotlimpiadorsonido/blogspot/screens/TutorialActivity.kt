package com.robotlimpiadorsonido.blogspot.screens

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import androidx.appcompat.widget.Toolbar
import com.bumptech.glide.Glide
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.robotlimpiadorsonido.blogspot.ads.Ads
import com.robotlimpiadorsonido.blogspot.R

class TutorialActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var continueButton: ImageButton
    private lateinit var bannerAd: AdView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tutorial)

        initToolbar()
        initView()
        initImgGif()
        loadBanner()
    }

    private fun initToolbar() {
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun initView() {
        continueButton = findViewById(R.id.btnContinuarTutorial)
        continueButton.setOnClickListener {
            continueToNextActivity()
        }
    }

    private fun initImgGif() {
        val gifImageView: ImageView = findViewById(R.id.gifImageView)
        val gifUrl = "https://blogger.googleusercontent.com/img/a/AVvXsEiCS8i3p-1NBuRSNUzpR29AyflACGWaHZA8GP92ERyOjTa3az7u9dH3tP5jgjyAL9BJSeeF1rH6XR2jGSNS697COHIkCPlEqQ077W1EKbjfOPsKNxIJocH9H5DGux3-FX3EGb7JesqkMbS0yMeox2PnUpdRD4WY1Ogx96OpHE5ijvHTcFmLjp1YtQdDFQ"

        Glide.with(this)
            .load(gifUrl)
            .placeholder(R.drawable.loading_placeholder)
            .error(R.drawable.loading_placeholder)
            .into(gifImageView)
    }

    private fun loadBanner() {
        bannerAd = findViewById(R.id.bannerAdViewTutorial)
        val bannerAdRequest = BannerAdRequest.Builder(Ads.instance.banner, AdSize.BANNER).build()
        bannerAd.loadAd(bannerAdRequest, object : AdLoadCallback<BannerAd> {
            override fun onAdLoaded(ad: BannerAd) {}
            override fun onAdFailedToLoad(adError: LoadAdError) {}
        })
    }

    private fun continueToNextActivity() {
        val intent = Intent(this@TutorialActivity, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::bannerAd.isInitialized) {
            bannerAd.destroy()
        }
    }
}
