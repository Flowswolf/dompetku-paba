package com.jeremye.dompetku

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.jeremye.dompetku.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var _arIncome = ArrayList<dcIncome>()
    private var _arExpense = ArrayList<dcExpense>()
    private var _arTransaksiTerbaru = ArrayList<dcTransaksi>()
    private lateinit var adapterTransaksi: AdapterTransaksi
    lateinit var sp: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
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

        binding.rvTransaksiTerbaru.layoutManager = LinearLayoutManager(this)
        adapterTransaksi = AdapterTransaksi(_arTransaksiTerbaru, false)
        binding.rvTransaksiTerbaru.adapter = adapterTransaksi

        binding.btnMenuKategori.setOnClickListener {
            startActivity(Intent(this, KategoriActivity::class.java))
        }

        binding.btnMenuIncome.setOnClickListener {
            startActivity(Intent(this, IncomeActivity::class.java))
        }

        binding.btnMenuExpense.setOnClickListener {
            startActivity(Intent(this, ExpenseActivity::class.java))
        }

        binding.btnMenuTransaksi.setOnClickListener {
            startActivity(Intent(this, TransaksiActivity::class.java))
        }

        binding.btnMenuSaldo.setOnClickListener {
            startActivity(Intent(this, SaldoActivity::class.java))
        }

        binding.btnMenuLaporan.setOnClickListener {
            startActivity(Intent(this, LaporanActivity::class.java))
        }

        binding.tvLihatSemua.setOnClickListener {
            startActivity(Intent(this, TransaksiActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        muatRingkasanDashboard()
    }

    private fun muatRingkasanDashboard() {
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

        var totalIncome = 0L
        for (item in _arIncome) {
            totalIncome += item.nominal
        }

        var totalExpense = 0L
        for (item in _arExpense) {
            totalExpense += item.nominal
        }

        val saldo = totalIncome - totalExpense

        binding.tvDashboardSaldo.text = "Rp $saldo"
        binding.tvDashboardIncome.text = "Rp $totalIncome"
        binding.tvDashboardExpense.text = "Rp $totalExpense"

        val semuaTransaksi = ArrayList<dcTransaksi>()
        for (i in _arIncome.indices) {
            val item = _arIncome[i]
            semuaTransaksi.add(
                dcTransaksi("Income", item.kategori, item.nominal, item.tanggal, item.keterangan, i)
            )
        }
        for (i in _arExpense.indices) {
            val item = _arExpense[i]
            semuaTransaksi.add(
                dcTransaksi("Expense", item.kategori, item.nominal, item.tanggal, item.keterangan, i)
            )
        }

        semuaTransaksi.reverse()

        _arTransaksiTerbaru.clear()
        val batas = if (semuaTransaksi.size > 5) 5 else semuaTransaksi.size
        for (i in 0 until batas) {
            _arTransaksiTerbaru.add(semuaTransaksi[i])
        }

        if (_arTransaksiTerbaru.isEmpty()) {
            binding.tvKosongDashboard.visibility = View.VISIBLE
            binding.rvTransaksiTerbaru.visibility = View.GONE
        } else {
            binding.tvKosongDashboard.visibility = View.GONE
            binding.rvTransaksiTerbaru.visibility = View.VISIBLE
        }

        adapterTransaksi.notifyDataSetChanged()
    }
}