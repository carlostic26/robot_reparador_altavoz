package com.robotlimpiadorsonido.blogspot.screens.adapter

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.graphics.PorterDuff
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.robotlimpiadorsonido.blogspot.R
import com.robotlimpiadorsonido.blogspot.databinding.ItemCleaningOptionBinding
import com.robotlimpiadorsonido.blogspot.screens.CleaningOption

class CleaningOptionsAdapter(
    private val options: List<CleaningOption>,
    private val onItemClick: (CleaningOption) -> Unit
) : RecyclerView.Adapter<CleaningOptionsAdapter.OptionViewHolder>() {

    private var activeCardPosition: Int = RecyclerView.NO_POSITION

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OptionViewHolder {
        val binding = ItemCleaningOptionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OptionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OptionViewHolder, position: Int) {
        val option = options[position]
        holder.bind(option, position == activeCardPosition)
    }

    override fun getItemCount(): Int = options.size

    inner class OptionViewHolder(private val binding: ItemCleaningOptionBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val clickedOption = options[position]
                    onItemClick(clickedOption)

                    val previousActivePosition = activeCardPosition
                    activeCardPosition = position
                    notifyItemChanged(previousActivePosition)
                    notifyItemChanged(activeCardPosition)
                }
            }
        }

        fun bind(option: CleaningOption, isActive: Boolean) {
            binding.durationTextView.text = option.durationText
            binding.iconImageView.setImageResource(R.drawable.icon)
            val whiteColor = ContextCompat.getColor(binding.root.context, android.R.color.white)
            binding.iconImageView.setColorFilter(whiteColor, PorterDuff.Mode.SRC_IN)

            val cardView = binding.root as MaterialCardView
            val activeColor = ContextCompat.getColor(cardView.context, R.color.activeCardBackground)
            val inactiveColor = ContextCompat.getColor(cardView.context, R.color.cardBackground)
            val activeStroke = ContextCompat.getColor(cardView.context, R.color.activeCardStroke)
            val inactiveStroke = ContextCompat.getColor(cardView.context, R.color.whiteTransparent)

            if (isActive) {
                cardView.setCardBackgroundColor(activeColor)
                cardView.strokeColor = activeStroke
            } else {
                // transición suave de morado → azul
                val currentColor = (cardView.cardBackgroundColor?.defaultColor ?: inactiveColor)
                if (currentColor != inactiveColor) {
                    ValueAnimator.ofObject(ArgbEvaluator(), currentColor, inactiveColor).apply {
                        duration = 500
                        addUpdateListener { cardView.setCardBackgroundColor(it.animatedValue as Int) }
                        start()
                    }
                    ValueAnimator.ofObject(ArgbEvaluator(), activeStroke, inactiveStroke).apply {
                        duration = 500
                        addUpdateListener { cardView.strokeColor = it.animatedValue as Int }
                        start()
                    }
                } else {
                    cardView.setCardBackgroundColor(inactiveColor)
                    cardView.strokeColor = inactiveStroke
                }
            }

            option.mediaPlayer.setOnCompletionListener {
                if (adapterPosition == activeCardPosition) {
                    activeCardPosition = RecyclerView.NO_POSITION
                    notifyItemChanged(adapterPosition)
                }
            }
        }
    }
}