package upv_dap.sep_dic_25.itiid_76129.piu3.roque_martinez;



import android.graphics.Color
import android.graphics.Typeface
import android.opengl.GLSurfaceView
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LifecycleEventObserver

@Composable
fun Fourier3DAnimation(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val frameRef = remember { mutableStateOf<FrameLayout?>(null) }

    AndroidView(factory = { ctx ->
        val frame = FrameLayout(ctx)

        // TextViews (overlaid)
        val textFormula = TextView(ctx).apply {
            textSize = 24f
            setTextColor(Color.BLACK)
            typeface = Typeface.SERIF
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                topMargin = 100
            }
            text = "∫ f(x) e⁻²πixξ dx"
            visibility = android.view.View.INVISIBLE
        }

        val textLabel = TextView(ctx).apply {
            textSize = 30f
            setTextColor(Color.RED)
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

        // GLSurfaceView + Renderer
        val glView = GLSurfaceView(ctx).apply {
            setEGLContextClientVersion(2)
            val renderer = FourierRenderer()
            renderer.callback = object : FourierRenderer.AnimationCallback {
                override fun onSegmentChanged(segmentIndex: Int) {
                    // Update UI on UI thread
                    textFormula.post {
                        when (segmentIndex) {
                            1 -> {
                                textFormula.visibility = android.view.View.INVISIBLE
                                textLabel.text = "f(x)"
                                textLabel.setTextColor(Color.parseColor("#E51919"))
                                textLabel.visibility = android.view.View.VISIBLE
                                textLabel.animate().alpha(1f).setDuration(300).start()
                            }
                            2 -> textLabel.animate().alpha(0f).setDuration(500).start()
                            3,4 -> {
                                textFormula.text = "∫ f(x) e⁻²πixξ dx"
                                textFormula.visibility = android.view.View.VISIBLE
                                textFormula.animate().alpha(1f).start()
                                textLabel.visibility = android.view.View.INVISIBLE
                            }
                            5 -> textFormula.animate().alpha(0f).start()
                            6 -> {
                                textFormula.visibility = android.view.View.INVISIBLE
                                textLabel.text = "F(ξ)"
                                textLabel.setTextColor(Color.parseColor("#1966FF"))
                                textLabel.visibility = android.view.View.VISIBLE
                                textLabel.alpha = 0f
                                textLabel.animate().alpha(1f).setDuration(300).start()
                            }
                            7,8 -> {
                                textLabel.animate().alpha(0f).setDuration(300).start()
                                textFormula.text = "∫ F(ξ) e²πixξ dξ"
                                textFormula.visibility = android.view.View.VISIBLE
                                textFormula.animate().alpha(1f).start()
                            }
                            9 -> {
                                textFormula.animate().alpha(0f).start()
                                textLabel.text = "f̂(ξ)"
                                textLabel.setTextColor(Color.parseColor("#1966FF"))
                                textLabel.visibility = android.view.View.VISIBLE
                                textLabel.animate().alpha(1f).setDuration(500).start()
                            }
                        }
                    }
                }
            }
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }

        // Add views to frame
        frame.addView(glView, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        frame.addView(textFormula)
        frame.addView(textLabel)

        // Store glView reference on frame for lifecycle control
        frame.tag = glView

        frame
    }, update = { view ->
        frameRef.value = view as FrameLayout
    }, modifier = modifier)

    // Lifecycle handling to resume/pause GLSurfaceView
    DisposableEffect(frameRef.value, lifecycleOwner) {
        val frame = frameRef.value
        val glView = frame?.tag as? GLSurfaceView
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> glView?.onResume()
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> glView?.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glView?.onPause()
        }
    }
}
