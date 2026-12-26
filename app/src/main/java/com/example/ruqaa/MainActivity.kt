package com.example.ruqaa

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply {
            text = "لإضافة الويدجيت: اضغط مطولاً على الشاشة الرئيسية، ثم الأدوات (Widgets)، ثم تقويم الرقعة"
            textSize = 20f
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        })
    }
}
