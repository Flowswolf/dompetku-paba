package com.jeremye.dompetku

data class dcTransaksi(
    var jenis: String,       // "Income" atau "Expense"
    var kategori: String,
    var nominal: Long,
    var tanggal: String,     // Format: dd/MM/yyyy
    var keterangan: String,
    var indexAsli: Int       // Posisi data di _arIncome atau _arExpense
)