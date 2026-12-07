package x.nexus
import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.provider.Settings
import android.view.*
import android.widget.*

class Orb : Service() {
  private lateinit var wm: WindowManager
  private var orb: View? = null
  private var tint: View? = null
  private var panel: View? = null
  private var color = PURPLE
  private var strength = 0
  private var dim = 0

  override fun onBind(i: Intent?) = null

  private fun params(w: Int, h: Int, extra: Int = 0) = WindowManager.LayoutParams(w, h,
    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or extra, PixelFormat.TRANSLUCENT)

  override fun onCreate() {
    super.onCreate()
    getSystemService(NotificationManager::class.java)
      .createNotificationChannel(NotificationChannel("orb", "Botão flutuante", NotificationManager.IMPORTANCE_LOW))
    startForeground(1, Notification.Builder(this, "orb").setSmallIcon(R.drawable.icon)
      .setContentTitle("Nexus Vision X ativo")
      .setContentIntent(PendingIntent.getActivity(this, 0, Intent(this, Main::class.java), PendingIntent.FLAG_IMMUTABLE)).build())
    if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
    wm = getSystemService(WindowManager::class.java)
    // Camada de cor: não recebe toques; alpha 0.8 respeita a regra do Android 12+
    tint = View(this).also {
      wm.addView(it, params(-1, -1, WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS).apply { alpha = 0.8f })
    }
    addOrb()
  }

  private fun addOrb() {
    val v = TextView(this).apply {
      text = "N"; textSize = 24f; gravity = Gravity.CENTER; setTextColor(WHITE)
      background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(BLUE, PURPLE, RED))
        .apply { shape = GradientDrawable.OVAL; setStroke(dp(2), WHITE) }
    }
    val p = params(dp(56), dp(56)).apply { gravity = Gravity.TOP or Gravity.START; x = dp(8); y = dp(160) }
    var downX = 0f; var downY = 0f; var startX = 0; var startY = 0; var moved = false
    v.setOnTouchListener { _, e ->
      when (e.action) {
        MotionEvent.ACTION_DOWN -> { downX = e.rawX; downY = e.rawY; startX = p.x; startY = p.y; moved = false }
        MotionEvent.ACTION_MOVE -> {
          val mx = (e.rawX - downX).toInt(); val my = (e.rawY - downY).toInt()
          if (Math.abs(mx) + Math.abs(my) > dp(8)) moved = true
          if (moved) { p.x = startX + mx; p.y = startY + my; wm.updateViewLayout(v, p) }
        }
        MotionEvent.ACTION_UP -> if (!moved) toggle()
      }
      true
    }
    orb = v; wm.addView(v, p)
  }

  private fun paint() {
    // mistura a cor escolhida com preto (escurecer)
    val a = strength / 100f * 0.35f; val d = dim / 100f * 0.7f
    val total = a + d * (1 - a)
    val f = if (total > 0) a / total else 0f
    fun ch(sh: Int) = (((color shr sh) and 255) * f).toInt()
    tint?.setBackgroundColor(android.graphics.Color.argb((total * 255).toInt(), ch(16), ch(8), ch(0)))
  }

  private fun toggle() {
    panel?.let { wm.removeView(it); panel = null; return }
    val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(12), dp(18), dp(18)); background = neon() }
    box.text("Central de controle", 20f)
    box.button("Tom roxo") { color = PURPLE; paint() }
    box.button("Tom vermelho") { color = RED; paint() }
    box.button("Tom azul") { color = BLUE; paint() }
    box.slider("Intensidade da cor", 100, strength) { strength = it; paint() }
    box.slider("Escurecer (modo noite)", 100, dim) { dim = it; paint() }
    box.slider("Brilho do sistema", 255, Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)) {
      if (Settings.System.canWrite(this)) {
        Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)
        Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, it.coerceAtLeast(5))
      } else Toast.makeText(this, "Permita o brilho no app. Isso desliga o brilho automático.", Toast.LENGTH_SHORT).show()
    }
    box.button("Recolher") { toggle() }
    box.button("Encerrar") { stopSelf() }
    val scroll = ScrollView(this).apply { addView(box) }
    panel = scroll; wm.addView(scroll, params(dp(300), -2))
  }

  override fun onDestroy() {
    listOfNotNull(panel, orb, tint).forEach { wm.removeView(it) }
    super.onDestroy()
  }
}
