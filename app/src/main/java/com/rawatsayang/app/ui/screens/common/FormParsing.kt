package com.rawatsayang.app.ui.screens.common

//Pemisah desimal (ada yang pake titik ada yang pake koma)
fun String.toDecimalOrNull(): Double? = trim().replace(',', '.').toDoubleOrNull()
