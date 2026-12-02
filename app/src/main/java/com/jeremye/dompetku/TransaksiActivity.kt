package com.jeremye.dompetku

import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.jeremye.dompetku.databinding.ActivityTransaksiBinding
import com.jeremye.dompetku.databinding.DialogTransaksiBinding

class TransaksiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTransaksiBinding
    private var _arKategori = ArrayList<dcKategori>()
    private var _arIncome = ArrayList<dcIncome>()
    private var _arExpense = ArrayList<dcExpense>()
    private var _arTransaksi = ArrayList<dcTransaksi>()
    private var _arTransaksiTampil = ArrayList<dcTransaksi>()

    private lateinit var adapterTransaksi: AdapterTransaksi
    lateinit var sp: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityTransaksiBinding.inflate(layoutInflater)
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

        setupFilterDanSort()
        setupRecyclerView()
        muatSemuaData()

        binding.etCariTransaksi.doAfterTextChanged {
            terapkanFilterCariSort()
        }
    }

    private fun setupFilterDanSort() {
        val opsiFilter = arrayOf("Semua", "Income", "Expense")
        val adapterFilter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            opsiFilter
        )
        binding.spFilterJenis.adapter = adapterFilter

        val opsiSort = arrayOf("Urutan Default", "Nominal Terbesar", "Nominal Terkecil")
        val adapterSort = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            opsiSort
        )
        binding.spSortTransaksi.adapter = adapterSort

        val listenerSpinner = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                terapkanFilterCariSort()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.spFilterJenis.onItemSelectedListener = listenerSpinner
        binding.spSortTransaksi.onItemSelectedListener = listenerSpinner
    }

    private fun setupRecyclerView() {
        binding.rvTransaksi.layoutManager = LinearLayoutManager(this)
        adapterTransaksi = AdapterTransaksi(_arTransaksiTampil)
        binding.rvTransaksi.adapter = adapterTransaksi

        adapterTransaksi.setOnItemClickCallback(object : AdapterTransaksi.OnItemClickCallback {
            override fun onItemClicked(data: dcTransaksi) {
                Toast.makeText(
                    this@TransaksiActivity,
                    "[${data.jenis}] ${data.kategori}: Rp ${data.nominal}",
                    Toast.LENGTH_SHORT
                ).show()
            }

            override fun editData(data: dcTransaksi) {
                showDialogUbahData(data)
            }

            override fun delData(data: dcTransaksi) {
                AlertDialog.Builder(this@TransaksiActivity)
                    .setTitle("Konfirmasi HAPUS DATA")
                    .setMessage("Apakah benar transaksi ${data.jenis} '${data.kategori}' sebesar Rp ${data.nominal} akan dihapus?")
                    .setPositiveButton("Hapus") { _, _ ->
                        if (data.jenis == "Income") {
                            _arIncome.removeAt(data.indexAsli)
                            simpanIncomeKeSP()
                        } else {
                            _arExpense.removeAt(data.indexAsli)
                            simpanExpenseKeSP()
                        }
                        gabungkanTransaksi()
                        terapkanFilterCariSort()
                        Toast.makeText(
                            this@TransaksiActivity,
                            "Transaksi berhasil dihapus",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        })
    }

    private fun muatSemuaData() {
        val gson = Gson()

        val isiKategori = sp.getString("spKategori", null)
        if (isiKategori != null) {
            val typeKategori = object : TypeToken<ArrayList<dcKategori>>() {}.type
            _arKategori = gson.fromJson(isiKategori, typeKategori)
        }

        val isiIncome = sp.getString("spIncome", null)
        if (isiIncome != null) {
            val typeIncome = object : TypeToken<ArrayList<dcIncome>>() {}.type
            _arIncome = gson.fromJson(isiIncome, typeIncome)
        }

        val isiExpense = sp.getString("spExpense", null)
        if (isiExpense != null) {
            val typeExpense = object : TypeToken<ArrayList<dcExpense>>() {}.type
            _arExpense = gson.fromJson(isiExpense, typeExpense)
        }

        gabungkanTransaksi()
        terapkanFilterCariSort()
    }

    private fun gabungkanTransaksi() {
        _arTransaksi.clear()

        for (i in _arIncome.indices) {
            val item = _arIncome[i]
            _arTransaksi.add(
                dcTransaksi(
                    jenis = "Income",
                    kategori = item.kategori,
                    nominal = item.nominal,
                    tanggal = item.tanggal,
                    keterangan = item.keterangan,
                    indexAsli = i
                )
            )
        }

        for (i in _arExpense.indices) {
            val item = _arExpense[i]
            _arTransaksi.add(
                dcTransaksi(
                    jenis = "Expense",
                    kategori = item.kategori,
                    nominal = item.nominal,
                    tanggal = item.tanggal,
                    keterangan = item.keterangan,
                    indexAsli = i
                )
            )
        }
    }

    private fun terapkanFilterCariSort() {
        val kataKunci = binding.etCariTransaksi.text.toString().trim().lowercase()
        val filterJenis = binding.spFilterJenis.selectedItem?.toString() ?: "Semua"
        val sortMode = binding.spSortTransaksi.selectedItem?.toString() ?: "Urutan Default"

        _arTransaksiTampil.clear()

        for (item in _arTransaksi) {
            val cocokJenis = (filterJenis == "Semua") || (item.jenis == filterJenis)
            val cocokCari = kataKunci.isEmpty() ||
                    item.kategori.lowercase().contains(kataKunci) ||
                    item.keterangan.lowercase().contains(kataKunci) ||
                    item.tanggal.lowercase().contains(kataKunci)

            if (cocokJenis && cocokCari) {
                _arTransaksiTampil.add(item)
            }
        }

        if (sortMode == "Nominal Terbesar") {
            _arTransaksiTampil.sortByDescending { it.nominal }
        } else if (sortMode == "Nominal Terkecil") {
            _arTransaksiTampil.sortBy { it.nominal }
        }

        adapterTransaksi.notifyDataSetChanged()
    }

    private fun simpanIncomeKeSP() {
        val json = Gson().toJson(_arIncome)
        sp.edit {
            putString("spIncome", json)
        }
    }

    private fun simpanExpenseKeSP() {
        val json = Gson().toJson(_arExpense)
        sp.edit {
            putString("spExpense", json)
        }
    }

    private fun getListKategoriByJenis(jenis: String): ArrayList<String> {
        val listNama = ArrayList<String>()
        for (item in _arKategori) {
            if (item.jenis == jenis) {
                listNama.add(item.nama)
            }
        }
        return listNama
    }

    private fun showDialogUbahData(data: dcTransaksi) {
        val listKategori = getListKategoriByJenis(data.jenis)
        if (listKategori.isEmpty()) {
            Toast.makeText(
                this,
                "Kategori untuk ${data.jenis} tidak ditemukan!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val dialogBinding = DialogTransaksiBinding.inflate(layoutInflater)
        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listKategori
        )
        dialogBinding.spKategoriTransaksi.adapter = spinnerAdapter

        val indexKategoriLama = listKategori.indexOf(data.kategori)
        if (indexKategoriLama >= 0) {
            dialogBinding.spKategoriTransaksi.setSelection(indexKategoriLama)
        }

        dialogBinding.etNominalTransaksi.setText(data.nominal.toString())
        dialogBinding.etTanggalTransaksi.setText(data.tanggal)
        dialogBinding.etKeteranganTransaksi.setText(data.keterangan)

        AlertDialog.Builder(this)
            .setTitle("Ubah ${data.jenis}")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { _, _ ->
                val kategoriBaru = dialogBinding.spKategoriTransaksi.selectedItem.toString()
                val nominalText = dialogBinding.etNominalTransaksi.text.toString().trim()
                val tanggalBaru = dialogBinding.etTanggalTransaksi.text.toString().trim()
                val keteranganBaru = dialogBinding.etKeteranganTransaksi.text.toString().trim()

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

                if (data.jenis == "Income") {
                    _arIncome[data.indexAsli].kategori = kategoriBaru
                    _arIncome[data.indexAsli].nominal = nominalBaru
                    _arIncome[data.indexAsli].tanggal = tanggalBaru
                    _arIncome[data.indexAsli].keterangan = keteranganBaru
                    simpanIncomeKeSP()
                } else {
                    _arExpense[data.indexAsli].kategori = kategoriBaru
                    _arExpense[data.indexAsli].nominal = nominalBaru
                    _arExpense[data.indexAsli].tanggal = tanggalBaru
                    _arExpense[data.indexAsli].keterangan = keteranganBaru
                    simpanExpenseKeSP()
                }

                gabungkanTransaksi()
                terapkanFilterCariSort()
                Toast.makeText(this, "Transaksi berhasil diubah", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}