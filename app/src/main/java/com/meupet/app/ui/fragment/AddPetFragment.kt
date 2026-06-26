package com.meupet.app.ui.fragment
import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.google.android.gms.location.LocationServices
import com.meupet.app.R
import com.meupet.app.databinding.FragmentAddPetBinding
import com.meupet.app.model.PetStatus
import com.meupet.app.util.ImageUtils
import com.meupet.app.viewmodel.AddPetViewModel
class AddPetFragment : Fragment() {
    private var _binding: FragmentAddPetBinding? = null
    private val binding get() = _binding!!
    private val addPetViewModel: AddPetViewModel by viewModels()
    private val args: AddPetFragmentArgs by navArgs()
    private var cameraFileUri: Uri? = null
    private var currentLatitude = 0.0
    private var currentLongitude = 0.0
    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            addPetViewModel.setPhotoUri(cameraFileUri)
            binding.ivPetPhotoPreview.setImageURI(cameraFileUri)
            binding.ivPetPhotoPreview.visibility = View.VISIBLE
            binding.layoutUploadPlaceholder.visibility = View.GONE
        }
    }
    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            addPetViewModel.setPhotoUri(it)
            binding.ivPetPhotoPreview.setImageURI(it)
            binding.ivPetPhotoPreview.visibility = View.VISIBLE
            binding.layoutUploadPlaceholder.visibility = View.GONE
        }
    }
    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchCamera() else Toast.makeText(requireContext(), R.string.error_camera_permission, Toast.LENGTH_SHORT).show()
    }
    private val locationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { perms ->
        if (perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true) fetchLocation()
    }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddPetBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupSpinners()
        setupPostTypeSelection()
        observeViewModel()
        requestLocation()
        args.petId?.let { petId ->
            enterEditModeUi()
            addPetViewModel.loadPetForEdit(petId)
        }
        binding.btnCameraCapture.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) launchCamera()
            else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
        binding.btnGalleryPick.setOnClickListener { galleryLauncher.launch("image/*") }
        binding.btnPublishPost.setOnClickListener { submitForm() }
    }
    private fun setupSpinners() {
        val ageAdapter = ArrayAdapter.createFromResource(requireContext(), R.array.age_options, android.R.layout.simple_spinner_item)
        ageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerAge.adapter = ageAdapter
        val sexAdapter = ArrayAdapter.createFromResource(requireContext(), R.array.sex_options, android.R.layout.simple_spinner_item)
        sexAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSex.adapter = sexAdapter
        val sizeAdapter = ArrayAdapter.createFromResource(requireContext(), R.array.size_options, android.R.layout.simple_spinner_item)
        sizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSize.adapter = sizeAdapter
    }
    private fun setupPostTypeSelection() {
        binding.layoutTypeAdoption.setOnClickListener { addPetViewModel.selectedPostType.value = PetStatus.ADOPTION }
        binding.layoutTypeLost.setOnClickListener { addPetViewModel.selectedPostType.value = PetStatus.LOST }
        binding.layoutTypeFound.setOnClickListener { addPetViewModel.selectedPostType.value = PetStatus.FOUND }
        addPetViewModel.selectedPostType.observe(viewLifecycleOwner) { type ->
            binding.layoutTypeAdoption.setBackgroundResource(
                if (type == PetStatus.ADOPTION) R.drawable.bg_post_type_selected else R.drawable.bg_post_type_unselected)
            binding.layoutTypeLost.setBackgroundResource(
                if (type == PetStatus.LOST) R.drawable.bg_post_type_selected else R.drawable.bg_post_type_unselected)
            binding.layoutTypeFound.setBackgroundResource(
                if (type == PetStatus.FOUND) R.drawable.bg_post_type_selected else R.drawable.bg_post_type_unselected)
        }
    }
    private fun submitForm() {
        val name = binding.etPetName.text?.toString()?.trim() ?: ""
        val breed = binding.etBreed.text?.toString()?.trim() ?: ""
        val age = binding.spinnerAge.selectedItem?.toString() ?: ""
        val sex = binding.spinnerSex.selectedItem?.toString() ?: ""
        val size = binding.spinnerSize.selectedItem?.toString() ?: ""
        val description = binding.etDescription.text?.toString()?.trim() ?: ""
        val location = binding.etLocation.text?.toString()?.trim() ?: ""
        val phone = binding.etContactPhone.text?.toString()?.trim() ?: ""
        addPetViewModel.publishPet(name, breed, age, sex, size, description, location, phone, currentLatitude, currentLongitude)
    }
    private fun observeViewModel() {
        addPetViewModel.publishState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AddPetViewModel.PublishState.Loading -> binding.progressBarAddPet.visibility = View.VISIBLE
                is AddPetViewModel.PublishState.Success -> {
                    binding.progressBarAddPet.visibility = View.GONE
                    val msg = if (addPetViewModel.isEditing) R.string.msg_pet_updated else R.string.post_published
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.nav_home)
                }
                is AddPetViewModel.PublishState.Error -> {
                    binding.progressBarAddPet.visibility = View.GONE
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
        addPetViewModel.editPet.observe(viewLifecycleOwner) { pet ->
            pet ?: return@observe
            binding.etPetName.setText(pet.name)
            binding.etBreed.setText(pet.breed)
            binding.etDescription.setText(pet.description)
            binding.etLocation.setText(pet.locationName)
            binding.etContactPhone.setText(pet.contactPhone)
            selectSpinnerValue(binding.spinnerAge, pet.age)
            selectSpinnerValue(binding.spinnerSex, pet.sex)
            selectSpinnerValue(binding.spinnerSize, pet.size)
            if (pet.photoUrl.isNotEmpty()) {
                binding.layoutUploadPlaceholder.visibility = View.GONE
                binding.ivPetPhotoPreview.visibility = View.VISIBLE
                Glide.with(this).load(pet.photoUrl)
                    .placeholder(R.drawable.ic_placeholder_pet)
                    .into(binding.ivPetPhotoPreview)
            }
        }
    }
    private fun enterEditModeUi() {
        binding.tvAddPetTitle.setText(R.string.edit_pet_title)
        binding.tvAddPetSubtitle.setText(R.string.edit_pet_subtitle)
        binding.btnPublishPost.setText(R.string.btn_save_changes)
    }
    private fun selectSpinnerValue(spinner: Spinner, value: String) {
        val adapter = spinner.adapter ?: return
        for (i in 0 until adapter.count) {
            if (adapter.getItem(i)?.toString() == value) {
                spinner.setSelection(i)
                return
            }
        }
    }
    private fun requestLocation() {
        val fineGranted = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fineGranted || coarseGranted) fetchLocation()
        else locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    @SuppressLint("MissingPermission")
    private fun fetchLocation() {
        LocationServices.getFusedLocationProviderClient(requireContext())
            .lastLocation.addOnSuccessListener { location ->
                location?.let {
                    currentLatitude = it.latitude
                    currentLongitude = it.longitude
                }
            }
    }

    private fun launchCamera() {
        val file = ImageUtils.createImageFile(requireContext())
        cameraFileUri = FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.provider", file)
        cameraLauncher.launch(cameraFileUri)
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
