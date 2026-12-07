package x.nexus
import android.content.Context
import android.graphics.Bitmap
import android.opengl.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

private const val VS = """
attribute vec2 a; varying vec2 uv;
void main(){ uv = vec2(a.x*.5+.5, .5-a.y*.5); gl_Position = vec4(a,0.,1.); }"""

private const val FS = """
precision mediump float;
varying vec2 uv; uniform sampler2D tex; uniform vec2 px; uniform float split; uniform float p[9];
void main(){
  vec3 o = texture2D(tex,uv).rgb;
  vec2 ab = (uv-.5)*p[8]*.00025;
  vec3 c = vec3(texture2D(tex,uv+ab).r, o.g, texture2D(tex,uv-ab).b);
  vec3 blur = (texture2D(tex,uv+vec2(px.x,0.)).rgb + texture2D(tex,uv-vec2(px.x,0.)).rgb
             + texture2D(tex,uv+vec2(0.,px.y)).rgb + texture2D(tex,uv-vec2(0.,px.y)).rgb)*.25;
  c += (o-blur)*p[4]*.025;
  float l = dot(c, vec3(.2126,.7152,.0722));
  c = mix(vec3(l), c, p[0]/40.);
  c = (c-.5)*(p[1]/50.) + .5 + (p[2]-50.)/150.;
  c += vec3(1.,0.,-1.)*(p[3]-50.)/400.;
  c *= 1. - p[5]/100.*smoothstep(.25,.75,distance(uv,vec2(.5)));
  c += (fract(sin(dot(uv,vec2(12.9898,78.233)))*43758.5453)-.5)*p[6]/400.;
  c *= 1. - p[7]/250.*step(.5, fract(gl_FragCoord.y/4.));
  vec3 r = uv.x < split ? o : clamp(c,0.,1.);
  if (split > 0. && abs(uv.x-split) < .003) r = vec3(1.);
  gl_FragColor = vec4(r,1.);
}"""

class Engine(context: Context, private val failed: (String) -> Unit) : GLSurfaceView(context), GLSurfaceView.Renderer {
  val values = FloatArray(9)
  @Volatile var split = 0.5f
  @Volatile private var image: Bitmap? = null
  @Volatile private var dirty = false
  private var program = 0; private var texture = 0; private var vw = 1; private var vh = 1
  private val quad = ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder()).asFloatBuffer()
    .apply { put(floatArrayOf(-1f,-1f, 1f,-1f, -1f,1f, 1f,1f)); position(0) }

  init { setEGLContextClientVersion(2); setRenderer(this); renderMode = RENDERMODE_WHEN_DIRTY }
  fun load(b: Bitmap) { image = b; dirty = true; requestRender() }

  private fun shader(type: Int, code: String): Int {
    val s = GLES20.glCreateShader(type)
    GLES20.glShaderSource(s, code); GLES20.glCompileShader(s)
    val ok = IntArray(1); GLES20.glGetShaderiv(s, GLES20.GL_COMPILE_STATUS, ok, 0)
    if (ok[0] == 0) { val log = GLES20.glGetShaderInfoLog(s); post { failed(log) } }
    return s
  }

  override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
    program = GLES20.glCreateProgram()
    GLES20.glAttachShader(program, shader(GLES20.GL_VERTEX_SHADER, VS))
    GLES20.glAttachShader(program, shader(GLES20.GL_FRAGMENT_SHADER, FS))
    GLES20.glLinkProgram(program)
    val t = IntArray(1); GLES20.glGenTextures(1, t, 0); texture = t[0]
    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture)
    for (f in intArrayOf(GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_TEXTURE_MAG_FILTER))
      GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, f, GLES20.GL_LINEAR)
    for (w in intArrayOf(GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_TEXTURE_WRAP_T))
      GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, w, GLES20.GL_CLAMP_TO_EDGE)
    dirty = true
  }

  override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) { vw = width; vh = height }

  override fun onDrawFrame(gl: GL10?) {
    GLES20.glViewport(0, 0, vw, vh); GLES20.glClearColor(.03f, .027f, .05f, 1f)
    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
    val b = image ?: return
    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture)
    if (dirty) { GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, b, 0); dirty = false }
    val scale = minOf(vw.toFloat() / b.width, vh.toFloat() / b.height)
    val w = (b.width * scale).toInt(); val h = (b.height * scale).toInt()
    GLES20.glViewport((vw - w) / 2, (vh - h) / 2, w, h)
    GLES20.glUseProgram(program)
    fun u(n: String) = GLES20.glGetUniformLocation(program, n)
    GLES20.glUniform2f(u("px"), 1f / b.width, 1f / b.height)
    GLES20.glUniform1f(u("split"), split)
    GLES20.glUniform1fv(u("p"), 9, values, 0)
    val a = GLES20.glGetAttribLocation(program, "a")
    GLES20.glEnableVertexAttribArray(a)
    GLES20.glVertexAttribPointer(a, 2, GLES20.GL_FLOAT, false, 0, quad)
    GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
  }
}
