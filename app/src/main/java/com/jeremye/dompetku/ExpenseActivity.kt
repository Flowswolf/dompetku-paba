package com.jeremye.dompetku

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.jeremye.dompetku.databinding.ActivityExpenseBinding
import com.jeremye.dompetku.databinding.DialogExpenseBinding

class ExpenseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExpenseBinding
    private var _arExpense = ArrayList<dcExpense>()
    private var _arKategori = ArrayList<dcKategori>()
    private lateinit var adapterExpense: AdapterExpense
    lateinit var sp: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityExpenseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        sp = getSharedPreferences("data_SP", MODE_PRIVATE)

        bacaKategoriDariSP()
        bacaExpenseDariSP()
        tampilkanData()

        binding.btnTambahExpense.setOnClickListener {
            showDialogTambahData()
        }
    }

    private fun bacaKategoriDariSP() {
        val gson = Gson()
        val isiSP = sp.getString("spKategori", null)
        val type = object : TypeToken<ArrayList<dcKategori>>() {}.type

        if (isiSP != null) {
            _arKategori = gson.fromJson(isiSP, type)
        }
    }

    private fun bacaExpenseDariSP() {
        val gson = Gson()
        val isiSP = sp.getString("spExpense", null)
        val type = object : TypeToken<ArrayList<dcExpense>>() {}.type

        if (isiSP != null) {
            _arExpense = gson.fromJson(isiSP, type)
        }
    }

    private fun simpanKeSP() {
        val gson = Gson()
        val json = gson.toJson(_arExpense)

        sp.edit {
            putString("spExpense", json)
        }
    }

    private fun getListKategoriExpense(): ArrayList<String> {
        val listNama = ArrayList<String>()
        for (item in _arKategori) {
            if (item.jenis == "Expense") {
                listNama.add(item.nama)
            }
        }
        return listNama
    }

    private fun tampilkanData() {
        binding.rvExpense.layoutManager = LinearLayoutManager(this)
        adapterExpense = AdapterExpense(_arExpense)
        binding.rvExpense.adapter = adapterExpense

        adapterExpense.setOnItemClickCallback(object : AdapterExpense.OnItemClickCallback {
            override fun onItemClicked(data: dcExpense) {
                Toast.makeText(
                    this@ExpenseActivity,
                    "${data.kategori}: Rp ${data.nominal}",
                    Toast.LENGTH_SHORT
                ).show()
            }

            override fun editData(pos: Int) {
                showDialogUbahData(pos)
            }

            override fun delData(pos: Int) {
                AlertDialog.Builder(this@ExpenseActivity)
                    .setTitle("Konfirmasi HAPUS DATA")
                    .setMessage("Apakah benar pengeluaran '${_arExpense[pos].kategori}' sebesar Rp ${_arExpense[pos].nominal} akan dihapus?")
                    .setPositiveButton("Hapus") { _, _ ->
                        _arExpense.removeAt(pos)
                        simpanKeSP()
                        adapterExpense.notifyItemRemoved(pos)
                        adapterExpense.notifyItemRangeChanged(pos, _arExpense.size)
                        Toast.makeText(
                            this@ExpenseActivity,
                            "Pengeluaran berhasil dihapus",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        })
    }

    private fun showDialogTambahData() {
        val listKategoriExpense = getListKategoriExpense()
        if (listKategoriExpense.isEmpty()) {
            Toast.makeText(
                this,
                "Belum ada kategori Expense. Tambahkan dulu di Master Kategori!",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val dialogBinding = DialogExpenseBinding.inflate(layoutInflater)
        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listKategoriExpense
        )
        dialogBinding.spKategoriExpense.adapter = spinnerAdapter

        AlertDialog.Builder(this)
            .setTitle("Tambah Pengeluaran")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { _, _ ->
                val kategori = dialogBinding.spKategoriExpense.selectedItem.toString()
                val nominalText = dialogBinding.etNominalExpense.text.toString().trim()
                val tanggal = dialogBinding.etTanggalExpense.text.toString().trim()
                val keterangan = dialogBinding.etKeteranganExpense.text.toString().trim()

                if (nominalText.isEmpty() || tanggal.isEmpty()) {
                    Toast.makeText(
                        this,
                        "Nominal dan tanggal wajib diisi!",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                val nominal = nominalText.toLongOrNull()
                if (nominal == null || nominal <= 0) {
                    Toast.makeText(
                        this,
                        "Nominal harus berupa angka lebih dari 0!",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                _arExpense.add(dcExpense(kategori, nominal, tanggal, keterangan))
                simpanKeSP()
                adapterExpense.notifyItemInserted(_arExpense.size - 1)
                Toast.makeText(this, "Pengeluaran ditambahkan", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDialogUbahData(pos: Int) {
        val listKategoriExpense = getListKategoriExpense()
        if (listKategoriExpense.isEmpty()) {
            Toast.makeText(
                this,
                "Belum ada kategori Expense. Tambahkan dulu di Master Kategori!",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val dialogBinding = DialogExpenseBinding.inflate(layoutInflater)
        val dataLama = _arExpense[pos]

        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listKategoriExpense
        )
        dialogBinding.spKategoriExpense.adapter = spinnerAdapter

        val indexKategoriLama = listKategoriExpense.indexOf(dataLama.kategori)
        if (indexKategoriLama >= 0) {
            dialogBinding.spKategoriExpense.setSelection(indexKategoriLama)
        }

        dialogBinding.etNominalExpense.setText(dataLama.nominal.toString())
        dialogBinding.etTanggalExpense.setText(dataLama.tanggal)
        dialogBinding.etKeteranganExpense.setText(dataLama.keterangan)

        AlertDialog.Builder(this)
            .setTitle("Ubah Pengeluaran")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { _, _ ->
                val kategoriBaru = dialogBinding.spKategoriExpense.selectedItem.toString()
                val nominalText = dialogBinding.etNominalExpense.text.toString().trim()
                val tanggalBaru = dialogBinding.etTanggalExpense.text.toString().trim()
                val keteranganBaru = dialogBinding.etKeteranganExpense.text.toString().trim()

                if (nominalText.isEmpty() || tanggalBaru.isEmpty()) {
                    Toast.makeText(
                        this,
                        "Nominal dan tanggal wajib diisi!",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                val nominalBaru = nominalText.toLongOrNull()
                if (nominalBaru == null || nominalBaru <= 0) {
                    Toast.makeText(
                        this,
                        "Nominal harus berupa angka lebih dari 0!",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                _arExpense[pos].kategori = kategoriBaru
                _arExpense[pos].nominal = nominalBaru
                _arExpense[pos].tanggal = tanggalBaru
                _arExpense[pos].keterangan = keteranganBaru

                simpanKeSP()
                adapterExpense.notifyItemChanged(pos)
                Toast.makeText(this, "Pengeluaran berhasil diubah", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}