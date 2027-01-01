package com.hakankuru.utep_android.core.qr

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Color
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

// Metni QR bitmap'ine çevirir. Yönetici ekranında dönen token burada gösterilir.
fun qrBitmap(text: String, sizePx: Int = 640): Bitmap {
    val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, sizePx, sizePx)
    val pixels = IntArray(sizePx * sizePx) { index ->
        if (matrix[index % sizePx, index / sizePx]) Color.BLACK else Color.WHITE
    }
    return Bitmap.createBitmap(pixels, sizePx, sizePx, Bitmap.Config.ARGB_8888)
}

// Google kod tarayıcısını açar; kamera izni gerektirmez. Okutulan QR metni onResult'a verilir.
fun scanQr(activity: Activity, onResult: (String) -> Unit, onFailure: () -> Unit) {
    val options = GmsBarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
        .build()
    GmsBarcodeScanning.getClient(activity, options)
        .startScan()
        .addOnSuccessListener { barcode ->
            val value = barcode.rawValue
            if (value.isNullOrBlank()) onFailure() else onResult(value)
        }
        .addOnCanceledListener { /* kullanıcı taramayı kapattı */ }
        .addOnFailureListener { onFailure() }
}
