package upv_dap.sep_dic_25.itiid_76129.piu3.roque_martinez;

import android.graphics.Color
import android.graphics.Typeface
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.ComponentActivity

class animacionrecreada : ComponentActivity(), FourierRenderer.AnimationCallback {

    private lateinit var glView: GLSurfaceView
    private lateinit var textFormula: TextView
    private lateinit var textLabel: TextView
    private val renderer = FourierRenderer()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // No AppCompat action bar when using ComponentActivity; ensure theme hides it if needed

        // 1. Contenedor Principal (Capas)
        val root = FrameLayout(this)

        // 2. Capa de Fondo (OpenGL)
        glView = GLSurfaceView(this)
        glView.setEGLContextClientVersion(2)
        renderer.callback = this // Conectar comunicación
        glView.setRenderer(renderer)
        glView.renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        root.addView(glView)

        // 3. Capa de UI (Textos)

        // A) FÓRMULA SUPERIOR
        textFormula = TextView(this).apply {
            textSize = 24f
            setTextColor(Color.BLACK)
            typeface = Typeface.SERIF // Estilo matemático
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                topMargin = 100
            }
            text = "∫ f(x) e⁻²πixξ dx"
            visibility = View.INVISIBLE // Oculto al inicio
        }
        root.addView(textFormula)

        // B) ETIQUETA INFERIOR (f(x), etc)
        textLabel = TextView(this).apply {
            textSize = 30f
            setTextColor(Color.RED) // Color inicial
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                bottomMargin = 150
            }
            text = "f(x)"
        }
        root.addView(textLabel)

        setContentView(root)
    }

    // --- Callback desde el Renderer (Hilo GL -> Hilo UI) ---
    override fun onSegmentChanged(segmentIndex: Int) {
        runOnUiThread {
            updateTexts(segmentIndex)
        }
    }

    private fun updateTexts(seg: Int) {
        // Lógica de qué mostrar en cada segmento
        when (seg) {
            1 -> { // 2D Inicio
                textFormula.visibility = View.INVISIBLE
                textLabel.text = "f(x)"
                textLabel.setTextColor(Color.parseColor("#E51919")) // Rojo
                textLabel.visibility = View.VISIBLE
                textLabel.animate().alpha(1f).setDuration(300).start()
            }
            2 -> { // Transición a 3D
                textLabel.animate().alpha(0f).setDuration(500).start() // Ocultar etiqueta al girar
            }
            3, 4 -> { // Fourier Forward
                textFormula.text = "∫ f(x) e⁻²πixξ dx"
                textFormula.visibility = View.VISIBLE
                textFormula.animate().alpha(1f).start()

                // En 3D las etiquetas flotantes son complejas, mejor limpiar la vista
                textLabel.visibility = View.INVISIBLE
            }
            5 -> { // Transición a Lateral
                textFormula.animate().alpha(0f).start()
            }
            6 -> { // Resultado 2D (Sinc)
                textFormula.visibility = View.INVISIBLE
                textLabel.text = "F(ξ)" // Dominio Frecuencia
                textLabel.setTextColor(Color.parseColor("#1966FF")) // Azul
                textLabel.visibility = View.VISIBLE
                textLabel.alpha = 0f
                textLabel.animate().alpha(1f).setDuration(300).start()
            }
            7, 8 -> { // Inversa
                textLabel.animate().alpha(0f).setDuration(300).start()
                textFormula.text = "∫ F(ξ) e²πixξ dξ" // Fórmula Inversa
                textFormula.visibility = View.VISIBLE
                textFormula.animate().alpha(1f).start()
            }
            9 -> { // Final 2D
                textFormula.animate().alpha(0f).start()
                textLabel.text = "f̂(ξ)" // F gorrito (reconstruida)
                textLabel.setTextColor(Color.parseColor("#1966FF"))
                textLabel.visibility = View.VISIBLE
                textLabel.animate().alpha(1f).setDuration(500).start()
            }
        }
    }

    override fun onPause() { super.onPause(); glView.onPause() }
    override fun onResume() { super.onResume(); glView.onResume() }
}