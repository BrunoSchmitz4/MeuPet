package com.meupet.app.ui.fragment
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.meupet.app.databinding.FragmentMyPostsBinding
import com.meupet.app.ui.adapter.MyPostAdapter
import com.meupet.app.viewmodel.MyPostsViewModel
class MyPostsFragment : Fragment() {
    private var _binding: FragmentMyPostsBinding? = null
    private val binding get() = _binding!!
    private val myPostsViewModel: MyPostsViewModel by viewModels()
    private lateinit var myPostAdapter: MyPostAdapter
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMyPostsBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        myPostAdapter = MyPostAdapter { pet ->
            val action = MyPostsFragmentDirections.actionNavMyPostsToPetDetail(pet.id)
            findNavController().navigate(action)
        }
        binding.rvMyPosts.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMyPosts.adapter = myPostAdapter
        binding.btnMyPostsBack.setOnClickListener { findNavController().popBackStack() }
        myPostsViewModel.myPets.observe(viewLifecycleOwner) { pets ->
            myPostAdapter.submitList(pets)
            val isEmpty = pets.isEmpty()
            binding.tvMyPostsEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
            binding.rvMyPosts.visibility = if (isEmpty) View.GONE else View.VISIBLE
        }
    }
    override fun onResume() {
        super.onResume()
        myPostsViewModel.load()
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
