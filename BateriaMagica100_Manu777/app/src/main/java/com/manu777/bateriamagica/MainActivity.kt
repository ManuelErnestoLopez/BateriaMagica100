package com.manu777.bateriamagica

import android.app.Activity
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.graphics.Typeface
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.os.Handler
import android.os.Looper

class MainActivity : Activity() {
    private lateinit var realValue: TextView
    private lateinit var magicValue: TextView
    private lateinit var status: TextView
    private val handler = Handler(Looper.getMainLooper())

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(13, 8, 27)
        window.navigationBarColor = Color.rgb(13, 8, 27)
        window.decorView.systemUiVisibility = 0

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(28), dp(24), dp(24))
            setBackgroundColor(Color.rgb(13, 8, 27))
        }

        fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
            TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                gravity = Gravity.CENTER
                if (bold) typeface = Typeface.DEFAULT_BOLD
            }

        root.addView(text("⚡ MANU777 ⚡", 17f, Color.rgb(190, 145, 255), true))
        root.addView(text("BATERÍA MÁGICA", 27f, Color.WHITE, true).apply {
            setPadding(0, dp(12), 0, dp(6))
        })
        root.addView(text("Tu energía, tu magia", 14f, Color.rgb(190, 180, 210)))

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(20), dp(18), dp(20))
            setBackgroundColor(Color.rgb(35, 22, 58))
        }
        card.addView(text("BATERÍA REAL DEL TELÉFONO", 13f, Color.rgb(205, 185, 235), true))
        realValue = text("--%", 48f, Color.WHITE, true)
        card.addView(realValue)
        status = text("Consultando batería…", 13f, Color.rgb(190, 180, 210))
        card.addView(status)
        root.addView(card, LinearLayout.LayoutParams(-1, dp(160)).apply {
            topMargin = dp(26)
        })

        val magicCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(18), dp(18), dp(18))
            setBackgroundColor(Color.rgb(48, 24, 78))
        }
        magicCard.addView(text("INDICADOR MÁGICO (SIMULADO)", 13f, Color.rgb(220, 190, 255), true))
        magicValue = text("0%", 42f, Color.rgb(210, 170, 255), true)
        magicCard.addView(magicValue)
        root.addView(magicCard, LinearLayout.LayoutParams(-1, dp(130)).apply {
            topMargin = dp(18)
        })

        val magicButton = Button(this).apply {
            text = "⚡  CARGAR AL 100%  ⚡"
            textSize = 17f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(119, 48, 190))
            setOnClickListener {
                isEnabled = false
                text = "✨ ACTIVANDO MAGIA…"
                handler.postDelayed({
                    magicValue.text = "100%"
                    status.text = "¡Magia activada! La batería real no cambió."
                    Toast.makeText(this@MainActivity, "¡Indicador mágico al 100%! ⚡", Toast.LENGTH_SHORT).show()
                    isEnabled = true
                    text = "⚡  CARGAR AL 100%  ⚡"
                }, 1000)
            }
        }
        root.addView(magicButton, LinearLayout.LayoutParams(-1, dp(58)).apply {
            topMargin = dp(22)
        })

        val refresh = Button(this).apply {
            text = "↻  REVISAR BATERÍA REAL"
            setOnClickListener { updateRealBattery() }
        }
        root.addView(refresh, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(8) })

        root.addView(text(
            "CONSEJO PARA CORTES DE LUZ\nActivá el Ahorro de batería de Android, bajá el brillo y cerrá apps que no uses. Para ahorrar datos, buscá “Ahorro de datos” en Ajustes > Conexiones > Uso de datos.\n\nEsta app no puede cambiar la carga real ni activar ajustes del sistema por sí sola.",
            13f, Color.rgb(205, 195, 220)
        ).apply { setPadding(0, dp(22), 0, 0) })

        setContentView(root)
        updateRealBattery()
    }

    private fun updateRealBattery() {
        val intent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        if (intent == null) {
            realValue.text = "No disponible"
            status.text = "Android no informó el nivel de batería."
            return
        }
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val percent = if (level >= 0 && scale > 0) (level * 100 / scale) else -1
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0
        if (percent >= 0) {
            realValue.text = "$percent%"
            status.text = if (plugged) "Conectado al cargador" else "No está cargando"
        } else {
            realValue.text = "--%"
            status.text = "No se pudo leer el nivel real."
        }
    }
}
