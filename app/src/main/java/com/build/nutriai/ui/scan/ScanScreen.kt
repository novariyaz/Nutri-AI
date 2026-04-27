package com.build.nutriai.ui.scan

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import android.graphics.Bitmap
import android.util.Base64
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.build.nutriai.ui.theme.*
import java.io.ByteArrayOutputStream

import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import org.json.JSONObject
import com.build.nutriai.util.Resource
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage

data class FoodAnalysis(
    val name: String = "Unknown Food",
    val calories: Int = 0,
    val protein: Int = 0,
    val carbs: Int = 0,
    val fat: Int = 0,
    val fiber: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    onScan: (String, Boolean, (Resource<String>) -> Unit) -> Unit,
    onBarcodeScan: (String, (Resource<String>) -> Unit) -> Unit,
    onLogMeal: (Int, Int, Int, Int) -> Unit,
    onNavigateToSearch: () -> Unit = {}
) {
    var resultText by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var analysis by remember { mutableStateOf<FoodAnalysis?>(null) }
    var capturedImage by remember { mutableStateOf<Bitmap?>(null) }
    var showResultDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(it)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            capturedImage = bitmap
            resultText = "LOADING"
            analyzeImage(bitmap!!, onScan, isBarcode = false) { result ->
                when (result) {
                    is Resource.Success -> {
                        resultText = result.data
                        analysis = parseResult(result.data ?: "")
                        errorMessage = null
                    }
                    is Resource.Error -> {
                        resultText = null
                        errorMessage = result.message
                    }
                    is Resource.Loading -> {
                        resultText = "LOADING"
                    }
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            capturedImage = it
            resultText = "LOADING"
            analyzeImage(it, onScan, isBarcode = false) { result ->
                when (result) {
                    is Resource.Success -> {
                        resultText = result.data
                        analysis = parseResult(result.data ?: "")
                        errorMessage = null
                    }
                    is Resource.Error -> {
                        resultText = null
                        errorMessage = result.message
                    }
                    is Resource.Loading -> {
                        resultText = "LOADING"
                    }
                }
            }
        }
    }

    val barcodeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            capturedImage = it
            resultText = "LOADING"
            
            val image = InputImage.fromBitmap(it, 0)
            val scanner = BarcodeScanning.getClient()
            
            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    val barcode = barcodes.firstOrNull()?.rawValue
                    if (barcode != null) {
                        onBarcodeScan(barcode) { result ->
                            when (result) {
                                is Resource.Success -> {
                                    resultText = result.data
                                    analysis = parseResult(result.data ?: "")
                                    errorMessage = null
                                }
                                is Resource.Error -> {
                                    resultText = null
                                    errorMessage = result.message
                                }
                                is Resource.Loading -> {
                                    resultText = "LOADING"
                                }
                            }
                        }
                    } else {
                        // Fallback to AI if no barcode found
                        analyzeImage(it, onScan, isBarcode = true) { result ->
                            when (result) {
                                is Resource.Success -> {
                                    resultText = result.data
                                    analysis = parseResult(result.data ?: "")
                                    errorMessage = null
                                }
                                is Resource.Error -> {
                                    resultText = null
                                    errorMessage = result.message
                                }
                                is Resource.Loading -> {
                                    resultText = "LOADING"
                                }
                            }
                        }
                    }
                }
                .addOnFailureListener {
                    errorMessage = "Barcode scanning failed"
                }
        }
    }

    if (showResultDialog && analysis != null) {
        AlertDialog(
            onDismissRequest = { showResultDialog = false },
            containerColor = CardBackground,
            title = { Text("Last Scan Analysis", color = TextPrimary) },
            text = {
                Column {
                    Text("Product: ${analysis!!.name}", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Calories: ${analysis!!.calories} kcal", color = TextSecondary)
                    Text("Protein: ${analysis!!.protein}g", color = TextSecondary)
                    Text("Carbs: ${analysis!!.carbs}g", color = TextSecondary)
                    Text("Fat: ${analysis!!.fat}g", color = TextSecondary)
                    Text("Fiber: ${analysis!!.fiber}g", color = TextSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { showResultDialog = false }) {
                    Text("Close", color = PrimaryPurple)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Scan Food",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = DarkBackground
                )
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    color = CardBackground,
                    shape = RoundedCornerShape(24.dp)
                ) {
                    if (capturedImage != null) {
                        Image(
                            bitmap = capturedImage!!.asImageBitmap(),
                            contentDescription = "Captured Food",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Upload or capture food image",
                                color = TextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            item {
                ScanActionButton(
                    icon = Icons.Rounded.Search,
                    label = "Search Manually (Offline)",
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PrimaryPurple.copy(alpha = 0.2f),
                    onClick = onNavigateToSearch
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ScanActionButton(
                        icon = Icons.Rounded.Camera,
                        label = "Camera",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            resultText = "LOADING"
                            analysis = null
                            cameraLauncher.launch()
                        }
                    )
                    ScanActionButton(
                        icon = Icons.Rounded.PhotoLibrary,
                        label = "Gallery",
                        modifier = Modifier.weight(1f),
                        containerColor = InputBackground.copy(alpha = 0.5f),
                        onClick = {
                            resultText = "LOADING"
                            analysis = null
                            galleryLauncher.launch("image/*")
                        }
                    )
                }
            }

            item {
                ScanActionButton(
                    icon = Icons.Rounded.Search,
                    label = "Search Manually (Offline)",
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PrimaryPurple.copy(alpha = 0.2f),
                    onClick = onNavigateToSearch
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ScanActionButton(
                        icon = Icons.Rounded.QrCodeScanner,
                        label = "Barcode",
                        modifier = Modifier.weight(1f),
                        onClick = { 
                            resultText = "LOADING"
                            analysis = null
                            barcodeLauncher.launch()
                        }
                    )
                    ScanActionButton(
                        icon = Icons.Rounded.Description,
                        label = "Result",
                        modifier = Modifier.weight(1f),
                        containerColor = InputBackground.copy(alpha = 0.5f),
                        onClick = { 
                            if (analysis != null) {
                                showResultDialog = true
                            } else {
                                Toast.makeText(context, "No analysis result available yet", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }

            item {
                if (resultText == "LOADING") {
                    ScanShimmerEffect()
                } else if (analysis != null) {
                    ScanResultCard(analysis!!, onLogMeal)
                }
            }
            
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun ScanActionButton(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    containerColor: Color = InputBackground,
    onClick: () -> Unit = {}
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        label = "ButtonScale"
    )

    Surface(
        onClick = onClick,
        color = containerColor,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .height(56.dp)
            .scale(scale),
        interactionSource = interactionSource
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = label, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ScanShimmerEffect() {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .alpha(alpha)
    ) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PrimaryPurple)
        }
    }
}

@Composable
fun ScanResultCard(analysis: FoodAnalysis, onLogMeal: (Int, Int, Int, Int) -> Unit) {
    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "AI Result", color = PrimaryPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = analysis.name,
                color = TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(text = analysis.calories.toString(), color = TextPrimary, fontSize = 64.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "kcal", color = TextSecondary, fontSize = 16.sp, modifier = Modifier.padding(bottom = 12.dp))
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MacroResultItem("${analysis.protein}g", "Protein", Modifier.weight(1f))
                MacroResultItem("${analysis.carbs}g", "Carbs", Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MacroResultItem("${analysis.fat}g", "Fat", Modifier.weight(1f), WarningOrange)
                MacroResultItem("${analysis.fiber}g", "Fiber", Modifier.weight(1f), SuccessGreen)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { onLogMeal(analysis.calories, analysis.protein, analysis.carbs, analysis.fat) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Text("Log This Meal", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun analyzeImage(bitmap: Bitmap, onScan: (String, Boolean, (Resource<String>) -> Unit) -> Unit, isBarcode: Boolean, onComplete: (Resource<String>) -> Unit) {
    val outputStream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
    val base64 = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    onScan(base64, isBarcode, onComplete)
}

private fun parseResult(json: String): FoodAnalysis {
    return try {
        // Clean markdown code blocks if present
        val cleanJson = json.replace("```json", "").replace("```", "").trim()
        val obj = JSONObject(cleanJson)
        FoodAnalysis(
            name = obj.optString("name", "Unknown Food"),
            calories = obj.optInt("calories", 0),
            protein = obj.optInt("protein", 0),
            carbs = obj.optInt("carbs", 0),
            fat = obj.optInt("fat", 0),
            fiber = obj.optInt("fiber", 0)
        )
    } catch (e: Exception) {
        FoodAnalysis(name = "Analysis Error")
    }
}

@Composable
fun MacroResultItem(value: String, label: String, modifier: Modifier, color: Color = PrimaryPurple) {
    Surface(
        color = InputBackground,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, color = color, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(text = label, color = TextSecondary, fontSize = 12.sp)
        }
    }
}
