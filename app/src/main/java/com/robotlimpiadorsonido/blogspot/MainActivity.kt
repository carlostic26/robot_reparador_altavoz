package com.robotlimpiadorsonido.blogspot

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.robotlimpiadorsonido.blogspot.ads.Ads
import com.robotlimpiadorsonido.blogspot.screens.CleanerFragment
import com.robotlimpiadorsonido.blogspot.screens.LoadingFragment
import com.robotlimpiadorsonido.blogspot.screens.TutorialFragment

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

        MobileAds.initialize(this) {}
        bannerAd = AdView(this)
        bannerAd.setAdSize(AdSize.BANNER)
        bannerAd.adUnitId = Ads.instance.banner
        val container = findViewById<android.widget.FrameLayout>(R.id.bannerContainer)
        container.addView(bannerAd)
        bannerAd.loadAd(AdRequest.Builder().build())
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::bannerAd.isInitialized) bannerAd.destroy()
    }
}
