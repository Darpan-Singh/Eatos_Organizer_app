package com.thrillathon.tenant.Viewmodel

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.thrillathon.tenant.R
import com.thrillathon.tenant.model.User

class UserAdapter(
    private val list: List<User>,
    private val onClick: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvUserName: TextView = itemView.findViewById(R.id.tvUserName)
        val tvVisitCount: TextView = itemView.findViewById(R.id.tvVisitCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = list[position]
        holder.tvUserName.text = user.name
        holder.tvVisitCount.text = user.visitCount.toString()
        holder.itemView.setOnClickListener { onClick(user) }
    }

    override fun getItemCount(): Int = list.size
}