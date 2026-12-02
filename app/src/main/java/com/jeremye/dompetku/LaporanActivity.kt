package com.jeremye.dompetku

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.jeremye.dompetku.databinding.ActivityLaporanBinding

class LaporanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLaporanBinding
    private var _arIncome = ArrayList<dcIncome>()
    private var _arExpense = ArrayList<dcExpense>()
    lateinit var sp: SharedPreferences

    private val daftarBulan = arrayOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLaporanBinding.inflate(layoutInflater)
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

        val adapterBulan = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            daftarBulan
        )
        binding.spBulanLaporan.adapter = adapterBulan

        bacaDataDariSP()

        binding.btnHitungLaporan.setOnClickListener {
            hitungLaporan()
        }
    }

    private fun bacaDataDariSP() {
        val gson = Gson()

        val isiIncome = sp.getString("spIncome", null)
        _arIncome = if (isiIncome != null) {
            val typeIncome = object : TypeToken<ArrayList<dcIncome>>() {}.type
            gson.fromJson(isiIncome, typeIncome)
        } else {
            ArrayList()
        }

        val isiExpense = sp.getString("spExpense", null)
        _arExpense = if (isiExpense != null) {
            val typeExpense = object : TypeToken<ArrayList<dcExpense>>() {}.type
            gson.fromJson(isiExpense, typeExpense)
        } else {
            ArrayList()
        }
    }

    private fun hitungLaporan() {
        val tahunInput = binding.etTahunLaporan.text.toString().trim()
        if (tahunInput.length != 4) {
            Toast.makeText(this, "Masukkan tahun 4 digit (contoh: 2026)", Toast.LENGTH_SHORT).show()
            return
        }

        val indexBulan = binding.spBulanLaporan.selectedItemPosition // 0 = Januari, 11 = Desember
        val bulanTarget = indexBulan + 1 // 1..12
        val namaBulan = daftarBulan[indexBulan]

        var totalIncome = 0L
        for (item in _arIncome) {
            if (cocokBulanDanTahun(item.tanggal, bulanTarget, tahunInput)) {
                totalIncome += item.nominal
            }
        }

        var totalExpense = 0L
        for (item in _arExpense) {
            if (cocokBulanDanTahun(item.tanggal, bulanTarget, tahunInput)) {
                totalExpense += item.nominal
            }
        }

        val selisih = totalIncome - totalExpense

        binding.tvPeriodeLaporan.text = "Periode: $namaBulan $tahunInput"
        binding.tvLaporanIncome.text = "Rp $totalIncome"
        binding.tvLaporanExpense.text = "Rp $totalExpense"
        binding.tvLaporanSelisih.text = "Rp $selisih"
    }

    private fun cocokBulanDanTahun(tanggal: String, bulanTarget: Int, tahunTarget: String): Boolean {
        // Format tanggal: dd/MM/yyyy (contoh: 25/11/2026 atau 5/11/2026)
        val bagian = tanggal.split("/")
        if (bagian.size != 3) return false

        val bulanData = bagian[1].toIntOrNull() ?: return false
        val tahunData = bagian[2].trim()

        return bulanData == bulanTarget && tahunData == tahunTarget
    }
}