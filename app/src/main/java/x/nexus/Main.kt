package x.nexus
import android.app.Activity
import android.content.Intent
import android.graphics.*
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.widget.*

class Main : Activity() {
  private lateinit var engine: Engine
  private lateinit var controls: LinearLayout
  private val prefs by lazy { getSharedPreferences("lab", MODE_PRIVATE) }

  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(36), dp(18), dp(36)) }
    root.addView(Logo(this), LinearLayout.LayoutParams(-1, dp(150)))
    root.text("Nexus Vision X", 28f).gravity = android.view.Gravity.CENTER
    root.button("Ativar botão flutuante") { startOrb() }
    root.button("Parar botão flutuante") { stopService(Intent(this, Orb::class.java)) }
    root.button("Permitir controle de brilho") {
      startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:$packageName"))) }
    root.text("Estúdio de cinema", 20f)
    engine = Engine(this) { Toast.makeText(this, "Falha no shader: $it", Toast.LENGTH_LONG).show() }
    CONTROLS.indices.forEach { engine.values[it] = prefs.getInt("v$it", PRESETS["Natural"]!![it]).toFloat() }
    root.addView(engine, LinearLayout.LayoutParams(-1, dp(260)))
    engine.load(demo())
    root.slider("Antes e depois", 100, 50) { engine.split = it / 100f; engine.requestRender() }
    root.button("Escolher foto") {
      startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), 1) }
    val row = LinearLayout(this)
    PRESETS.forEach { (name, v) ->
      row.addView(Button(this).apply { text = name; setTextColor(WHITE); background = neon()
        setOnClickListener { v.forEachIndexed { i, n -> set(i, n) }; showControls() } })
    }
    root.addView(HorizontalScrollView(this).apply { addView(row) })
    controls = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    root.addView(controls); showControls()
    setContentView(ScrollView(this).apply { setBackgroundColor(BLACK); addView(root) })
  }

  private fun set(i: Int, n: Int) {
    engine.values[i] = n.toFloat(); prefs.edit().putInt("v$i", n).apply(); engine.requestRender()
  }

  private fun showControls() {
    controls.removeAllViews()
    CONTROLS.forEachIndexed { i, (name, max) -> controls.slider(name, max, engine.values[i].toInt()) { set(i, it) } }
  }

  // imagem de teste gerada no próprio app
  private fun demo(): Bitmap {
    val b = Bitmap.createBitmap(960, 540, Bitmap.Config.ARGB_8888); val c = Canvas(b); val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.shader = LinearGradient(0f, 0f, 0f, 540f, intArrayOf(0xFF14234F.toInt(), 0xFF8A4A9E.toInt(), 0xFFE08A6A.toInt()), null, Shader.TileMode.CLAMP)
    c.drawPaint(p); p.shader = null
    p.color = 0xFFFFD27A.toInt(); c.drawCircle(700f, 300f, 80f, p)
    for (i in 0..15) {
      val x = i * 62f; val top = 260f + (i * 73 % 170)
      p.color = 0xFF171429.toInt(); c.drawRect(x, top, x + 52, 540f, p)
      p.color = if (i % 2 == 0) 0xFF4FA8D8.toInt() else 0xFFD85A6E.toInt()
      for (y in 0..6) c.drawRect(x + 10, top + 14 + y * 30, x + 22, top + 24 + y * 30, p)
    }
    return b
  }

  private fun startOrb() {
    if (!Settings.canDrawOverlays(this)) {
      startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
      return
    }
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 2)
    startForegroundService(Intent(this, Orb::class.java))
  }

  override fun onActivityResult(req: Int, res: Int, data: Intent?) {
    val uri = data?.data ?: return
    try {
      val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o) }
      var s = 1
      while (maxOf(o.outWidth, o.outHeight) / s > 1280) s *= 2
      contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = s })
      }?.let { engine.load(it) }
    } catch (e: Exception) { Toast.makeText(this, "Não consegui abrir a foto", Toast.LENGTH_LONG).show() }
  }

  override fun onPause() { super.onPause(); engine.onPause() }
  override fun onResume() { super.onResume(); engine.onResume() }
}
