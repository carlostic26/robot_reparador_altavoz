package com.robotlimpiadorsonido.blogspot.screens

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.robotlimpiadorsonido.blogspot.R

class TutorialFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_tutorial, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val gifUrl = "https://blogger.googleusercontent.com/img/a/AVvXsEiCS8i3p-1NBuRSNUzpR29AyflACGWaHZA8GP92ERyOjTa3az7u9dH3tP5jgjyAL9BJSeeF1rH6XR2jGSNS697COHIkCPlEqQ077W1EKbjfOPsKNxIJocH9H5DGux3-FX3EGb7JesqkMbS0yMeox2PnUpdRD4WY1Ogx96OpHE5ijvHTcFmLjp1YtQdDFQ"

        Glide.with(this)
            .load(gifUrl)
            .placeholder(R.drawable.loading_placeholder)
            .error(R.drawable.loading_placeholder)
            .into(view.findViewById<ImageView>(R.id.gifImageView))

        view.findViewById<ImageButton>(R.id.btnContinuarTutorial).setOnClickListener {
            (requireActivity().findViewById<ViewPager2>(R.id.viewPager)).currentItem = 2
        }
    }
}
