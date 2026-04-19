package com.thrillathon.client.ui.events

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.thrillathon.client.R
import com.thrillathon.client.model.Event
import com.thrillathon.client.repository.EventApiRepository
import com.thrillathon.client.utils.PreferencesManager
import org.json.JSONArray
import org.json.JSONObject

class EventFragment : Fragment() {

    private val TAG = "EventFragment"
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyView: TextView
    private lateinit var preferencesManager: PreferencesManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_event, container, false)
        
        recyclerView = view.findViewById(R.id.eventRecycler)
        progressBar = view.findViewById(R.id.progressBar)
        emptyView = view.findViewById(R.id.emptyView)
        
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        preferencesManager = PreferencesManager(requireContext())

        // Initialize with empty adapter to avoid "No adapter attached" warning
        recyclerView.adapter = EventAdapter(emptyList()) { }

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated")
        loadEvents()
    }

    private fun loadEvents() {
        val token = preferencesManager.getAuthToken()
        
        Log.d(TAG, "Loading events. Token exists: ${!token.isNullOrEmpty()}")

        if (token.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "Not authenticated", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        emptyView.visibility = View.GONE

        val openEventDetails: (Event) -> Unit = { event -> openEventDetail(event) }

        EventApiRepository(token).getEvents(
            onSuccess = { eventList ->
                Log.d(TAG, "Successfully fetched ${eventList.size} events")
                if (isAdded) {
                    requireActivity().runOnUiThread {
                        progressBar.visibility = View.GONE
                        if (eventList.isEmpty()) {
                            emptyView.visibility = View.VISIBLE
                            recyclerView.adapter = EventAdapter(emptyList(), openEventDetails)
                        } else {
                            emptyView.visibility = View.GONE
                            recyclerView.adapter = EventAdapter(eventList, openEventDetails)
                        }
                    }
                }
            },
            onError = { message ->
                Log.e(TAG, "Error fetching events: $message")
                if (isAdded) {
                    requireActivity().runOnUiThread {
                        progressBar.visibility = View.GONE
                        Toast.makeText(requireContext(), "Failed to load events: $message", Toast.LENGTH_SHORT).show()
                        emptyView.text = "Error: $message"
                        emptyView.visibility = View.VISIBLE
                    }
                }
            }
        )
    }

    private fun openEventDetail(event: Event) {
        val intent = Intent(requireContext(), EventDetailActivity::class.java)
        intent.putExtra("event_id", event.id)
        intent.putExtra("name", event.eventName)
        intent.putExtra("date", event.date)
        intent.putExtra("status", event.status)
        intent.putExtra("description", event.description)
        intent.putExtra("location", event.location)

        val seatingsArray = JSONArray()
        event.seatings.forEach { seating ->
            val seatingObj = JSONObject().apply {
                put("seatType", seating.seatType)
                put("price", seating.price)
                put("totalSeats", seating.totalSeats)
                put("lockedSeats", seating.lockedSeats)
                put("seatsSold", seating.seatsSold)
                put("isActive", seating.isActive)
            }
            seatingsArray.put(seatingObj)
        }
        intent.putExtra("seatings_json", seatingsArray.toString())

        startActivity(intent)
    }
}
