package com.robotlimpiadorsonido.blogspot.screens

import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAd
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback
import com.robotlimpiadorsonido.blogspot.R
import com.robotlimpiadorsonido.blogspot.ads.Ads
import com.robotlimpiadorsonido.blogspot.screens.adapter.CleaningOptionsAdapter
import com.robotlimpiadorsonido.blogspot.utils.ToneGenerator

class CleanerFragment : Fragment() {

    private val mediaPlayers = ArrayList<MediaPlayer>()
    private val cleaningOptionsData = mutableListOf<CleaningOption>()
    private var rewardedAd: RewardedAd? = null
    private var soundDialog: AlertDialog? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var soundAutoCloseRunnable: Runnable? = null

    private val PREFS = "cleaner_prefs"
    private val KEY_TWO_SEC_COUNT = "two_sec_play_count"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_cleaner, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        loadRewardedAd()
        initMediaPlayers()

        val adapter = CleaningOptionsAdapter(cleaningOptionsData) { clickedOption ->
            val index = cleaningOptionsData.indexOf(clickedOption)
            handleOptionClick(index, clickedOption)
        }

        view.findViewById<RecyclerView>(R.id.optionsRecyclerView).apply {
            layoutManager = GridLayoutManager(requireContext(), 3)
            this.adapter = adapter
        }

        view.findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            dismissSoundDialog()
            requireActivity().findViewById<ViewPager2>(R.id.viewPager).currentItem = 1
        }
    }

    private fun handleOptionClick(index: Int, option: CleaningOption) {
        val isTwoSec = index == 0 || option.durationText.contains("2 seg")
        if (isTwoSec) {
            val prefs = requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val count = prefs.getInt(KEY_TWO_SEC_COUNT, 0)
            if (count < 3) {
                prefs.edit().putInt(KEY_TWO_SEC_COUNT, count + 1).apply()
                playSound(option)
                return
            }
        }
        showRewardedDialog(option)
    }

    private fun showRewardedDialog(option: CleaningOption) {
        AlertDialog.Builder(requireContext())
            .setTitle("Ver anuncio para continuar")
            .setMessage("Para reproducir el sonido de limpieza es necesario ver un breve anuncio.")
            .setPositiveButton("Continuar") { dialog, _ ->
                dialog.dismiss()
                showRewardedAd(option)
            }
            .setNegativeButton("Cancelar") { dialog, _ -> dialog.dismiss() }
            .setCancelable(false)
            .show()
    }

    private fun showRewardedAd(option: CleaningOption) {
        val act = activity ?: return
        val ad = rewardedAd
        if (ad != null) {
            ad.adEventCallback = object : RewardedAdEventCallback {
                override fun onAdDismissedFullScreenContent() {
                    // reproducir CUANDO el usuario cierra el anuncio
                    rewardedAd = null
                    loadRewardedAd()
                    act.runOnUiThread {
                        if (isAdded && !act.isFinishing && !act.isDestroyed) {
                            playSound(option)
                        }
                    }
                }
                override fun onAdFailedToShowFullScreenContent(fullScreenContentError: com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError) {
                    rewardedAd = null
                    loadRewardedAd()
                    act.runOnUiThread {
                        if (isAdded && !act.isFinishing && !act.isDestroyed) {
                            playSound(option)
                        }
                    }
                }
            }
            ad.show(act) { /* recompensa otorgada — no necesitamos acción aquí */ }
            rewardedAd = null
        } else {
            playSound(option)
            loadRewardedAd()
        }
    }

    private fun playSound(option: CleaningOption) {
        val act = activity ?: return
        if (act.isFinishing || act.isDestroyed || !isAdded) return

        dismissSoundDialog()

        val durationMs = when {
            option.durationText.contains("2 seg") -> 2_000L
            option.durationText.contains("5 seg") -> 5_000L
            option.durationText.contains("7 seg") -> 7_000L
            option.durationText.contains("10 seg") -> 10_000L
            option.durationText.contains("25 seg") -> 25_000L
            option.durationText.contains("50 seg") -> 50_000L
            option.durationText.contains("1 min") -> 60_000L
            option.durationText.contains("3 min") -> 180_000L
            option.durationText.contains("5 min") -> 300_000L
            option.mediaPlayer.duration > 0 -> option.mediaPlayer.duration.toLong()
            else -> 2_000L
        }

        option.mediaPlayer.setOnCompletionListener {
            mainHandler.post {
                dismissSoundDialog()
            }
        }

        try {
            option.mediaPlayer.seekTo(0)
            option.mediaPlayer.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        showSoundDialog()

        val autoClose = Runnable {
            dismissSoundDialog()
        }
        soundAutoCloseRunnable = autoClose
        mainHandler.postDelayed(autoClose, durationMs)
    }

    private fun dismissSoundDialog() {
        soundAutoCloseRunnable?.let { mainHandler.removeCallbacks(it) }
        soundAutoCloseRunnable = null
        stopAllMediaPlayers()
        if (soundDialog?.isShowing == true) {
            try {
                soundDialog?.dismiss()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        soundDialog = null
    }

    private fun showSoundDialog() {
        val ctx = context ?: return
        val act = activity ?: return
        if (act.isFinishing || act.isDestroyed || !isAdded) return

        if (soundDialog?.isShowing == true) {
            try {
                soundDialog?.dismiss()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val dialogView = LayoutInflater.from(ctx).inflate(R.layout.dialog_sound_playing, null)

        // Animar barras con delays escalonados
        val barIds = listOf(R.id.bar1, R.id.bar2, R.id.bar3, R.id.bar4, R.id.bar5, R.id.bar6, R.id.bar7)
        val delays = listOf(0L, 100L, 200L, 80L, 160L, 50L, 130L)
        barIds.forEachIndexed { i, id ->
            val anim = AnimationUtils.loadAnimation(ctx, R.anim.wave_bar)
            anim.startOffset = delays[i]
            dialogView.findViewById<View>(id).startAnimation(anim)
        }

        dialogView.findViewById<Button>(R.id.btnStopSound).setOnClickListener {
            dismissSoundDialog()
        }

        soundDialog = AlertDialog.Builder(ctx)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        soundDialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        try {
            soundDialog?.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadRewardedAd() {
        val adRequest = AdRequest.Builder(Ads.instance.rewarded).build()
        RewardedAd.load(adRequest, object : AdLoadCallback<RewardedAd> {
            override fun onAdLoaded(ad: RewardedAd) {
                activity?.runOnUiThread {
                    rewardedAd = ad
                }
            }
            override fun onAdFailedToLoad(adError: LoadAdError) {
                activity?.runOnUiThread {
                    rewardedAd = null
                }
            }
        })
    }

    private fun initMediaPlayers() {
        // Sonidos cortos generados por código (2s, 5s, 7s)
        val shortSounds = listOf(
            ToneGenerator.generateWavFile(requireContext(), "dos_s.wav", 2) to "2 seg",
            ToneGenerator.generateWavFile(requireContext(), "cinco_s.wav", 5) to "5 seg",
            ToneGenerator.generateWavFile(requireContext(), "siete_s.wav", 7) to "7 seg"
        )
        shortSounds.forEach { (file, label) ->
            val player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
            }
            mediaPlayers.add(player)
            cleaningOptionsData.add(CleaningOption(label, player))
        }

        // Sonidos desde raw
        listOf(
            R.raw.diez_s to "10 seg",
            R.raw.veinticinco_s to "25 seg",
            R.raw.cincuenta_s to "50 seg",
            R.raw.uno_m to "1 min",
            R.raw.tres_m to "3 min",
            R.raw.cinco_m to "5 min"
        ).forEach { (rawResId, durationText) ->
            val player = MediaPlayer.create(requireContext(), rawResId)
            mediaPlayers.add(player)
            cleaningOptionsData.add(CleaningOption(durationText, player))
        }
    }

    private fun stopAllMediaPlayers() {
        mediaPlayers.forEach {
            if (it.isPlaying) { it.pause(); it.seekTo(0) }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        dismissSoundDialog()
        mediaPlayers.forEach { it.release() }
        rewardedAd = null
    }
}
