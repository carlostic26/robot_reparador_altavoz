package com.robotlimpiadorsonido.blogspot.screens

import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback // <--- Importar
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.robotlimpiadorsonido.blogspot.ads.Ads
import com.robotlimpiadorsonido.blogspot.R
import com.robotlimpiadorsonido.blogspot.databinding.ActivityHomeBinding
import com.robotlimpiadorsonido.blogspot.screens.adapter.CleaningOptionsAdapter
import kotlin.concurrent.thread

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val mediaPlayers = ArrayList<MediaPlayer>()
    private lateinit var bannerAd : AdView
    private val cleaningOptionsData = mutableListOf<CleaningOption>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.app_name)
        supportActionBar?.setDisplayHomeAsUpEnabled(false)

        binding.toolbar.setNavigationOnClickListener {
            Toast.makeText(this, "Menú de opciones", Toast.LENGTH_SHORT).show()
        }

        // --- INICIO DE LA SOLUCIÓN RECOMENDADA PARA onBackPressed ---
        val callback = object : OnBackPressedCallback(true /* enabled by default */) {
            override fun handleOnBackPressed() {
                // Tu lógica custom para el botón de retroceso
                val intent = Intent(this@HomeActivity, TutorialActivity::class.java)
                startActivity(intent)
                finish()
                // No llames a super.handleOnBackPressed() si quieres reemplazar completamente
                // el comportamiento. Si lo llamas, se ejecutará el comportamiento predeterminado
                // después de tu lógica, o antes si lo pones al principio.
            }
        }
        onBackPressedDispatcher.addCallback(this, callback)
        // --- FIN DE LA SOLUCIÓN RECOMENDADA PARA onBackPressed ---

        initMediaPlayers()

        val adapter = CleaningOptionsAdapter(cleaningOptionsData) { clickedOption ->
            stopAllMediaPlayers()
            clickedOption.mediaPlayer.start()
            Toast.makeText(this, "Sube el volumen y agita el teléfono", Toast.LENGTH_LONG).show()
        }

        binding.optionsRecyclerView.layoutManager = GridLayoutManager(this, 3)
        binding.optionsRecyclerView.adapter = adapter

        loadBanner()
    }

    private fun initMediaPlayers() {
        val rawResources = listOf(
            R.raw.diez_s to "10 seg",
            R.raw.veinticinco_s to "25 seg",
            R.raw.cincuenta_s to "50 seg",
            R.raw.uno_m to "1 min",
            R.raw.tres_m to "3 min",
            R.raw.cinco_m to "5 min"
        )

        rawResources.forEach { (rawResId, durationText) ->
            val player = MediaPlayer.create(this, rawResId)
            mediaPlayers.add(player)
            cleaningOptionsData.add(CleaningOption(durationText, player))
        }
    }

    // ELIMINA LA FUNCIÓN onBackPressed() DE AQUÍ
    /*
    override fun onBackPressed() {
        val intent = Intent(this@HomeActivity, TutorialActivity::class.java)
        startActivity(intent)
        finish()
    }
    */

    private fun loadBanner() {
        bannerAd = binding.bannerAdViewTutorial
        thread {
            MobileAds.initialize(this@HomeActivity, InitializationConfig.Builder(Ads.instance.appId).build()) {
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

    private fun stopAllMediaPlayers() {
        mediaPlayers.forEach { mediaPlayer ->
            if (mediaPlayer.isPlaying) {
                mediaPlayer.pause()
                mediaPlayer.seekTo(0)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayers.forEach { it.release() }
        if (::bannerAd.isInitialized) {
            bannerAd.destroy()
        }
    }
}