package com.meupet.app.ui.fragment
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.meupet.app.R
import com.meupet.app.databinding.FragmentMapBinding
import com.meupet.app.model.Pet
import com.meupet.app.model.PetStatus
import com.meupet.app.viewmodel.MapViewModel
class MapFragment : Fragment(), OnMapReadyCallback {
    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!
    private val mapViewModel: MapViewModel by activityViewModels()
    private var googleMap: GoogleMap? = null
    private var showLost = true
    private var showFound = true
    private var showAdoption = true
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mapFragment = childFragmentManager.findFragmentById(R.id.mapView) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
        mapViewModel.selectedPet.observe(viewLifecycleOwner) { pet ->
            if (pet != null) showBottomSheet(pet) else hideBottomSheet()
        }
        binding.btnCloseMapSheet.setOnClickListener { mapViewModel.selectPet(null) }
        binding.btnViewMapPetDetails.setOnClickListener {
            mapViewModel.selectedPet.value?.let { pet ->
                val action = MapFragmentDirections.actionNavMapToPetDetail(pet.id)
                findNavController().navigate(action)
            }
        }
        binding.chipMapLost.setOnClickListener {
            showLost = !showLost
            binding.chipMapLost.setBackgroundResource(
                if (showLost) R.drawable.bg_status_lost else R.drawable.bg_chip_unselected
            )
            mapViewModel.filterPets(showLost, showFound, showAdoption)
        }
        binding.chipMapFound.setOnClickListener {
            showFound = !showFound
            binding.chipMapFound.setBackgroundResource(
                if (showFound) R.drawable.bg_status_found else R.drawable.bg_chip_unselected
            )
            mapViewModel.filterPets(showLost, showFound, showAdoption)
        }
        binding.chipMapAdoption.setOnClickListener {
            showAdoption = !showAdoption
            binding.chipMapAdoption.setBackgroundResource(
                if (showAdoption) R.drawable.bg_status_adoption else R.drawable.bg_chip_unselected
            )
            mapViewModel.filterPets(showLost, showFound, showAdoption)
        }
    }
    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        map.setOnMarkerClickListener { marker ->
            val pet = marker.tag as? Pet
            mapViewModel.selectPet(pet)
            true
        }
        mapViewModel.petsForMap.observe(viewLifecycleOwner) { pets ->
            map.clear()
            pets.forEach { pet ->
                if (pet.latitude != 0.0 || pet.longitude != 0.0) {
                    val pos = LatLng(pet.latitude, pet.longitude)
                    val markerColor = when (pet.status) {
                        PetStatus.LOST.name -> BitmapDescriptorFactory.HUE_RED
                        PetStatus.FOUND.name -> BitmapDescriptorFactory.HUE_BLUE
                        else -> BitmapDescriptorFactory.HUE_ORANGE
                    }
                    val marker = map.addMarker(
                        MarkerOptions()
                            .position(pos)
                            .title(pet.name)
                            .icon(BitmapDescriptorFactory.defaultMarker(markerColor))
                    )
                    marker?.tag = pet
                }
            }
            val target = mapViewModel.selectedPet.value ?: pets.firstOrNull()
            if (target != null && (target.latitude != 0.0 || target.longitude != 0.0)) {
                val zoom = if (mapViewModel.selectedPet.value != null) 15f else 12f
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(target.latitude, target.longitude), zoom))
            }
        }
    }
    private fun showBottomSheet(pet: Pet) {
        binding.layoutMapBottomSheet.visibility = View.VISIBLE
        binding.tvMapPetName.text = pet.name
        binding.tvMapPetStatus.text = pet.status
        binding.tvMapPetLocation.text = pet.locationName
        Glide.with(this).load(pet.photoUrl).placeholder(R.drawable.ic_placeholder_pet)
            .into(binding.ivMapPetPhoto)
    }
    private fun hideBottomSheet() {
        binding.layoutMapBottomSheet.visibility = View.GONE
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
