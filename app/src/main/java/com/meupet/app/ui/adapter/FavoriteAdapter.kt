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
import com.meupet.app.database.entity.FavoriteEntity
import com.meupet.app.model.PetStatus
class FavoriteAdapter(
    private val onClick: (FavoriteEntity) -> Unit
) : ListAdapter<FavoriteEntity, FavoriteAdapter.FavoriteViewHolder>(DIFF_CALLBACK) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pet_row, parent, false)
        return FavoriteViewHolder(view)
    }
    override fun onBindViewHolder(holder: FavoriteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    inner class FavoriteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val root: View = itemView.findViewById(R.id.layoutRowRoot)
        private val ivPhoto: ImageView = itemView.findViewById(R.id.ivRowPhoto)
        private val tvName: TextView = itemView.findViewById(R.id.tvRowName)
        private val tvSubtitle: TextView = itemView.findViewById(R.id.tvRowSubtitle)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvRowStatus)
        fun bind(favorite: FavoriteEntity) {
            tvName.text = favorite.petName
            tvSubtitle.visibility = View.GONE
            val (bgRes, labelRes) = when (favorite.status) {
                PetStatus.LOST.name -> Pair(R.drawable.bg_status_lost, R.string.status_lost)
                PetStatus.FOUND.name -> Pair(R.drawable.bg_status_found, R.string.status_found)
                else -> Pair(R.drawable.bg_status_adoption, R.string.status_adoption)
            }
            tvStatus.setBackgroundResource(bgRes)
            tvStatus.setText(labelRes)
            Glide.with(itemView.context)
                .load(favorite.petPhotoUrl)
                .placeholder(R.drawable.ic_placeholder_pet)
                .centerCrop()
                .into(ivPhoto)
            root.setOnClickListener { onClick(favorite) }
        }
    }
    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<FavoriteEntity>() {
            override fun areItemsTheSame(oldItem: FavoriteEntity, newItem: FavoriteEntity) =
                oldItem.petId == newItem.petId
            override fun areContentsTheSame(oldItem: FavoriteEntity, newItem: FavoriteEntity) =
                oldItem == newItem
        }
    }
}
