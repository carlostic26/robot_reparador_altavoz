package com.robotlimpiadorsonido.blogspot

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.robotlimpiadorsonido.blogspot.ads.Ads
import com.robotlimpiadorsonido.blogspot.screens.CleanerFragment
import com.robotlimpiadorsonido.blogspot.screens.LoadingFragment
import com.robotlimpiadorsonido.blogspot.screens.TutorialFragment
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var bannerAd: AdView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val viewPager = findViewById<ViewPager2>(R.id.viewPager)
        viewPager.isUserInputEnabled = false
        viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = 3
            override fun createFragment(position: Int): Fragment = when (position) {
                0 -> LoadingFragment()
                1 -> TutorialFragment()
                else -> CleanerFragment()
            }
        }

        bannerAd = AdView(this)
        val container = findViewById<android.widget.FrameLayout>(R.id.bannerContainer)
        container.addView(bannerAd)

        thread {
            MobileAds.initialize(this@MainActivity, InitializationConfig.Builder(Ads.instance.appId).build()) {
                runOnUiThread {
                    if (!isFinishing && !isDestroyed) {
                        val bannerAdRequest = BannerAdRequest.Builder(Ads.instance.banner, AdSize.BANNER).build()
                        bannerAd.loadAd(bannerAdRequest, object : AdLoadCallback<BannerAd> {
                            override fun onAdLoaded(ad: BannerAd) {}
                            override fun onAdFailedToLoad(adError: LoadAdError) {}
                        })
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::bannerAd.isInitialized) bannerAd.destroy()
    }
}
