package com.meupet.app.ui.fragment
import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.meupet.app.R
import com.meupet.app.databinding.DialogAddVaccineBinding
import com.meupet.app.databinding.FragmentVaccinesBinding
import com.meupet.app.model.Pet
import com.meupet.app.model.Vaccine
import com.meupet.app.ui.adapter.VaccineAdapter
import com.meupet.app.util.DateUtils
import com.meupet.app.viewmodel.VaccinesViewModel
import kotlinx.coroutines.launch
class VaccinesFragment : Fragment() {
    private var _binding: FragmentVaccinesBinding? = null
    private val binding get() = _binding!!
    private val vaccinesViewModel: VaccinesViewModel by viewModels()
    private lateinit var vaccineAdapter: VaccineAdapter
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVaccinesBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModel()
        binding.fabAddVaccine.setOnClickListener {
            val petId = vaccinesViewModel.currentPetId.value
            if (petId.isNullOrEmpty()) {
                Toast.makeText(requireContext(), R.string.error_no_pet_selected, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            showAddVaccineDialog(null)
        }
        binding.cardCurrentPet.setOnClickListener { showPetSelectionDialog() }
    }
    private fun showPetSelectionDialog() {
        val pets = vaccinesViewModel.userPets.value ?: return
        if (pets.isEmpty()) return
        val names = pets.map { it.name }.toTypedArray()
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.current_pet_label)
            .setItems(names) { _, index -> vaccinesViewModel.selectPet(pets[index].id) }
            .show()
    }
    private fun setupRecyclerView() {
        vaccineAdapter = VaccineAdapter(
            onEditClick = { vaccine -> showAddVaccineDialog(vaccine) },
            onDeleteClick = { vaccine ->
                lifecycleScope.launch { vaccinesViewModel.deleteVaccine(vaccine.id) }
            }
        )
        binding.rvVaccines.layoutManager = LinearLayoutManager(requireContext())
        binding.rvVaccines.adapter = vaccineAdapter
    }
    private fun observeViewModel() {
        vaccinesViewModel.isLoading.observe(viewLifecycleOwner) { updateEmptyStates() }
        vaccinesViewModel.userPets.observe(viewLifecycleOwner) { pets ->
            val hasPets = pets.isNotEmpty()
            binding.fabAddVaccine.isEnabled = hasPets
            binding.cardCurrentPet.isClickable = hasPets
            if (hasPets) {
                val currentId = vaccinesViewModel.currentPetId.value
                val current = pets.find { it.id == currentId } ?: pets.first()
                updatePetCard(current)
            }
            updateEmptyStates()
        }
        vaccinesViewModel.currentPetId.observe(viewLifecycleOwner) { petId ->
            val pet = vaccinesViewModel.userPets.value?.find { it.id == petId }
            pet?.let { updatePetCard(it) }
        }
        vaccinesViewModel.vaccines.observe(viewLifecycleOwner) { entities ->
            val vaccines = entities.map {
                Vaccine(id = it.id, petId = it.petId, name = it.name, type = it.type,
                    appliedDate = it.appliedDate, nextDoseDate = it.nextDoseDate)
            }
            vaccineAdapter.submitList(vaccines)
            updateEmptyStates()
        }
        vaccinesViewModel.upToDateCount.observe(viewLifecycleOwner) {
            binding.tvUpToDateCount.text = it.toString()
        }
        vaccinesViewModel.delayedCount.observe(viewLifecycleOwner) {
            binding.tvDelayedCount.text = it.toString()
        }
        vaccinesViewModel.loadError.observe(viewLifecycleOwner) { error ->
            if (!error.isNullOrEmpty()) {
                Toast.makeText(requireContext(), R.string.error_generic, Toast.LENGTH_SHORT).show()
            }
        }
    }
    private fun updateEmptyStates() {
        val loading = vaccinesViewModel.isLoading.value ?: false
        val pets = vaccinesViewModel.userPets.value ?: emptyList()
        val hasPets = pets.isNotEmpty()
        val petSelected = !vaccinesViewModel.currentPetId.value.isNullOrEmpty()
        val vaccineCount = vaccineAdapter.itemCount
        binding.progressBarVaccines.visibility = if (loading) View.VISIBLE else View.GONE
        binding.tvNoPets.visibility = if (!loading && !hasPets) View.VISIBLE else View.GONE
        binding.rvVaccines.visibility = if (!loading && hasPets) View.VISIBLE else View.GONE
        binding.tvNoVaccines.visibility =
            if (!loading && hasPets && petSelected && vaccineCount == 0) View.VISIBLE else View.GONE
    }
    private fun updatePetCard(pet: Pet) {
        binding.tvCurrentPetName.text = pet.name
        if (pet.photoUrl.isNotEmpty()) {
            Glide.with(this).load(pet.photoUrl).circleCrop()
                .placeholder(R.drawable.ic_placeholder_pet)
                .into(binding.ivCurrentPetAvatar)
        }
    }
    private fun showAddVaccineDialog(existingVaccine: Vaccine?) {
        val dialog = Dialog(requireContext())
        val dialogBinding = DialogAddVaccineBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        existingVaccine?.let { v ->
            dialogBinding.etVaccineName.setText(v.name)
            dialogBinding.etVaccineType.setText(v.type)
            dialogBinding.etAppliedDate.setText(DateUtils.formatDate(v.appliedDate))
            dialogBinding.etAppliedDate.tag = v.appliedDate
            dialogBinding.etNextDoseDate.setText(DateUtils.formatDate(v.nextDoseDate))
            dialogBinding.etNextDoseDate.tag = v.nextDoseDate
        }
        dialogBinding.etAppliedDate.setOnClickListener {
            DateUtils.showDatePicker(requireContext()) { timestamp ->
                dialogBinding.etAppliedDate.setText(DateUtils.formatDate(timestamp))
                dialogBinding.etAppliedDate.tag = timestamp
            }
        }
        dialogBinding.etNextDoseDate.setOnClickListener {
            DateUtils.showDatePicker(requireContext()) { timestamp ->
                dialogBinding.etNextDoseDate.setText(DateUtils.formatDate(timestamp))
                dialogBinding.etNextDoseDate.tag = timestamp
            }
        }
        dialogBinding.btnCancelVaccine.setOnClickListener { dialog.dismiss() }
        dialogBinding.btnSaveVaccine.setOnClickListener {
            val name = dialogBinding.etVaccineName.text?.toString()?.trim() ?: ""
            val type = dialogBinding.etVaccineType.text?.toString()?.trim() ?: ""
            val appliedDate = dialogBinding.etAppliedDate.tag as? Long ?: 0L
            val nextDoseDate = dialogBinding.etNextDoseDate.tag as? Long ?: 0L
            if (name.isEmpty()) {
                Toast.makeText(requireContext(), R.string.error_vaccine_name_required, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val petId = vaccinesViewModel.currentPetId.value ?: ""
            if (petId.isEmpty()) {
                Toast.makeText(requireContext(), R.string.error_no_pet_selected, Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                return@setOnClickListener
            }
            val vaccine = Vaccine(
                id = existingVaccine?.id ?: "",
                petId = petId,
                name = name,
                type = type,
                appliedDate = appliedDate,
                nextDoseDate = nextDoseDate
            )
            lifecycleScope.launch {
                if (existingVaccine != null) vaccinesViewModel.updateVaccine(vaccine)
                else vaccinesViewModel.addVaccine(vaccine)
            }
            dialog.dismiss()
        }
        dialog.show()
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
