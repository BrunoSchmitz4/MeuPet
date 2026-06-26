package com.meupet.app.ui.adapter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.meupet.app.R
import com.meupet.app.model.Pet
class MyPetAdapter(
    private val onViewProfileClick: (Pet) -> Unit
) : ListAdapter<Pet, MyPetAdapter.MyPetViewHolder>(DIFF_CALLBACK) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyPetViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_my_pet, parent, false)
        return MyPetViewHolder(view)
    }
    override fun onBindViewHolder(holder: MyPetViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    inner class MyPetViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivMyPetPhoto: ImageView = itemView.findViewById(R.id.ivMyPetPhoto)
        private val tvMyPetName: TextView = itemView.findViewById(R.id.tvMyPetName)
        private val tvMyPetSpecies: TextView = itemView.findViewById(R.id.tvMyPetSpecies)
        private val btnViewProfile: Button = itemView.findViewById(R.id.btnViewProfile)
        fun bind(pet: Pet) {
            tvMyPetName.text = pet.name
            tvMyPetSpecies.text = pet.breed
            Glide.with(itemView.context)
                .load(pet.photoUrl)
                .placeholder(R.drawable.ic_placeholder_pet)
                .centerCrop()
                .into(ivMyPetPhoto)
            btnViewProfile.setOnClickListener { onViewProfileClick(pet) }
        }
    }
    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Pet>() {
            override fun areItemsTheSame(oldItem: Pet, newItem: Pet) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Pet, newItem: Pet) = oldItem == newItem
        }
    }
}
