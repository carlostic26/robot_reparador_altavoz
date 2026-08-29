package com.robotlimpiadorsonido.blogspot.screens

import android.media.MediaPlayer
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.robotlimpiadorsonido.blogspot.R

class LoadingFragment : Fragment() {

    private lateinit var progressBar: ProgressBar
    private lateinit var loadingText: TextView
    private lateinit var continueButton: Button
    private lateinit var mediaPlayer: MediaPlayer
    private var countDownTimer: CountDownTimer? = null

    private val totalDuration = 2000L

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_loading, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        progressBar = view.findViewById(R.id.progressBar)
        loadingText = view.findViewById(R.id.loadingTextView)
        continueButton = view.findViewById(R.id.continueButton)
        mediaPlayer = MediaPlayer.create(requireContext(), R.raw.splash)

        continueButton.isEnabled = false
        continueButton.backgroundTintList = ContextCompat.getColorStateList(requireContext(), R.color.disabledButtonTint)
        progressBar.max = (totalDuration / 100L).toInt()

        continueButton.setOnClickListener {
            (requireActivity().findViewById<ViewPager2>(R.id.viewPager)).currentItem = 1
        }

        startTimer()
    }

    private fun startTimer() {
        countDownTimer = object : CountDownTimer(totalDuration, 100L) {
            override fun onTick(millisUntilFinished: Long) {
                progressBar.progress = ((totalDuration - millisUntilFinished) / 100L).toInt()
            }

            override fun onFinish() {
                progressBar.progress = progressBar.max
                loadingText.text = "Completado"
                mediaPlayer.start()
                continueButton.isEnabled = true
                continueButton.backgroundTintList = ContextCompat.getColorStateList(requireContext(), R.color.royalBlue)
                continueButton.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white))
            }
        }.start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        countDownTimer?.cancel()
        try { mediaPlayer.release() } catch (e: Exception) { }
    }
}
