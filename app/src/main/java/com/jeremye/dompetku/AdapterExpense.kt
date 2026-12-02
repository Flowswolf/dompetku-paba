package com.jeremye.dompetku

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.jeremye.dompetku.databinding.ItemExpenseBinding

class AdapterExpense(private val listExpense: ArrayList<dcExpense>) :
    RecyclerView.Adapter<AdapterExpense.ListViewHolder>() {

    private lateinit var onItemClickCallback: OnItemClickCallback

    interface OnItemClickCallback {
        fun onItemClicked(data: dcExpense)
        fun editData(pos: Int)
        fun delData(pos: Int)
    }

    fun setOnItemClickCallback(onItemClickCallback: OnItemClickCallback) {
        this.onItemClickCallback = onItemClickCallback
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ListViewHolder {
        val binding = ItemExpenseBinding.inflate(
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
        val expense = listExpense[position]

        holder.binding.tvKategoriExpense.text = expense.kategori
        holder.binding.tvNominalExpense.text = "Rp ${expense.nominal}"
        holder.binding.tvTanggalExpense.text = expense.tanggal
        holder.binding.tvKeteranganExpense.text =
            if (expense.keterangan.isEmpty()) "-" else expense.keterangan

        holder.itemView.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition != RecyclerView.NO_POSITION &&
                ::onItemClickCallback.isInitialized
            ) {
                onItemClickCallback.onItemClicked(listExpense[currentPosition])
            }
        }

        holder.binding.btnEdit.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition != RecyclerView.NO_POSITION &&
                ::onItemClickCallback.isInitialized
            ) {
                onItemClickCallback.editData(currentPosition)
            }
        }

        holder.binding.btnHapus.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition != RecyclerView.NO_POSITION &&
                ::onItemClickCallback.isInitialized
            ) {
                onItemClickCallback.delData(currentPosition)
            }
        }
    }

    override fun getItemCount(): Int {
        return listExpense.size
    }

    inner class ListViewHolder(val binding: ItemExpenseBinding) :
        RecyclerView.ViewHolder(binding.root)
}