package com.example.ecommerceapp

import android.app.Application
import com.cloudinary.android.MediaManager

class ECommerceApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Khởi tạo Cloudinary
        val config = mapOf(
            "cloud_name" to "drepqtpkn", // Thay bằng cloud_name của bạn
            "api_key" to "459126936733952",       // Thay bằng api_key của bạn
            "api_secret" to "ZtOmMjGI41VOQYmiIi24HrfLRNY"  // Thay bằng api_secret của bạn
        )
        MediaManager.init(this, config)
    }
}
