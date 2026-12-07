package com.flora.app.util

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding

class BindingVH<B : ViewBinding>(val b: B) : RecyclerView.ViewHolder(b.root)

class SimpleAdapter<T, B : ViewBinding>(
    private val inflate: (LayoutInflater, ViewGroup, Boolean) -> B,
    private val bind: (B, T) -> Unit
) : RecyclerView.Adapter<BindingVH<B>>() {

    var items: List<T> = emptyList()
        set(value) { field = value; notifyDataSetChanged() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        BindingVH(inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: BindingVH<B>, position: Int) = bind(holder.b, items[position])
}
