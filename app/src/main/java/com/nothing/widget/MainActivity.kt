package com.nothing.widget

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView
import android.view.Gravity
import android.graphics.Color
import android.util.TypedValue

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Simple landing page for the Nothing Widget app
        val textView = TextView(this).apply {
            text = "Nothing Widget Installed\n\nAdd the widget from your home screen"
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
            typeface = resources.getFont(R.font.ndot)
            setBackgroundColor(Color.BLACK)
        }
        
        setContentView(textView)
    }
}
