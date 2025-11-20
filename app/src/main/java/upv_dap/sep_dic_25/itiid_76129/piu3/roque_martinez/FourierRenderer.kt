package upv_dap.sep_dic_25.itiid_76129.piu3.roque_martinez;

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.SystemClock
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.*

class FourierRenderer : GLSurfaceView.Renderer {

    // --- INTERFAZ DE COMUNICACIÓN ---
    interface AnimationCallback {
        fun onSegmentChanged(segmentIndex: Int)
    }
    var callback: AnimationCallback? = null
    private var lastReportedSegment = -1

    // Matrices
    private val vPMatrix = FloatArray(16)
    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)

    // Shaders
    private val vertexShaderCode =
        "uniform mat4 uMVPMatrix;" +
                "attribute vec4 vPosition;" +
                "void main() {" +
                "  gl_Position = uMVPMatrix * vPosition;" +
                "}"

    private val fragmentShaderCode =
        "precision mediump float;" +
                "uniform vec4 vColor;" +
                "void main() {" +
                "  gl_FragColor = vColor;" +
                "}"

    private var mProgram: Int = 0

    // Colores
    private val colorRed = floatArrayOf(0.9f, 0.1f, 0.1f, 1.0f)
    private val colorBlueSolid = floatArrayOf(0.1f, 0.4f, 1.0f, 1.0f)
    private val colorBlueTrans = floatArrayOf(0.2f, 0.6f, 1.0f, 0.2f)
    private val colorGrey = floatArrayOf(0.7f, 0.7f, 0.7f, 1.0f)

    // Tiempos
    private var startTime = SystemClock.uptimeMillis()

    // Cronograma
    private val TIME_SEG1 = 2000L
    private val TIME_SEG2 = 4500L
    private val TIME_SEG4 = 12000L
    private val TIME_SEG5 = 15000L
    private val TIME_SEG7 = 18000L
    private val TIME_SEG8 = 26000L
    private val TIME_SEG9 = 28500L
    private val TIME_FINAL_RETURN = 31000L

    override fun onSurfaceCreated(unused: GL10, config: EGLConfig) {
        GLES20.glClearColor(1.0f, 1.0f, 1.0f, 1.0f)
        val vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
        val fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)
        mProgram = GLES20.glCreateProgram().apply {
            GLES20.glAttachShader(this, vertexShader)
            GLES20.glAttachShader(this, fragmentShader)
            GLES20.glLinkProgram(this)
        }
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
    }

    override fun onSurfaceChanged(unused: GL10, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio: Float = width.toFloat() / height.toFloat()
        Matrix.frustumM(projectionMatrix, 0, -ratio, ratio, -1f, 1f, 2.5f, 100f)
    }

    override fun onDrawFrame(unused: GL10) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(mProgram)

        val currentTime = SystemClock.uptimeMillis() - startTime
        val totalCycle = TIME_FINAL_RETURN + 1000
        val time = currentTime % totalCycle

        // --- VARIABLES DE CÁMARA ---
        var eyeX = 0f; var eyeY = 0f; var eyeZ = 7f
        var centerX = 0f; var centerZ = -2f

        // --- VARIABLES DE ESTADO ---
        var currentSegIndex = 1 // Para el callback de texto
        var waveProgress = 0f
        var resultDrawLimit = 0f
        var showResultOnWall = false
        var isInverse = false
        var showInputFront = true
        var drawPrismBox = false

        // --- LÓGICA DE ANIMACIÓN ---

        if (time < TIME_SEG1) {
            // SEG 1: 2D
            currentSegIndex = 1
            eyeX = 0f; eyeY = 0f; eyeZ = 7f; centerZ = 0f
            showInputFront = true
        }
        else if (time < TIME_SEG2) {
            // SEG 2: Transición 3D
            currentSegIndex = 2
            val progress = (time - TIME_SEG1) / (TIME_SEG2 - TIME_SEG1).toFloat()
            eyeX = 5f * progress
            eyeY = 3.5f * progress
            eyeZ = 7f + (1f * progress)
            centerZ = -2f * progress
            drawPrismBox = true
        }
        else if (time < TIME_SEG4) {
            // SEG 3 & 4: Forward
            currentSegIndex = 4 // Engloba 3 y 4
            eyeX = 5f; eyeY = 3.5f; eyeZ = 8f
            centerZ = -2f
            drawPrismBox = true

            val dur = (TIME_SEG4 - TIME_SEG2).toFloat()
            val p = (time - TIME_SEG2) / dur
            waveProgress = p
            resultDrawLimit = p
            showResultOnWall = true
        }
        else if (time < TIME_SEG5) {
            // SEG 5: Zoom Lateral
            currentSegIndex = 5
            val progress = (time - TIME_SEG4) / (TIME_SEG5 - TIME_SEG4).toFloat()
            eyeX = 5f + (5f * progress)
            eyeY = 3.5f * (1 - progress)
            eyeZ = 8f * (1 - progress) - (2f * progress)
            centerX = 0f + (2f * progress)
            centerZ = -2f

            showResultOnWall = true
            waveProgress = 0f
            resultDrawLimit = 1.0f
            showInputFront = (1f - progress) > 0.5f
            drawPrismBox = true
        }
        else if (time < TIME_SEG7) {
            // SEG 6: Resultado 2D Lateral
            currentSegIndex = 6
            eyeX = 10f; eyeY = 0f; eyeZ = -2f
            centerX = 2f; centerZ = -2f
            showResultOnWall = true
            resultDrawLimit = 1.0f
            showInputFront = false
            drawPrismBox = false
        }
        else if (time < TIME_SEG8) {
            // SEG 7 & 8: Inversa
            currentSegIndex = 8
            val progress = (time - TIME_SEG7) / (TIME_SEG8 - TIME_SEG7).toFloat()
            eyeX = 10f - (5f * progress)
            eyeY = 3.5f * progress
            eyeZ = -2f + (10f * progress)
            centerX = 2f - (2f * progress)
            centerZ = -2f
            isInverse = true
            showInputFront = true
            waveProgress = progress
            resultDrawLimit = progress
            drawPrismBox = true
            showResultOnWall = true
        }
        else if (time < TIME_SEG9) {
            // SEG 9: Final Inversa
            currentSegIndex = 9 // Espera antes del return
            eyeX = 5f; eyeY = 3.5f; eyeZ = 8f
            centerZ = -2f
            isInverse = true
            waveProgress = 1f
            resultDrawLimit = 1f
            drawPrismBox = true
            showResultOnWall = true
        }
        else {
            // FINAL: RETURN TO START
            currentSegIndex = 1 // Volvemos al estado de etiqueta inicial
            val prevTime = TIME_SEG9
            val prevEyeX = 5f; val prevEyeY = 3.5f; val prevEyeZ = 8f
            val prevCenterX = 0f; val prevCenterZ = -2f

            val startEyeX = 0f; val startEyeY = 0f; val startEyeZ = 7f
            val startCenterX = 0f; val startCenterZ = 0f

            val progress = (time - prevTime) / (TIME_FINAL_RETURN - prevTime).toFloat()

            eyeX = prevEyeX * (1 - progress) + startEyeX * progress
            eyeY = prevEyeY * (1 - progress) + startEyeY * progress
            eyeZ = prevEyeZ * (1 - progress) + startEyeZ * progress
            centerX = prevCenterX * (1 - progress) + startCenterX * progress
            centerZ = prevCenterZ * (1 - progress) + startCenterZ * progress

            drawPrismBox = (1 - progress) > 0.5f
            showResultOnWall = (1 - progress) > 0.5f
            isInverse = false
            waveProgress = 0f
            resultDrawLimit = 0f
            showInputFront = true
        }

        // --- NOTIFICAR CAMBIO DE TEXTOS ---
        if (currentSegIndex != lastReportedSegment) {
            lastReportedSegment = currentSegIndex
            callback?.onSegmentChanged(currentSegIndex)
        }

        // Configurar Matriz VP
        Matrix.setLookAtM(viewMatrix, 0, eyeX, eyeY, eyeZ, centerX, 0f, centerZ, 0f, 1f, 0f)
        val vpMatrix = FloatArray(16)
        Matrix.multiplyMM(vpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)

        // --- DIBUJO ---

        if (drawPrismBox) drawPrismFrame(vpMatrix)

        if (showInputFront) {
            val type = if (isInverse) ShapeType.SINC else ShapeType.RECT
            drawShape(vpMatrix, type, colorRed, filled = false)
        }

        if (waveProgress > 0 && waveProgress < 1f) {
            val numLayers = 50
            val startZ = -4f
            val currentZLimit = startZ + (abs(startZ) * waveProgress)
            for (i in 0 until numLayers) {
                val ratio = i.toFloat() / numLayers
                val zPos = startZ + (abs(startZ) * ratio)
                if (zPos > currentZLimit) break
                val layerMatrix = vpMatrix.clone()
                Matrix.translateM(layerMatrix, 0, 0f, 0f, zPos)
                val type = if (isInverse) ShapeType.SINC_WAVE else ShapeType.RECT_WAVE
                val freq = 1f + abs(zPos)
                drawShape(layerMatrix, type, colorBlueTrans, filled = true, freq = freq)
            }
        }

        if (showResultOnWall) {
            val wallMatrix = vpMatrix.clone()
            Matrix.translateM(wallMatrix, 0, 2.0f, 0f, 0f)
            Matrix.rotateM(wallMatrix, 0, -90f, 0f, 1f, 0f)
            Matrix.translateM(wallMatrix, 0, -2.0f, 0f, 0f)
            val resultType = if (isInverse) ShapeType.RECT_RESULT else ShapeType.SINC_RESULT
            drawShape(wallMatrix, resultType, colorBlueSolid, filled = false, drawLimit = resultDrawLimit)
        }
    }

    // --- GEOMETRÍA Y UTILS ---

    enum class ShapeType { RECT, SINC, RECT_WAVE, SINC_WAVE, SINC_RESULT, RECT_RESULT }

    private fun drawShape(mvpMatrix: FloatArray, type: ShapeType, color: FloatArray, filled: Boolean, freq: Float = 1f, drawLimit: Float = 1.0f) {
        val handle = GLES20.glGetUniformLocation(mProgram, "uMVPMatrix")
        GLES20.glUniformMatrix4fv(handle, 1, false, mvpMatrix, 0)
        val cHandle = GLES20.glGetUniformLocation(mProgram, "vColor")
        GLES20.glUniform4fv(cHandle, 1, color, 0)

        val points = ArrayList<Float>()
        val resolution = 150
        val width = 4f
        val limitIndex = (resolution * drawLimit).toInt()

        for (i in 0..resolution) {
            if (drawLimit < 1.0f && i > limitIndex) break
            val t = i.toFloat() / resolution
            val x = -2f + (width * t)
            var y = 0f
            when (type) {
                ShapeType.RECT -> y = if (abs(x) < 0.5f) 1f else 0f
                ShapeType.SINC -> y = sinc(x * 5f)
                ShapeType.RECT_WAVE -> {
                    val env = if (abs(x) < 0.5f) 1f else 0f
                    y = env * cos(x * 10f * freq).toFloat()
                }
                ShapeType.SINC_WAVE -> {
                    val env = sinc(x * 5f)
                    y = env * cos(x * 10f * freq).toFloat()
                }
                ShapeType.SINC_RESULT -> {
                    val valForSinc = (x) * 5f
                    y = sinc(valForSinc)
                }
                ShapeType.RECT_RESULT -> { y = if (abs(x) < 0.5f) 1f else 0f }
            }
            if (filled) {
                points.add(x); points.add(y); points.add(0f)
                points.add(x); points.add(0f); points.add(0f)
            } else {
                points.add(x); points.add(y); points.add(0f)
            }
        }
        val vertexBuffer = createFloatBuffer(points.toFloatArray())
        val posHandle = GLES20.glGetAttribLocation(mProgram, "vPosition")
        GLES20.glEnableVertexAttribArray(posHandle)
        GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer)

        if (filled) GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, points.size / 3)
        else {
            GLES20.glLineWidth(6f)
            GLES20.glDrawArrays(GLES20.GL_LINE_STRIP, 0, points.size / 3)
        }
        GLES20.glDisableVertexAttribArray(posHandle)
    }

    private fun drawPrismFrame(mvpMatrix: FloatArray) {
        val handle = GLES20.glGetUniformLocation(mProgram, "uMVPMatrix")
        GLES20.glUniformMatrix4fv(handle, 1, false, mvpMatrix, 0)
        val cHandle = GLES20.glGetUniformLocation(mProgram, "vColor")
        GLES20.glUniform4fv(cHandle, 1, colorGrey, 0)

        val zBack = -4f; val zFront = 0f
        val xL = -2f; val xR = 2f
        val pts = floatArrayOf(
            xL, 0f, zFront, xL, 0f, zBack, xR, 0f, zFront, xR, 0f, zBack,
            xL, 0f, zFront, xR, 0f, zFront, xL, 0f, zBack, xR, 0f, zBack,
            xR, 1.5f, zFront, xR, 1.5f, zBack, xR, 0f, zFront, xR, 1.5f, zFront, xR, 0f, zBack, xR, 1.5f, zBack
        )
        val buf = createFloatBuffer(pts)
        val pos = GLES20.glGetAttribLocation(mProgram, "vPosition")
        GLES20.glEnableVertexAttribArray(pos)
        GLES20.glVertexAttribPointer(pos, 3, GLES20.GL_FLOAT, false, 0, buf)
        GLES20.glLineWidth(2f)
        GLES20.glDrawArrays(GLES20.GL_LINES, 0, pts.size / 3)
        GLES20.glDisableVertexAttribArray(pos)
    }

    private fun sinc(x: Float): Float {
        if (abs(x) < 0.001f) return 1f
        return (sin(x) / x)
    }

    private fun loadShader(type: Int, shaderCode: String): Int {
        return GLES20.glCreateShader(type).also { shader ->
            GLES20.glShaderSource(shader, shaderCode)
            GLES20.glCompileShader(shader)
        }
    }

    private fun createFloatBuffer(coords: FloatArray): FloatBuffer {
        return ByteBuffer.allocateDirect(coords.size * 4).run {
            order(ByteOrder.nativeOrder())
            asFloatBuffer().apply { put(coords); position(0) }
        }
    }
}