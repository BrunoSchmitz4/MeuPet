package com.meupet.app.ui.fragment
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.meupet.app.R
import com.meupet.app.databinding.FragmentPetDetailBinding
import com.meupet.app.model.PetStatus
import com.meupet.app.viewmodel.PetDetailViewModel
class PetDetailFragment : Fragment() {
    private var _binding: FragmentPetDetailBinding? = null
    private val binding get() = _binding!!
    private val petDetailViewModel: PetDetailViewModel by viewModels()
    private val args: PetDetailFragmentArgs by navArgs()
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPetDetailBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        petDetailViewModel.loadPet(args.petId)
        observeViewModel()
        binding.btnDetailBack.setOnClickListener { findNavController().popBackStack() }
        binding.btnDetailFavorite.setOnClickListener { petDetailViewModel.toggleFavorite() }
        binding.btnEditPet.setOnClickListener {
            val pet = petDetailViewModel.pet.value ?: return@setOnClickListener
            val action = PetDetailFragmentDirections.actionNavPetDetailToAdd(pet.id)
            findNavController().navigate(action)
        }
        binding.btnDeletePet.setOnClickListener { confirmDelete() }
        binding.btnDetailAction.setOnClickListener { showContactDialog() }
    }
    private fun showContactDialog() {
        val email = petDetailViewModel.ownerEmail.value.orEmpty()
        val phone = petDetailViewModel.pet.value?.contactPhone.orEmpty()
        val lines = mutableListOf<String>()
        if (email.isNotBlank()) lines.add(getString(R.string.contact_email_line, email))
        if (phone.isNotBlank()) lines.add(getString(R.string.contact_phone_line, phone))
        val message = if (lines.isEmpty()) getString(R.string.contact_no_info)
        else lines.joinToString("\n\n")
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.contact_dialog_title)
            .setMessage(message)
            .setPositiveButton(R.string.btn_close, null)
            .show()
    }
    private fun confirmDelete() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_pet_title)
            .setMessage(R.string.delete_pet_message)
            .setPositiveButton(R.string.btn_delete) { _, _ -> petDetailViewModel.deletePet() }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }
    private fun observeViewModel() {
        petDetailViewModel.pet.observe(viewLifecycleOwner) { pet ->
            pet ?: return@observe
            binding.tvDetailPetName.text = pet.name
            binding.tvDetailBreedAge.text = listOf(pet.breed, pet.age).filter { it.isNotEmpty() }.joinToString(" • ")
            binding.tvDetailSex.text = pet.sex
            binding.tvDetailSize.text = pet.size
            binding.tvDetailDescription.text = pet.description
            binding.tvDetailLocation.text = pet.locationName
            binding.tvDetailOwnerName.text = pet.ownerName
            binding.tvDetailStatus.text = pet.status
            val (bgRes, labelRes) = when (pet.status) {
                PetStatus.LOST.name -> Pair(R.drawable.bg_status_lost, R.string.status_lost)
                PetStatus.FOUND.name -> Pair(R.drawable.bg_status_found, R.string.status_found)
                else -> Pair(R.drawable.bg_status_adoption, R.string.status_adoption)
            }
            binding.tvDetailStatus.setBackgroundResource(bgRes)
            binding.tvDetailStatus.setText(labelRes)
            Glide.with(this).load(pet.photoUrl).placeholder(R.drawable.ic_placeholder_pet)
                .into(binding.ivPetDetailPhoto)
            if (pet.ownerPhotoUrl.isNotEmpty()) {
                Glide.with(this).load(pet.ownerPhotoUrl).circleCrop()
                    .placeholder(R.drawable.ic_nav_profile)
                    .into(binding.ivDetailOwnerAvatar)
            }
        }
        petDetailViewModel.isFavorite.observe(viewLifecycleOwner) { isFav ->
            binding.btnDetailFavorite.setImageResource(
                if (isFav) R.drawable.ic_heart_filled else R.drawable.ic_heart
            )
        }
        petDetailViewModel.favoriteToast.observe(viewLifecycleOwner) { isFavorite ->
            isFavorite ?: return@observe
            val message = if (isFavorite) R.string.msg_favorited else R.string.msg_unfavorited
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        }
        petDetailViewModel.isOwner.observe(viewLifecycleOwner) { isOwner ->
            binding.layoutOwnerActions.visibility = if (isOwner) View.VISIBLE else View.GONE
            binding.btnDetailAction.visibility = if (isOwner) View.GONE else View.VISIBLE
        }
        petDetailViewModel.deleteState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is PetDetailViewModel.DeleteState.Success -> {
                    Toast.makeText(requireContext(), R.string.msg_pet_deleted, Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                }
                is PetDetailViewModel.DeleteState.Error -> {
                    Toast.makeText(requireContext(), R.string.error_delete_failed, Toast.LENGTH_LONG).show()
                }
                else -> Unit
            }
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
