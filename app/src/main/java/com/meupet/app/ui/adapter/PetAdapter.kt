package com.meupet.app.ui.adapter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.meupet.app.R
import com.meupet.app.model.Pet
class PetAdapter(
    private val onDetailClick: (Pet) -> Unit,
    private val onFavoriteClick: (Pet) -> Unit,
    private val onMapClick: (Pet) -> Unit
) : ListAdapter<Pet, PetAdapter.PetViewHolder>(DIFF_CALLBACK) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PetViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pet_card, parent, false)
        return PetViewHolder(view)
    }
    override fun onBindViewHolder(holder: PetViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    inner class PetViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivPetPhoto: ImageView = itemView.findViewById(R.id.ivPetPhoto)
        private val ivUserAvatar: ImageView = itemView.findViewById(R.id.ivUserAvatar)
        private val tvUserName: TextView = itemView.findViewById(R.id.tvUserName)
        private val tvPostTime: TextView = itemView.findViewById(R.id.tvPostTime)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        private val tvPetName: TextView = itemView.findViewById(R.id.tvPetName)
        private val tvBreedAge: TextView = itemView.findViewById(R.id.tvBreedAge)
        private val btnFavorite: ImageButton = itemView.findViewById(R.id.btnFavorite)
        private val btnViewMap: View = itemView.findViewById(R.id.btnViewMap)
        private val btnDetails: View = itemView.findViewById(R.id.btnDetails)
        fun bind(pet: Pet) {
            tvPetName.text = pet.name
            tvUserName.text = pet.ownerName
            tvBreedAge.text = if (pet.age.isNotEmpty()) "${pet.breed} • ${pet.age}" else pet.breed
            tvStatus.text = pet.status
            val bgRes = when (pet.status) {
                "LOST"  -> R.drawable.bg_status_lost
                "FOUND" -> R.drawable.bg_status_found
                else    -> R.drawable.bg_status_adoption
            }
            tvStatus.setBackgroundResource(bgRes)
            Glide.with(itemView.context)
                .load(pet.photoUrl)
                .placeholder(R.drawable.ic_placeholder_pet)
                .into(ivPetPhoto)
            if (pet.ownerPhotoUrl.isNotEmpty()) {
                Glide.with(itemView.context)
                    .load(pet.ownerPhotoUrl)
                    .circleCrop()
                    .placeholder(R.drawable.ic_nav_profile)
                    .into(ivUserAvatar)
            }
            btnDetails.setOnClickListener { onDetailClick(pet) }
            btnFavorite.setOnClickListener { onFavoriteClick(pet) }
            btnViewMap.setOnClickListener { onMapClick(pet) }
        }
    }
    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Pet>() {
            override fun areItemsTheSame(oldItem: Pet, newItem: Pet) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Pet, newItem: Pet) = oldItem == newItem
        }
    }
}
