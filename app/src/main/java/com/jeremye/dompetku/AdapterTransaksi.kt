package com.jeremye.dompetku

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.jeremye.dompetku.databinding.ItemTransaksiBinding

class AdapterTransaksi(private val listTransaksi: ArrayList<dcTransaksi>) :
    RecyclerView.Adapter<AdapterTransaksi.ListViewHolder>() {

    private lateinit var onItemClickCallback: OnItemClickCallback

    interface OnItemClickCallback {
        fun onItemClicked(data: dcTransaksi)
        fun editData(data: dcTransaksi)
        fun delData(data: dcTransaksi)
    }

    fun setOnItemClickCallback(onItemClickCallback: OnItemClickCallback) {
        this.onItemClickCallback = onItemClickCallback
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ListViewHolder {
        val binding = ItemTransaksiBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ListViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ListViewHolder,
        position: Int
    ) {
        val transaksi = listTransaksi[position]

        holder.binding.tvJenisTransaksi.text = "[${transaksi.jenis}]"
        holder.binding.tvKategoriTransaksi.text = transaksi.kategori
        holder.binding.tvNominalTransaksi.text = "Rp ${transaksi.nominal}"
        holder.binding.tvTanggalTransaksi.text = transaksi.tanggal
        holder.binding.tvKeteranganTransaksi.text =
            if (transaksi.keterangan.isEmpty()) "-" else transaksi.keterangan

        holder.itemView.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition != RecyclerView.NO_POSITION &&
                ::onItemClickCallback.isInitialized
            ) {
                onItemClickCallback.onItemClicked(listTransaksi[currentPosition])
            }
        }

        holder.binding.btnEdit.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition != RecyclerView.NO_POSITION &&
                ::onItemClickCallback.isInitialized
            ) {
                onItemClickCallback.editData(listTransaksi[currentPosition])
            }
        }

        holder.binding.btnHapus.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition != RecyclerView.NO_POSITION &&
                ::onItemClickCallback.isInitialized
            ) {
                onItemClickCallback.delData(listTransaksi[currentPosition])
            }
        }
    }

    override fun getItemCount(): Int {
        return listTransaksi.size
    }

    inner class ListViewHolder(val binding: ItemTransaksiBinding) :
        RecyclerView.ViewHolder(binding.root)
}