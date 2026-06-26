package com.meupet.app.ui.fragment
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.meupet.app.databinding.FragmentFavoritesBinding
import com.meupet.app.ui.adapter.FavoriteAdapter
import com.meupet.app.viewmodel.FavoritesViewModel
class FavoritesFragment : Fragment() {
    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!
    private val favoritesViewModel: FavoritesViewModel by viewModels()
    private lateinit var favoriteAdapter: FavoriteAdapter
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        favoriteAdapter = FavoriteAdapter { favorite ->
            val action = FavoritesFragmentDirections.actionNavFavoritesToPetDetail(favorite.petId)
            findNavController().navigate(action)
        }
        binding.rvFavorites.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFavorites.adapter = favoriteAdapter
        binding.btnFavoritesBack.setOnClickListener { findNavController().popBackStack() }
        favoritesViewModel.favorites.observe(viewLifecycleOwner) { favorites ->
            favoriteAdapter.submitList(favorites)
            val isEmpty = favorites.isEmpty()
            binding.tvFavoritesEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
            binding.rvFavorites.visibility = if (isEmpty) View.GONE else View.VISIBLE
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
