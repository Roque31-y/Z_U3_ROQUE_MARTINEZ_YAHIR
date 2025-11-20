package upv_dap.sep_dic_25.itiid_76129.piu3.roque_martinez

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.rememberPagerState
import com.google.accompanist.pager.HorizontalPagerIndicator
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween

// Importaciones necesarias para Coil y utilidades
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import android.os.Build
import android.os.Bundle


/*
 * CONFIGURACIÓN NECESARIA:
 *
 * 1. En build.gradle.kts (Module :app) agregar en dependencies { ... }:
 *    implementation("io.coil-kt:coil-compose:2.5.0")
 *    implementation("io.coil-kt:coil-gif:2.5.0")
 *    implementation("com.google.accompanist:accompanist-pager:0.32.0")
 *    implementation("com.google.accompanist:accompanist-pager-indicators:0.32.0")
 *
 * 2. En AndroidManifest.xml agregar antes de <application>:
 *    <uses-permission android:name="android.permission.INTERNET" />
 */



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                FourierTransformApp()
            }
        }
    }
}

@OptIn(ExperimentalPagerApi::class)
@Composable
fun FourierTransformApp() {
    val pagerState = rememberPagerState(initialPage = 1)
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        // Encabezado y navegación de pestañas
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary,
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Transformada de Fourier", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = "Aplicación Educativa Interactiva", fontSize = 14.sp, color = Color.White.copy(alpha = 0.9f))
            }
        }

        TabRow(selectedTabIndex = pagerState.currentPage, containerColor = Color.White, contentColor = MaterialTheme.colorScheme.primary) {
            Tab(selected = pagerState.currentPage == 0, onClick = { scope.launch { pagerState.animateScrollToPage(0) } }, text = { Text("Interactivo") })
            Tab(selected = pagerState.currentPage == 1, onClick = { scope.launch { pagerState.animateScrollToPage(1) } }, text = { Text("Animación") })
            Tab(selected = pagerState.currentPage == 2, onClick = { scope.launch { pagerState.animateScrollToPage(2) } }, text = { Text("Explicación") })
        }

        // Pager con las tres secciones
        HorizontalPager(count = 3, state = pagerState, modifier = Modifier.weight(1f)) { page ->
            when (page) {
                0 -> InteractiveSection()
                1 -> AnimationSection()
                2 -> ExplanationSection()
            }
        }

        HorizontalPagerIndicator(pagerState = pagerState, modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp), activeColor = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun InteractiveSection() {
    var width by remember { mutableStateOf(2.0f) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Análisis de la Dualidad Tiempo-Frecuencia", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Ancho (A): ${"%.2f".format(width)}", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Slider(value = width, onValueChange = { width = it }, valueRange = 0.5f..5.0f, modifier = Modifier.fillMaxWidth())
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth().height(200.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(8.dp)) {
                Text(text = "Dominio del Tiempo: rect_A(t)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 4.dp))
                RectangularFunctionGraph(width = width)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth().height(200.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(8.dp)) {
                Text(text = "Dominio de la Frecuencia: A·sinc(Aω)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 4.dp))
                SincFunctionGraph(width = width)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "💡 Observa la Dualidad", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Al aumentar A, la función rectangular se ensancha en el tiempo, " +
                            "pero su transformada (sinc) se comprime en frecuencia. Esta relación inversa es fundamental.",
                    fontSize = 13.sp, lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
fun RectangularFunctionGraph(width: Float) {
    Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val centerY = canvasHeight / 2
        val scale = canvasWidth / 12f

        // Ejes
        drawLine(color = Color.Gray, start = Offset(0f, centerY), end = Offset(canvasWidth, centerY), strokeWidth = 2f)
        drawLine(color = Color.Gray, start = Offset(canvasWidth / 2, 0f), end = Offset(canvasWidth / 2, canvasHeight), strokeWidth = 2f)

        // Función rectangular
        val halfWidth = width / 2
        val rectHeight = canvasHeight * 0.6f

        val path = Path().apply {
            moveTo(0f, centerY)
            lineTo(canvasWidth / 2 - halfWidth * scale, centerY)
            lineTo(canvasWidth / 2 - halfWidth * scale, centerY - rectHeight / 2)
            lineTo(canvasWidth / 2 + halfWidth * scale, centerY - rectHeight / 2)
            lineTo(canvasWidth / 2 + halfWidth * scale, centerY)
            lineTo(canvasWidth, centerY)
        }

        drawPath(path = path, color = Color(0xFF2196F3), style = Stroke(width = 3f))
    }
}

@Composable
fun SincFunctionGraph(width: Float) {
    Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val centerY = canvasHeight / 2

        // Ejes
        drawLine(color = Color.Gray, start = Offset(0f, centerY), end = Offset(canvasWidth, centerY), strokeWidth = 2f)
        drawLine(color = Color.Gray, start = Offset(canvasWidth / 2, 0f), end = Offset(canvasWidth / 2, canvasHeight), strokeWidth = 2f)

        // Función sinc
        val path = Path()
        val points = 500
        val range = 4.0 * PI
        val A_d = width.toDouble()

        var firstPoint = true

        for (i in 0..points) {
            val t = i.toDouble() / points
            val omega = -range + (2.0 * range * t)
            val x = (((omega / (2.0 * range)) + 0.5) * canvasWidth.toDouble()).toFloat()

            val sincValue = if (kotlin.math.abs(omega) < 0.001) {
                A_d
            } else {
                A_d * sin(A_d * omega) / (A_d * omega)
            }

            val y = (centerY.toDouble() - sincValue * canvasHeight.toDouble() * 0.25).toFloat()

            if (firstPoint) {
                path.moveTo(x, y)
                firstPoint = false
            } else {
                path.lineTo(x, y)
            }
        }

        drawPath(path = path, color = Color(0xFFFF5722), style = Stroke(width = 3f))
    }
}

@Composable
fun AnimatedFourierTransform(progress: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val padding = 40f
        val topHeight = height * 0.45f
        val bottomHeight = height * 0.45f
        val middleY = height / 2

        // El ancho oscila para mostrar la dualidad
        val rectWidth = 1.5f + 2.5f * sin(progress.toDouble() * 2.0 * PI).toFloat()

        // SECCIÓN SUPERIOR: Función Rectangular (Dominio del Tiempo)
        val topCenterY = topHeight / 2
        val topScale = (width - 2 * padding) / 12f
        val halfWidth = rectWidth / 2
        val rectHeight = topHeight * 0.5f
        val A = rectWidth.toDouble()

        // Ejes y etiquetas
        drawLine(color = Color.LightGray, start = Offset(padding, topCenterY), end = Offset(width - padding, topCenterY), strokeWidth = 2f)
        drawLine(color = Color.LightGray, start = Offset(width / 2, padding / 2), end = Offset(width / 2, topHeight - padding / 2), strokeWidth = 2f)
        drawContext.canvas.nativeCanvas.apply {
            val paint = android.graphics.Paint().apply { color = android.graphics.Color.parseColor("#666666"); textSize = 32f; textAlign = android.graphics.Paint.Align.CENTER }
            drawText("Dominio del Tiempo: rect(t)", width / 2, padding / 2 + 25f, paint)
        }

        // Trazado de la función rectangular
        val rectPath = Path().apply {
            moveTo(padding, topCenterY)
            lineTo(width / 2 - halfWidth * topScale, topCenterY)
            lineTo(width / 2 - halfWidth * topScale, topCenterY - rectHeight / 2)
            lineTo(width / 2 + halfWidth * topScale, topCenterY - rectHeight / 2)
            lineTo(width / 2 + halfWidth * topScale, topCenterY)
            lineTo(width - padding, topCenterY)
        }
        drawPath(path = rectPath, color = Color(0xFF2196F3), style = Stroke(width = 4f))

        // LÍNEA DIVISORIA Y FLECHA
        drawLine(color = Color(0xFF9E9E9E), start = Offset(padding, middleY), end = Offset(width - padding, middleY), strokeWidth = 2f)
        drawContext.canvas.nativeCanvas.apply {
            val paint = android.graphics.Paint().apply { color = android.graphics.Color.parseColor("#9E9E9E"); textSize = 28f; textAlign = android.graphics.Paint.Align.CENTER; isFakeBoldText = true }
            drawText("⟹ Transformada de Fourier ⟹", width / 2, middleY - 20f, paint)
        }

        // Sección inferior: Función Sinc (Dominio de la Frecuencia)
        val bottomStartY = height - bottomHeight
        val bottomCenterY = bottomStartY + bottomHeight / 2

        // Ejes y etiquetas
        drawLine(color = Color.LightGray, start = Offset(padding, bottomCenterY), end = Offset(width - padding, bottomCenterY), strokeWidth = 2f)
        drawLine(color = Color.LightGray, start = Offset(width / 2, bottomStartY + padding / 2), end = Offset(width / 2, height - padding / 2), strokeWidth = 2f)
        drawContext.canvas.nativeCanvas.apply {
            val paint = android.graphics.Paint().apply { color = android.graphics.Color.parseColor("#666666"); textSize = 32f; textAlign = android.graphics.Paint.Align.CENTER }
            drawText("Dominio de la Frecuencia: A·sinc(Aω)", width / 2, bottomStartY + padding / 2 + 25f, paint)
        }

        // Trazado de la función sinc
        val sincPath = Path()
        val points = 500
        val range = 4.0 * PI

        for (i in 0..points) {
            val t = i.toDouble() / points
            val omega = -range + (2.0 * range * t)
            val x = (((omega / (2.0 * range)) + 0.5) * (width - 2 * padding) + padding).toFloat()
            val sincValue = if (kotlin.math.abs(omega) < 0.001) { A } else { A * sin(A * omega) / (A * omega) }
            val y = (bottomCenterY - sincValue * bottomHeight * 0.15).toFloat()

            if (i == 0) { sincPath.moveTo(x, y) } else { sincPath.lineTo(x, y) }
        }

        drawPath(path = sincPath, color = Color(0xFFFF5722), style = Stroke(width = 4f))

        // Indicador del valor actual de A
        drawContext.canvas.nativeCanvas.apply {
            val paint = android.graphics.Paint().apply { color = android.graphics.Color.parseColor("#4CAF50"); textSize = 36f; textAlign = android.graphics.Paint.Align.RIGHT; isFakeBoldText = true }
            drawText("A = ${"%.2f".format(rectWidth)}", width - padding - 10f, topHeight - 20f, paint)
        }
    }
}


@Composable
fun AnimationSection() {
    val context = LocalContext.current
    var animationProgress by remember { mutableStateOf(0f) }

    // Configuración de Coil para cargar GIFs
    val imageLoader = remember {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) { add(ImageDecoderDecoder.Factory()) } else { add(GifDecoder.Factory()) }
            }
            .build()
    }

    // Bucle de animación (infinito manejado por animate/infiniteRepeatable)
    LaunchedEffect(Unit) {
        animate(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(animation = tween(6000, easing = LinearEasing), repeatMode = RepeatMode.Restart)
        ) { value, _ ->
            animationProgress = value
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // NUEVA ANIMACIÓN 3D: Visualización de la Integral de Fourier (tamaño reducido)
        Card(
            modifier = Modifier.fillMaxWidth().height(260.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Fourier3DAnimation(modifier = Modifier.fillMaxSize())
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Animación de la Dualidad (Visualización 3D)", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
        Text(text = "El GIF proporciona la réplica exacta de la superficie de integración.", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 16.dp))

        // Carga Directa del GIF
        Card(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            // Se intenta cargar el GIF de recursos locales raw/fourier_rect_sinc o usa la URL remota como alternativa.
            val rawResId = remember { context.resources.getIdentifier("fourier_rect_sinc", "raw", context.packageName) }
            val modelData = if (rawResId != 0) rawResId else "https://assignmentexpert.com/blog/wp-content/uploads/2016/02/Continuous_Fourier_transform_of_rect_and_sinc_functions.gif"

            AsyncImage(
                model = ImageRequest.Builder(context).data(modelData).crossfade(true).build(),
                imageLoader = imageLoader,
                contentDescription = "Animación 3D de la Transformada de Fourier",
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                contentScale = androidx.compose.ui.layout.ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Animación inferior: Animación de Dominio Rect/Sinc 2D
        Card(
            modifier = Modifier.fillMaxWidth().height(400.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedFourierTransform(progress = animationProgress)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Indicador de progreso
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(text = "rect(t)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2196F3))
            LinearProgressIndicator(progress = animationProgress, modifier = Modifier.weight(1f).padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.primary)
            Text(text = "sinc(ω)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF5722))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "La animación inferior muestra cómo la dualidad tiempo-frecuencia afecta el ancho de ambas funciones simultáneamente.",
            fontSize = 14.sp, textAlign = TextAlign.Center, lineHeight = 20.sp, modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
fun ExplanationSection() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "La Transformada de Fourier Continua (TFC)",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Sección: ¿Qué es?
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "¿Qué es la TFC?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "La Transformada de Fourier Continua es una operación matemática que " +
                            "descompone una señal en sus componentes de frecuencia. Permite analizar " +
                            "cualquier señal como una suma de ondas sinusoidales de diferentes frecuencias, " +
                            "revelando el contenido espectral de la señal.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }

        // Sección: ¿Por qué rect → sinc?
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "¿Por qué rect se transforma en sinc?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "La función rectangular tiene bordes abruptos, lo que requiere muchas " +
                            "frecuencias diferentes para representarla. La función sinc es el resultado " +
                            "de este análisis frecuencial: su lóbulo principal contiene las frecuencias " +
                            "dominantes, mientras que los lóbulos secundarios representan las frecuencias " +
                            "necesarias para crear esos bordes abruptos. Esta es una manifestación de la " +
                            "dualidad tiempo-frecuencia: señales compactas en tiempo son dispersas en " +
                            "frecuencia, y viceversa.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }

        // Sección: Aplicaciones
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Aplicaciones Principales",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Procesamiento de audio: Ecualizadores, efectos de sonido, " +
                            "cancelación de ruido\n" +
                            "• Compresión de datos: MP3, JPEG utilizan transformadas relacionadas\n" +
                            "• Telecomunicaciones: Análisis espectral de señales\n" +
                            "• Imagen médica: Resonancia magnética (MRI)\n" +
                            "• Ingeniería eléctrica: Análisis de circuitos y sistemas\n" +
                            "• Física cuántica: Dualidad onda-partícula",
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }

        // Material de Lectura
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "📚 Material de Lectura",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFE65100)
                )
                Spacer(modifier = Modifier.height(12.dp))

                ClickableLink(
                    text = "1. Introducción a la Transformada de Fourier (Wikipedia ES)",
                    url = "https://es.wikipedia.org/wiki/Transformada_de_Fourier"
                )
                Spacer(modifier = Modifier.height(8.dp))

                ClickableLink(
                    text = "2. Transformada de Fourier para Ingenieros (UniOvi)",
                    url = "https://www.unioviedo.es/transformada-fourier"
                )
            }
        }

        // Videos de Apoyo
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🎥 Videos de Apoyo",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.height(12.dp))

                ClickableLink(
                    text = "1. ¿Qué es la Transformada de Fourier? - Una introducción visual",
                    url = "https://www.youtube.com/results?search_query=transformada+fourier+español"
                )
                Spacer(modifier = Modifier.height(8.dp))

                ClickableLink(
                    text = "2. Dualidad Tiempo-Frecuencia explicada paso a paso",
                    url = "https://www.youtube.com/results?search_query=dualidad+tiempo+frecuencia"
                )
            }
        }
    }
}

@Composable
fun ClickableLink(text: String, url: String) {
    val context = LocalContext.current

    Text(
        text = text,
        color = Color(0xFF1976D2),
        fontSize = 14.sp,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier.clickable {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    )
}
