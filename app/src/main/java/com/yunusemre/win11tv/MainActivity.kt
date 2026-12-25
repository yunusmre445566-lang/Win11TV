package com.yunusemre.win11tv

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    private lateinit var tvDpad: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvDpad = findViewById(R.id.tvDpad)
        val bootOverlay = findViewById<View>(R.id.bootOverlay)
        Handler(Looper.getMainLooper()).postDelayed({
            bootOverlay.visibility = View.GONE
        }, 1800)

        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val apps = packageManager.queryIntentActivities(mainIntent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }

        val rv = findViewById<RecyclerView>(R.id.rvApps)
        rv.layoutManager = GridLayoutManager(this, 5)
        rv.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_app_tile, parent, false)
                return object : RecyclerView.ViewHolder(view) {}
            }

            override fun getItemCount(): Int = apps.size

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val info = apps[position]
                holder.itemView.findViewById<ImageView>(R.id.ivIcon)
                    .setImageDrawable(info.loadIcon(packageManager))
                holder.itemView.findViewById<TextView>(R.id.tvName).text =
                    info.loadLabel(packageManager)
                holder.itemView.setOnClickListener {
                    packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)
                        ?.let { startActivity(it) }
                }
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            tvDpad.text = when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_UP -> "D-Pad: ↑"
                KeyEvent.KEYCODE_DPAD_DOWN -> "D-Pad: ↓"
                KeyEvent.KEYCODE_DPAD_LEFT -> "D-Pad: ←"
                KeyEvent.KEYCODE_DPAD_RIGHT -> "D-Pad: →"
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> "D-Pad: OK"
                else -> tvDpad.text
            }
        }
        return super.dispatchKeyEvent(event)
    }
}