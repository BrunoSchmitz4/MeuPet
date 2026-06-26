package com.meupet.app.ui.adapter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.meupet.app.R
import com.meupet.app.model.Pet
import com.meupet.app.model.PetStatus
class MyPostAdapter(
    private val onClick: (Pet) -> Unit
) : ListAdapter<Pet, MyPostAdapter.MyPostViewHolder>(DIFF_CALLBACK) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyPostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pet_row, parent, false)
        return MyPostViewHolder(view)
    }
    override fun onBindViewHolder(holder: MyPostViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    inner class MyPostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val root: View = itemView.findViewById(R.id.layoutRowRoot)
        private val ivPhoto: ImageView = itemView.findViewById(R.id.ivRowPhoto)
        private val tvName: TextView = itemView.findViewById(R.id.tvRowName)
        private val tvSubtitle: TextView = itemView.findViewById(R.id.tvRowSubtitle)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvRowStatus)
        fun bind(pet: Pet) {
            tvName.text = pet.name
            tvSubtitle.text = if (pet.age.isNotEmpty()) "${pet.breed} • ${pet.age}" else pet.breed
            tvSubtitle.visibility = if (pet.breed.isEmpty() && pet.age.isEmpty()) View.GONE else View.VISIBLE
            val (bgRes, labelRes) = when (pet.status) {
                PetStatus.LOST.name -> Pair(R.drawable.bg_status_lost, R.string.status_lost)
                PetStatus.FOUND.name -> Pair(R.drawable.bg_status_found, R.string.status_found)
                else -> Pair(R.drawable.bg_status_adoption, R.string.status_adoption)
            }
            tvStatus.setBackgroundResource(bgRes)
            tvStatus.setText(labelRes)
            Glide.with(itemView.context)
                .load(pet.photoUrl)
                .placeholder(R.drawable.ic_placeholder_pet)
                .centerCrop()
                .into(ivPhoto)
            root.setOnClickListener { onClick(pet) }
        }
    }
    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Pet>() {
            override fun areItemsTheSame(oldItem: Pet, newItem: Pet) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Pet, newItem: Pet) = oldItem == newItem
        }
    }
}
