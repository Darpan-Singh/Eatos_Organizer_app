package com.thrillathon.client.ui.organiser

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.thrillathon.client.R
import com.thrillathon.client.model.Organiser

class OrganiserFragment : Fragment() {

    private val viewModel: OrganiserViewModel by viewModels()
    private val TAG = "OrganiserFragment"

    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvPhone: TextView
    private lateinit var tvAddress: TextView
    private lateinit var tvWebsite: TextView
    private lateinit var tvDescription: TextView
    private lateinit var tvEvents: TextView
    private lateinit var tvActiveEvents: TextView
    private lateinit var tvRevenue: TextView
    private lateinit var tvStatus: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var contentRoot: View
    private lateinit var tvErrorMessage: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_organiser, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Log.d(TAG, "OrganiserFragment onViewCreated called")

        try {
            tvName = view.findViewById(R.id.tvName)
            tvEmail = view.findViewById(R.id.tvEmail)
            tvPhone = view.findViewById(R.id.tvPhone)
            tvAddress = view.findViewById(R.id.tvAddress)
            tvWebsite = view.findViewById(R.id.tvWebsite)
            tvDescription = view.findViewById(R.id.tvDescription)
            tvEvents = view.findViewById(R.id.tvEvents)
            tvActiveEvents = view.findViewById(R.id.tvActiveEvents)
            tvRevenue = view.findViewById(R.id.tvRevenue)
            tvStatus = view.findViewById(R.id.tvStatus)
            progressBar = view.findViewById(R.id.progressBar)
            contentRoot = view.findViewById(R.id.contentRoot)
            tvErrorMessage = view.findViewById(R.id.tvErrorMessage)
        } catch (e: Exception) {
            Log.e(TAG, "Error finding views: ${e.message}", e)
            Toast.makeText(requireContext(), "Error initializing views", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            Log.d(TAG, "Loading: $isLoading")
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            contentRoot.visibility = if (isLoading) View.INVISIBLE else View.VISIBLE
        }

        viewModel.error.observe(viewLifecycleOwner) { message ->
            Log.e(TAG, "Error: $message")
            if (!message.isNullOrEmpty()) {
                tvErrorMessage.text = message
                tvErrorMessage.visibility = View.VISIBLE
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
            } else {
                tvErrorMessage.visibility = View.GONE
            }
        }

        viewModel.organiser.observe(viewLifecycleOwner) {
            Log.d(TAG, "Organiser data received: ${it.name}")
            bindData(it)
        }

        Log.d(TAG, "Loading organizer data")
        viewModel.loadOrganizer()
    }

    @SuppressLint("SetTextI18n")
    private fun bindData(org: Organiser) {
        try {
            Log.d(TAG, "Binding data for organizer: ${org.name}")
            tvName.text = org.name
            tvEmail.text = org.email.ifEmpty { "—" }
            tvPhone.text = org.phone.ifEmpty { "—" }
            tvAddress.text = org.address.ifEmpty { "—" }
            tvWebsite.text = org.website.ifEmpty { "—" }
            tvDescription.text = org.description.ifEmpty { "No description provided." }

            tvEvents.text = "${org.totalEvents}"
            tvActiveEvents.text = "${org.activeEvents}"
            tvRevenue.text = if (org.totalRevenue > 0) "₹${org.totalRevenue}" else "₹0"

            tvStatus.text = org.status.uppercase()
            tvErrorMessage.visibility = View.GONE
        } catch (e: Exception) {
            Log.e(TAG, "Error binding data: ${e.message}", e)
        }
    }
}
