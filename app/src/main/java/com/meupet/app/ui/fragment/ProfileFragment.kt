package com.meupet.app.ui.fragment
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.meupet.app.R
import com.meupet.app.databinding.DialogEditProfileBinding
import com.meupet.app.databinding.FragmentProfileBinding
import com.meupet.app.ui.activity.LoginActivity
import com.meupet.app.ui.adapter.MyPetAdapter
import com.meupet.app.viewmodel.ProfileViewModel
class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val profileViewModel: ProfileViewModel by viewModels()
    private lateinit var myPetAdapter: MyPetAdapter
    private var dialogBinding: DialogEditProfileBinding? = null
    private var pickedPhotoUri: Uri? = null
    private val editPhotoLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            pickedPhotoUri = it
            dialogBinding?.ivEditAvatar?.let { iv -> Glide.with(this).load(it).circleCrop().into(iv) }
        }
    }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupMyPetsRecyclerView()
        observeViewModel()
        binding.btnEditProfile.setOnClickListener { showEditProfileDialog() }
        binding.layoutFavorites.setOnClickListener {
            findNavController().navigate(R.id.action_nav_profile_to_favorites)
        }
        binding.layoutMyPosts.setOnClickListener {
            findNavController().navigate(R.id.action_nav_profile_to_my_posts)
        }
        binding.layoutLogOut.setOnClickListener {
            profileViewModel.signOut()
            startActivity(Intent(requireContext(), LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
        }
        binding.layoutAddAnotherPet.setOnClickListener { findNavController().navigate(R.id.nav_add) }
        binding.tvAddPetLink.setOnClickListener { findNavController().navigate(R.id.nav_add) }
    }
    private fun setupMyPetsRecyclerView() {
        myPetAdapter = MyPetAdapter { pet ->
            val action = ProfileFragmentDirections.actionNavProfileToPetDetail(pet.id)
            findNavController().navigate(action)
        }
        binding.rvMyPets.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvMyPets.adapter = myPetAdapter
    }
    private fun observeViewModel() {
        profileViewModel.currentUser.observe(viewLifecycleOwner) { user ->
            user ?: return@observe
            binding.tvProfileName.text = user.name
            binding.tvProfileEmail.text = user.email
            binding.tvRescuedPetsCount.text = user.petsCount.toString()
            if (user.photoUrl.isNotEmpty()) {
                Glide.with(this).load(user.photoUrl).circleCrop()
                    .placeholder(R.drawable.ic_nav_profile)
                    .into(binding.ivProfileAvatar)
            }
        }
        profileViewModel.myPets.observe(viewLifecycleOwner) { pets ->
            myPetAdapter.submitList(pets)
        }
        profileViewModel.updateState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is ProfileViewModel.UpdateState.Success -> {
                    Toast.makeText(requireContext(), R.string.msg_profile_updated, Toast.LENGTH_SHORT).show()
                    profileViewModel.clearUpdateState()
                }
                is ProfileViewModel.UpdateState.Error -> {
                    val msg = state.message.ifEmpty { getString(R.string.error_profile_update_failed) }
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                    profileViewModel.clearUpdateState()
                }
                else -> Unit
            }
        }
    }
    private fun showEditProfileDialog() {
        pickedPhotoUri = null
        val dlgBinding = DialogEditProfileBinding.inflate(layoutInflater)
        dialogBinding = dlgBinding
        val currentUser = profileViewModel.currentUser.value
        dlgBinding.etEditName.setText(currentUser?.name ?: "")
        if (!currentUser?.photoUrl.isNullOrEmpty()) {
            Glide.with(this).load(currentUser?.photoUrl).circleCrop()
                .placeholder(R.drawable.ic_nav_profile)
                .into(dlgBinding.ivEditAvatar)
        }
        dlgBinding.btnEditChangePhoto.setOnClickListener { editPhotoLauncher.launch("image/*") }
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.edit_profile_title)
            .setView(dlgBinding.root)
            .setPositiveButton(R.string.btn_save) { _, _ ->
                val name = dlgBinding.etEditName.text?.toString()?.trim().orEmpty()
                if (name.isEmpty()) {
                    Toast.makeText(requireContext(), R.string.error_name_empty, Toast.LENGTH_SHORT).show()
                } else {
                    profileViewModel.updateProfile(name, pickedPhotoUri)
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .setOnDismissListener { dialogBinding = null }
            .show()
    }
    override fun onDestroyView() {
        super.onDestroyView()
        dialogBinding = null
        _binding = null
    }
}
