package com.robotlimpiadorsonido.blogspot.screens.adapter

import android.graphics.PorterDuff // Importar
import android.graphics.PorterDuffColorFilter // Importar
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.robotlimpiadorsonido.blogspot.R
import com.robotlimpiadorsonido.blogspot.databinding.ItemCleaningOptionBinding
import com.robotlimpiadorsonido.blogspot.screens.CleaningOption
import com.google.android.material.card.MaterialCardView
import androidx.core.content.ContextCompat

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

            // --- CORRECCIÓN AQUÍ ---
            // Opción 1 (más simple y general): Usar setColorFilter
            val whiteColor = ContextCompat.getColor(binding.root.context, android.R.color.white)
            binding.iconImageView.setColorFilter(whiteColor, PorterDuff.Mode.SRC_IN)

            // Opción 2 (más moderna para VectorDrawables): Usar setImageTintList
            // Requiere AndroidX y es mejor si tus iconos son VectorDrawables
            /*
            val whiteColorStateList = ColorStateList.valueOf(ContextCompat.getColor(binding.root.context, android.R.color.white))
            binding.iconImageView.imageTintList = whiteColorStateList
            */


            // Cambiar la apariencia si la tarjeta está activa
            val cardView = binding.root as MaterialCardView
            if (isActive) {
                cardView.setCardBackgroundColor(ContextCompat.getColor(cardView.context, R.color.activeCardBackground))
                cardView.strokeColor = ContextCompat.getColor(cardView.context, R.color.activeCardStroke)
            } else {
                cardView.setCardBackgroundColor(ContextCompat.getColor(cardView.context, R.color.cardBackground))
                cardView.strokeColor = ContextCompat.getColor(cardView.context, R.color.whiteTransparent)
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