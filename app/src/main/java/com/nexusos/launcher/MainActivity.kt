package com.nexusos.launcher

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var isGameMode = true
    private lateinit var gridContainer: GridLayout
    private lateinit var modeButton: Button
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
            setPadding(36, 28, 36, 28)
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 24)
        }

        val titleText = TextView(this).apply {
            text = "NEXUS OS  v1.0"
            textSize = 22f
            setTextColor(Color.parseColor("#00F0FF"))
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        statusText = TextView(this).apply {
            text = "● MODO GAME ATIVO"
            textSize = 14f
            setTextColor(Color.parseColor("#00FF88"))
            setPadding(0, 0, 24, 0)
        }

        modeButton = Button(this).apply {
            text = "ALTERNAR MODO"
            setTextColor(Color.BLACK)
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#00F0FF"))
                cornerRadius = 20f
            }
            setPadding(28, 12, 28, 12)
            setOnClickListener {
                isGameMode = !isGameMode
                updateModeUI()
            }
        }

        topBar.addView(titleText)
        topBar.addView(statusText)
        topBar.addView(modeButton)
        rootLayout.addView(topBar)

        val scrollView = ScrollView(this)
        gridContainer = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = true
        }
        scrollView.addView(gridContainer)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)
        updateModeUI()
    }

    private fun updateModeUI() {
        if (isGameMode) {
            statusText.text = "● MODO GAME ATIVO"
            statusText.setTextColor(Color.parseColor("#00FF88"))
        } else {
            statusText.text = "● MODO COMPLETO (APPS)"
            statusText.setTextColor(Color.parseColor("#FFB800"))
        }
        loadInstalledApps()
    }

    private fun loadInstalledApps() {
        gridContainer.removeAllViews()
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val allApps = pm.queryIntentActivities(intent, PackageManager.GET_META_DATA)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(pm).toString() }

        for (app in allApps) {
            val appName = app.loadLabel(pm).toString()
            val appIcon = app.loadIcon(pm)
            val pkgName = app.activityInfo.packageName

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(20, 20, 20, 20)
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#131B2E"))
                    cornerRadius = 24f
                    setStroke(2, Color.parseColor(if (isGameMode) "#00F0FF" else "#334155"))
                }
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(10, 10, 10, 10)
                }
                setOnClickListener {
                    val launchIntent = pm.getLaunchIntentForPackage(pkgName)
                    if (launchIntent != null) startActivity(launchIntent)
                }
            }

            val iconView = ImageView(this).apply {
                setImageDrawable(appIcon)
                layoutParams = LinearLayout.LayoutParams(96, 96)
            }

            val labelView = TextView(this).apply {
                text = appName
                textSize = 12f
                maxLines = 1
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setPadding(0, 10, 0, 0)
            }

            card.addView(iconView)
            card.addView(labelView)
            gridContainer.addView(card)
        }
    }
}
