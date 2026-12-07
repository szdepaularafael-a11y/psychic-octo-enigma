package x.nexus
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.widget.*

val PURPLE = 0xFF8B35FF.toInt(); val RED = 0xFFFF294D.toInt(); val BLUE = 0xFF168BFF.toInt()
val BLACK = 0xFF08070D.toInt(); val WHITE = 0xFFF3F2FF.toInt()

fun Context.dp(v: Int) = (v * resources.displayMetrics.density).toInt()
fun Context.neon(radius: Int = 18) = GradientDrawable(GradientDrawable.Orientation.TL_BR,
  intArrayOf(0xFF190D2D.toInt(), BLACK)).apply { cornerRadius = dp(radius).toFloat(); setStroke(dp(2), PURPLE) }
fun LinearLayout.text(s: String, size: Float = 14f) = TextView(context).also {
  it.text = s; it.textSize = size; it.setTextColor(WHITE); it.setPadding(0, context.dp(8), 0, context.dp(4)); addView(it) }
fun LinearLayout.button(s: String, action: () -> Unit) = Button(context).also {
  it.text = s; it.setTextColor(WHITE); it.background = context.neon(); it.setOnClickListener { _ -> action() }
  addView(it, LinearLayout.LayoutParams(-1, -2).apply { topMargin = context.dp(8) }) }
fun LinearLayout.slider(name: String, max: Int, start: Int, done: () -> Unit = {}, change: (Int) -> Unit) {
  text(name)
  addView(SeekBar(context).apply {
    this.max = max; progress = start
    setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
      override fun onProgressChanged(s: SeekBar, p: Int, user: Boolean) { if (user) change(p) }
      override fun onStartTrackingTouch(s: SeekBar) {}
      override fun onStopTrackingTouch(s: SeekBar) = done()
    })
  }, LinearLayout.LayoutParams(-1, -2))
}
