package com.meupet.app.ui.activity
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.meupet.app.R
import com.meupet.app.databinding.ActivityRegisterBinding
import com.meupet.app.util.ImageUtils
import com.meupet.app.viewmodel.AuthViewModel
class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val authViewModel: AuthViewModel by viewModels()
    private var photoUri: Uri? = null
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            binding.ivProfilePhoto.setImageURI(photoUri)
        }
    }
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            photoUri = it
            binding.ivProfilePhoto.setImageURI(it)
        }
    }
    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera()
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        observeAuthState()
        binding.ivProfilePhoto.setOnClickListener { showPhotoOptions() }
        binding.layoutPhotoUpload.setOnClickListener { showPhotoOptions() }
        binding.btnRegister.setOnClickListener {
            val name = binding.etFullName.text?.toString()?.trim() ?: ""
            val email = binding.etEmailRegister.text?.toString()?.trim() ?: ""
            val password = binding.etPasswordRegister.text?.toString() ?: ""
            val confirm = binding.etConfirmPassword.text?.toString() ?: ""
            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (password != confirm) {
                Toast.makeText(this, R.string.error_passwords_dont_match, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            authViewModel.registerWithEmail(email, password, name)
        }
        binding.tvLoginLink.setOnClickListener { finish() }
    }
    private fun showPhotoOptions() {
        val options = arrayOf(getString(R.string.btn_camera), getString(R.string.btn_gallery))
        android.app.AlertDialog.Builder(this)
            .setItems(options) { _, which ->
                if (which == 0) {
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                        == PackageManager.PERMISSION_GRANTED) {
                        launchCamera()
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                } else {
                    galleryLauncher.launch("image/*")
                }
            }.show()
    }
    private fun launchCamera() {
        val file = ImageUtils.createImageFile(this)
        photoUri = FileProvider.getUriForFile(this, "${packageName}.provider", file)
        cameraLauncher.launch(photoUri)
    }
    private fun observeAuthState() {
        authViewModel.authState.observe(this) { state ->
            when (state) {
                is AuthViewModel.AuthState.Loading -> binding.progressBarRegister.visibility = View.VISIBLE
                is AuthViewModel.AuthState.Success -> {
                    binding.progressBarRegister.visibility = View.GONE
                    startActivity(Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    })
                }
                is AuthViewModel.AuthState.Error -> {
                    binding.progressBarRegister.visibility = View.GONE
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
