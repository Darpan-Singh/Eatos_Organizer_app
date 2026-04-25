package com.thrillathon.tenant.ui.organiser

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.thrillathon.tenant.databinding.FragmentOrganiserBinding

class OrganiserFragment : Fragment() {

    private var _binding: FragmentOrganiserBinding? = null
    private val binding get() = _binding!!

    private val viewModel: OrganiserViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrganiserBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        viewModel.loadOrganizer()
    }

    private fun setupObservers() {
        viewModel.organiser.observe(viewLifecycleOwner, Observer { organiser ->
            organiser?.let {
                binding.tvName.text = it.name
                binding.tvStatus.text = it.status.uppercase()
                binding.tvType.text = it.type.uppercase()
                binding.tvPlan.text = it.plan.uppercase()
                binding.tvEmail.text = it.email.ifEmpty { "—" }
                binding.tvPhone.text = it.phone.ifEmpty { "—" }
                binding.tvTenantId.text = it.tenantId
            }
        })

        viewModel.loading.observe(viewLifecycleOwner, Observer { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.contentRoot.visibility = if (isLoading) View.GONE else View.VISIBLE
        })

        viewModel.error.observe(viewLifecycleOwner, Observer { error ->
            if (error != null) {
                binding.tvErrorMessage.text = error
                binding.tvErrorMessage.visibility = View.VISIBLE
            } else {
                binding.tvErrorMessage.visibility = View.GONE
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
