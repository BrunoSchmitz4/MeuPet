package com.meupet.app.ui.adapter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.meupet.app.R
import com.meupet.app.model.Vaccine
import com.meupet.app.util.DateUtils
class VaccineAdapter(
    private val onEditClick: (Vaccine) -> Unit,
    private val onDeleteClick: (Vaccine) -> Unit
) : ListAdapter<Vaccine, VaccineAdapter.VaccineViewHolder>(DIFF_CALLBACK) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VaccineViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_vaccine, parent, false)
        return VaccineViewHolder(view)
    }
    override fun onBindViewHolder(holder: VaccineViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    inner class VaccineViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val viewStatusStrip: View = itemView.findViewById(R.id.viewStatusStrip)
        private val tvVaccineName: TextView = itemView.findViewById(R.id.tvVaccineName)
        private val tvVaccineType: TextView = itemView.findViewById(R.id.tvVaccineType)
        private val tvVaccineStatus: TextView = itemView.findViewById(R.id.tvVaccineStatus)
        private val tvAppliedDate: TextView = itemView.findViewById(R.id.tvAppliedDate)
        private val tvNextDoseDate: TextView = itemView.findViewById(R.id.tvNextDoseDate)
        private val btnEditVaccine: ImageButton = itemView.findViewById(R.id.btnEditVaccine)
        private val btnDeleteVaccine: ImageButton = itemView.findViewById(R.id.btnDeleteVaccine)
        fun bind(vaccine: Vaccine) {
            tvVaccineName.text = vaccine.name
            tvVaccineType.text = vaccine.type
            tvAppliedDate.text = DateUtils.formatDate(vaccine.appliedDate)
            tvNextDoseDate.text = DateUtils.formatDate(vaccine.nextDoseDate)
            val isDelayed = vaccine.nextDoseDate <= System.currentTimeMillis()
            val colorRes = if (isDelayed) R.color.colorVaccineDelayed else R.color.colorVaccineOnTime
            val color = ContextCompat.getColor(itemView.context, colorRes)
            viewStatusStrip.setBackgroundColor(color)
            tvVaccineStatus.setText(if (isDelayed) R.string.status_delayed else R.string.status_on_time)
            tvVaccineStatus.setTextColor(color)
            btnEditVaccine.setOnClickListener { onEditClick(vaccine) }
            btnDeleteVaccine.setOnClickListener { onDeleteClick(vaccine) }
        }
    }
    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Vaccine>() {
            override fun areItemsTheSame(oldItem: Vaccine, newItem: Vaccine) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Vaccine, newItem: Vaccine) = oldItem == newItem
        }
    }
}
