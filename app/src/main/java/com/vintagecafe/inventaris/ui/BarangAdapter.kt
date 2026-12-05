package com.vintagecafe.inventaris.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.vintagecafe.inventaris.R
import com.vintagecafe.inventaris.databinding.ItemBarangBinding

data class BarangItem(
    val id: String,
    val kode: String,
    val nama: String,
    val kategori: String,
    val satuan: String,
    val stok: Int
)

class BarangAdapter : RecyclerView.Adapter<BarangAdapter.VH>() {
    private var items: List<BarangItem> = emptyList()

    fun submit(list: List<BarangItem>) {
        items = list
        notifyDataSetChanged()
    }

    inner class VH(val b: ItemBarangBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemBarangBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val it = items[position]
        val ctx = holder.itemView.context
        holder.b.tvNama.text = it.nama
        holder.b.tvMeta.text = "${it.kode} · ${it.kategori}"
        holder.b.tvStok.text = "${it.stok} ${it.satuan}"

        val low = it.stok <= 5
        holder.b.tvStok.setBackgroundColor(
            ContextCompat.getColor(ctx, if (low) R.color.bad_soft else R.color.emerald_ice)
        )
        holder.b.tvStok.setTextColor(
            ContextCompat.getColor(ctx, if (low) R.color.bad else R.color.emerald_forest)
        )
    }
}
