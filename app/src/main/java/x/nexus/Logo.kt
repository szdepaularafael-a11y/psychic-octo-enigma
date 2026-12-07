package x.nexus
import android.content.Context
import android.graphics.*
import android.view.View

class Logo(context: Context) : View(context) {
  private val p = Paint(Paint.ANTI_ALIAS_FLAG)
  override fun onDraw(c: Canvas) {
    val x = width / 2f; val y = height / 2f; val r = height * .38f
    val sweep = SweepGradient(x, y, intArrayOf(BLUE, PURPLE, RED, BLUE), null)
    p.shader = sweep; p.style = Paint.Style.STROKE
    p.strokeWidth = r * .22f; p.alpha = 60; c.drawCircle(x, y, r, p)
    p.strokeWidth = r * .07f; p.alpha = 255; c.drawCircle(x, y, r, p)
    p.style = Paint.Style.FILL
    for (i in 0 until 6) {
      c.save(); c.rotate(i * 60f, x, y)
      c.drawPath(Path().apply { moveTo(x, y - r * .82f); lineTo(x + r * .68f, y - r * .42f)
        lineTo(x + r * .12f, y - r * .28f); close() }, p)
      c.restore()
    }
    p.shader = null; p.color = WHITE; p.textSize = r * .45f; p.textAlign = Paint.Align.CENTER
    p.typeface = Typeface.DEFAULT_BOLD; c.drawText("N", x, y + r * .16f, p)
  }
}
