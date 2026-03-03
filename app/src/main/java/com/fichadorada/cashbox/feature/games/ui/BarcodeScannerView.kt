package com.fichadorada.cashbox.feature.games.ui

import android.Manifest
import android.content.pm.PackageManager
import android.hardware.camera2.CaptureRequest
import android.util.Range
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2Interop
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.AspectRatio
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.ViewPort
import androidx.camera.core.ViewPort.FILL_CENTER
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toComposeRect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import androidx.concurrent.futures.await
import androidx.core.content.ContextCompat
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Lucide
import com.fichadorada.cashbox.R
import kotlinx.coroutines.delay

@OptIn(ExperimentalGetImage::class, ExperimentalCamera2Interop::class)
@Composable
fun BarcodeScannerView(
    onScanned: (String) -> Unit,
    enableManual: Boolean = false,
    onClose: () -> Unit,
    formats: IntArray = intArrayOf(
        Barcode.FORMAT_EAN_13,
        Barcode.FORMAT_CODE_128
    )
) {
    var manual by remember { mutableStateOf("") }
    var manualMode by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    var barcode by remember { mutableStateOf<String?>(null) }
    var detected by remember { mutableStateOf(false) }
    var boundingRect: android.graphics.Rect? by remember { mutableStateOf(null) }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraController = remember {
        LifecycleCameraController(context)
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            onClose()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(Modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        val options = BarcodeScannerOptions.Builder()
                            .setBarcodeFormats(
                                Barcode.FORMAT_EAN_13,
                                Barcode.FORMAT_CODE_128
                            )
                            .build()

                        val barcodeScanner = BarcodeScanning.getClient(options)

                        cameraController.setImageAnalysisAnalyzer(
                            ContextCompat.getMainExecutor(ctx),
                            MlKitAnalyzer(
                                listOf(barcodeScanner),
                                ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED,
                                ContextCompat.getMainExecutor(ctx)
                            ) { result ->
                                val barcodeResults = result?.getValue(barcodeScanner)
                                if (!manualMode && !barcodeResults.isNullOrEmpty()) {
                                    val first = barcodeResults.first()
                                    barcode = first.rawValue
                                    detected = true
                                    boundingRect = first.boundingBox
                                }
                            }
                        )

                        cameraController.bindToLifecycle(lifecycleOwner)
                        this.controller = cameraController
                    }
                }
            )

            if (detected) {
                LaunchedEffect(barcode) {
                    delay(100)
                    onScanned(barcode.orEmpty())
                }

                DrawRectangle(rect = boundingRect)
            }
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .background(Color.Black.copy(0.4f), CircleShape)
        ) {
            Icon(
                imageVector = Lucide.ArrowLeft,
                contentDescription = null,
                tint = Color.White
            )
        }

        if (enableManual) {
            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    tonalElevation = 3.dp,
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        OutlinedTextField(
                            value = manual,
                            onValueChange = {
                                manual = it.filter { c -> c.isDigit() }
                                manualMode = manual.isNotEmpty()
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            placeholder = { Text("Enter receipt id") },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (manual.isNotBlank()) {
                                        keyboard?.hide()
                                        focusManager.clearFocus()
                                        onScanned(manual)
                                    }
                                }
                            ),
                            shape = MaterialTheme.shapes.large
                        )

                        Spacer(Modifier.width(6.dp))

                        FilledTonalButton(
                            enabled = manual.isNotBlank(),
                            onClick = {
                                keyboard?.hide()
                                focusManager.clearFocus()
                                onScanned(manual)
                            }
                        ) {
                            Text("Ok")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DrawRectangle(rect: android.graphics.Rect?) {
    if (rect == null) return;

    val composeRect: Rect = rect.toComposeRect()

    composeRect.let {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                color = Color.Red,
                topLeft = Offset(it.left, it.top), // Set the top-left position
                size = Size(it.width, it.height), // Set the size of the rectangle
                style = Stroke(width = 5f) // Use a stroke style with a width of 5f
            )
        }
    }
}

@Composable
fun ScanOverlay(
    modifier: Modifier = Modifier,
    frameWidthFraction: Float = 0.82f,
    frameAspectRatio: Float = 1.8f,
    frameStroke: Dp = 3.dp,
    frameCornerRadius: Dp = 12.dp,
) {
    val strokePx = with(LocalDensity.current) { frameStroke.toPx() }
    val radiusPx = with(LocalDensity.current) { frameCornerRadius.toPx() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        val frameW = w * frameWidthFraction
        val frameH = frameW / frameAspectRatio
        val frameLeft = (w - frameW) / 2f
        val frameTop = (h - frameH) / 2f
        val frameRect = Rect(
            offset = Offset(frameLeft, frameTop), size = Size(frameW, frameH)
        )

        run {
            val path = Path().apply {
                addRect(Rect(Offset.Zero, size))
                addRoundRect(
                    RoundRect(
                        rect = frameRect, cornerRadius = CornerRadius(radiusPx, radiusPx)
                    )
                )
                fillType = PathFillType.EvenOdd
            }
            drawPath(
                path = path, color = Color.Black.copy(alpha = 0.45f)
            )
        }

        drawRoundRect(
            color = Color.White,
            topLeft = frameRect.topLeft,
            size = frameRect.size,
            style = Stroke(width = strokePx),
            cornerRadius = CornerRadius(radiusPx, radiusPx)
        )
    }
}