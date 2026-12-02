package com.jeremye.dompetku

import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.jeremye.dompetku.databinding.ActivitySaldoBinding

class SaldoActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySaldoBinding
    private var _arIncome = ArrayList<dcIncome>()
    private var _arExpense = ArrayList<dcExpense>()
    lateinit var sp: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivitySaldoBinding.inflate(layoutInflater)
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
    }

    override fun onResume() {
        super.onResume()
        hitungDanTampilkanSaldo()
    }

    private fun hitungDanTampilkanSaldo() {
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

        binding.tvTotalSaldo.text = "Rp $saldo"
        binding.tvTotalIncomeSaldo.text = "Rp $totalIncome"
        binding.tvTotalExpenseSaldo.text = "Rp $totalExpense"
    }
}