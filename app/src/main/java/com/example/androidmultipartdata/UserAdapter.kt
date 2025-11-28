package com.example.androidmultipartdata

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class UserAdapter(private val items: MutableList<UserResponse>) :
    RecyclerView.Adapter<UserAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.itemImg)
        val name: TextView = view.findViewById(R.id.itemName)
        val dob: TextView = view.findViewById(R.id.itemDob)
        val gender: TextView = view.findViewById(R.id.itemGender)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val u = items[position]
        holder.name.text = u.Name
        holder.dob.text = u.Dob
        holder.gender.text = u.Gender
        if (!u.ImageUrl.isNullOrBlank()) {
            Glide.with(holder.img.context).load(u.ImageUrl).into(holder.img)
        } else {
            holder.img.setImageResource(R.mipmap.ic_launcher)
        }
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<UserResponse>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}