package com.meupet.app.ui.fragment
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.meupet.app.R
import com.meupet.app.databinding.FragmentHomeBinding
import com.meupet.app.model.PetStatus
import com.meupet.app.ui.adapter.PetAdapter
import com.meupet.app.viewmodel.HomeViewModel
import com.meupet.app.viewmodel.MapViewModel
class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val homeViewModel: HomeViewModel by viewModels()
    private val mapViewModel: MapViewModel by activityViewModels()
    private lateinit var petAdapter: PetAdapter
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModel()
        setupFilterChips()
        binding.swipeRefresh.setOnRefreshListener { homeViewModel.loadPets() }
    }
    private fun setupRecyclerView() {
        petAdapter = PetAdapter(
            onDetailClick = { pet ->
                val action = HomeFragmentDirections.actionNavHomeToPetDetail(pet.id)
                findNavController().navigate(action)
            },
            onFavoriteClick = { pet -> homeViewModel.toggleFavorite(pet) },
            onMapClick = { pet ->
                mapViewModel.selectPet(pet)
                requireActivity().findViewById<BottomNavigationView>(R.id.bottomNavigationView)
                    .selectedItemId = R.id.nav_map
            }
        )
        binding.rvPetFeed.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPetFeed.adapter = petAdapter
    }
    private fun observeViewModel() {
        homeViewModel.filteredPets.observe(viewLifecycleOwner) { pets ->
            petAdapter.submitList(pets)
            binding.swipeRefresh.isRefreshing = false
            binding.layoutEmptyState.visibility = if (pets.isEmpty()) View.VISIBLE else View.GONE
            binding.rvPetFeed.visibility = if (pets.isEmpty()) View.GONE else View.VISIBLE
        }
        homeViewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            if (loading) binding.progressBarHome.visibility = View.VISIBLE
            else binding.progressBarHome.visibility = View.GONE
        }
        homeViewModel.favoriteToast.observe(viewLifecycleOwner) { isFavorite ->
            isFavorite ?: return@observe
            val message = if (isFavorite) R.string.msg_favorited else R.string.msg_unfavorited
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        }
    }
    private fun setupFilterChips() {
        binding.chipAll.setOnClickListener { homeViewModel.filterByStatus(null) }
        binding.chipAdoption.setOnClickListener { homeViewModel.filterByStatus(PetStatus.ADOPTION.name) }
        binding.chipLost.setOnClickListener { homeViewModel.filterByStatus(PetStatus.LOST.name) }
        binding.chipFound.setOnClickListener { homeViewModel.filterByStatus(PetStatus.FOUND.name) }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
