package com.robotlimpiadorsonido.blogspot.screens

import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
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

    private val PREFS = "cleaner_prefs"
    private val KEY_FIRST_SESSION = "first_session_used"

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
            requireActivity().findViewById<ViewPager2>(R.id.viewPager).currentItem = 1
        }
    }

    private fun handleOptionClick(index: Int, option: CleaningOption) {
        val prefs = requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val isShortSound = index <= 3 // 2seg, 5seg, 7seg, 10seg
        val firstSessionFree = !prefs.getBoolean(KEY_FIRST_SESSION, false)

        if (isShortSound && firstSessionFree) {
            prefs.edit().putBoolean(KEY_FIRST_SESSION, true).apply()
            playSound(option)
        } else {
            showRewardedDialog(option)
        }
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
        val activity = activity ?: return
        val ad = rewardedAd
        if (ad != null) {
            ad.adEventCallback = object : RewardedAdEventCallback {
                override fun onAdDismissedFullScreenContent() {
                    // reproducir CUANDO el usuario cierra el anuncio
                    rewardedAd = null
                    loadRewardedAd()
                    playSound(option)
                }
                override fun onAdFailedToShowFullScreenContent(fullScreenContentError: com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError) {
                    rewardedAd = null
                    loadRewardedAd()
                    playSound(option)
                }
            }
            ad.show(activity) { /* recompensa otorgada — no necesitamos acción aquí */ }
            rewardedAd = null
        } else {
            playSound(option)
            loadRewardedAd()
        }
    }

    private fun playSound(option: CleaningOption) {
        stopAllMediaPlayers()
        option.mediaPlayer.seekTo(0)
        option.mediaPlayer.start()
        showSoundDialog(option)

        option.mediaPlayer.setOnCompletionListener {
            soundDialog?.dismiss()
            soundDialog = null
        }
    }

    private fun showSoundDialog(option: CleaningOption) {
        soundDialog?.dismiss()

        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_sound_playing, null)

        // Animar barras con delays escalonados
        val barIds = listOf(R.id.bar1, R.id.bar2, R.id.bar3, R.id.bar4, R.id.bar5, R.id.bar6, R.id.bar7)
        val delays = listOf(0L, 100L, 200L, 80L, 160L, 50L, 130L)
        barIds.forEachIndexed { i, id ->
            val anim = AnimationUtils.loadAnimation(requireContext(), R.anim.wave_bar)
            anim.startOffset = delays[i]
            dialogView.findViewById<View>(id).startAnimation(anim)
        }

        dialogView.findViewById<Button>(R.id.btnStopSound).setOnClickListener {
            stopAllMediaPlayers()
            soundDialog?.dismiss()
            soundDialog = null
        }

        soundDialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(false)
            .create()

        soundDialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        soundDialog?.show()
    }

    private fun loadRewardedAd() {
        val adRequest = AdRequest.Builder(Ads.instance.rewarded).build()
        RewardedAd.load(adRequest, object : AdLoadCallback<RewardedAd> {
            override fun onAdLoaded(ad: RewardedAd) { rewardedAd = ad }
            override fun onAdFailedToLoad(adError: LoadAdError) { rewardedAd = null }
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
        soundDialog?.dismiss()
        soundDialog = null
        mediaPlayers.forEach { it.release() }
        rewardedAd = null
    }
}
