package com.thrillathon.tenant.ui.users

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.thrillathon.tenant.R
import com.thrillathon.tenant.repository.UserApiRepository
import com.thrillathon.tenant.Viewmodel.UserAdapter
import com.thrillathon.tenant.ui.organiser.AddNewGuestActivity
import com.thrillathon.tenant.utils.PreferencesManager

class UserFragment : Fragment() {

    private val TAG = "UserFragment"
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyView: View
    private lateinit var tvEmptyText: TextView
    private lateinit var addGuestButton: Button
    private lateinit var preferencesManager: PreferencesManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_user, container, false)

        recyclerView = view.findViewById(R.id.eventRecycler)
        progressBar = view.findViewById(R.id.progressBar)
        emptyView = view.findViewById(R.id.emptyView)
        tvEmptyText = view.findViewById(R.id.tvEmptyText)
        addGuestButton = view.findViewById(R.id.addnewpeople)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        preferencesManager = PreferencesManager(requireContext())

        // Initial empty state
        recyclerView.adapter = UserAdapter(emptyList()) { }

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set up Add New Guest button click listener
        addGuestButton.setOnClickListener {
            val intent = Intent(requireContext(), AddNewGuestActivity::class.java)
            startActivity(intent)
        }

        loadUsers()
    }

    private fun loadUsers() {
        val token = preferencesManager.getAuthToken()
        val tenantId = preferencesManager.getTenantId()

        if (token.isNullOrEmpty() || tenantId.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "Not authenticated", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        emptyView.visibility = View.GONE

        UserApiRepository(token).getTenantUsers(
            tenantId = tenantId,
            onSuccess = { userList ->
                Log.d(TAG, "Successfully fetched ${userList.size} users")
                activity?.runOnUiThread {
                    if (isAdded) {
                        progressBar.visibility = View.GONE
                        if (userList.isEmpty()) {
                            emptyView.visibility = View.VISIBLE
                        } else {
                            recyclerView.adapter = UserAdapter(userList) { user ->
                                // Handle user click if needed
                            }
                        }
                    }
                }
            },
            onError = { message ->
                Log.e(TAG, "Error fetching users: $message")
                activity?.runOnUiThread {
                    if (isAdded) {
                        progressBar.visibility = View.GONE
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                        tvEmptyText.text = message
                        emptyView.visibility = View.VISIBLE
                    }
                }
            }
        )
    }
}
