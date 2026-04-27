package com.build.nutriai.ui.scan

import androidx.activity.compose.BackHandler
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.build.nutriai.ui.theme.*
import com.build.nutriai.util.Resource
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import org.json.JSONObject
import java.io.ByteArrayOutputStream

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
    onNavigateToSearch: () -> Unit = {},
    onBackToHome: () -> Unit = {}
) {
    var resultText by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var analysis by remember { mutableStateOf<FoodAnalysis?>(null) }
    var capturedImage by remember { mutableStateOf<Bitmap?>(null) }
    
    // Manual Mode States
    var manualFoodName by remember { mutableStateOf("") }
    var manualGrams by remember { mutableStateOf("") }
    
    val context = LocalContext.current

    BackHandler {
        onBackToHome()
    }

    val handleResource: (Resource<String>) -> Unit = { result ->
        when (result) {
            is Resource.Success -> {
                resultText = result.data
                analysis = parseResult(result.data ?: "")
                errorMessage = null
            }
            is Resource.Error -> {
                resultText = null
                errorMessage = result.message
                Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
            }
            is Resource.Loading -> {
                resultText = "LOADING"
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(it)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            capturedImage = bitmap
            analyzeImage(bitmap!!, onScan, isBarcode = false, onComplete = handleResource)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            capturedImage = it
            analyzeImage(it, onScan, isBarcode = false, onComplete = handleResource)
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
                        onBarcodeScan(barcode, handleResource)
                    } else {
                        analyzeImage(it, onScan, isBarcode = true, onComplete = handleResource)
                    }
                }
                .addOnFailureListener {
                    errorMessage = "Barcode scanning failed"
                }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Food Scan", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = DarkBackground)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToSearch,
                containerColor = PrimaryPurple,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.ListAlt, contentDescription = "Local List")
            }
        },
        floatingActionButtonPosition = FabPosition.Start,
        containerColor = DarkBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // AI MODE SECTION
            item {
                Surface(
                    color = CardBackground,
                    shape = RoundedCornerShape(24.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("AI Mode", color = PrimaryPurple, fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Surface(
                            modifier = Modifier.fillMaxWidth().height(180.dp),
                            color = InputBackground.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            if (capturedImage != null) {
                                Image(bitmap = capturedImage!!.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop)
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.PhotoCamera, null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ScanActionButton(
                                icon = Icons.Rounded.CameraAlt,
                                label = "Camera",
                                modifier = Modifier.weight(1f),
                                onClick = { cameraLauncher.launch() }
                            )
                            ScanActionButton(
                                icon = Icons.Rounded.PhotoLibrary,
                                label = "Gallery",
                                modifier = Modifier.weight(1f),
                                onClick = { galleryLauncher.launch("image/*") }
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Button(
                            onClick = { barcodeLauncher.launch() },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InputBackground)
                        ) {
                            Icon(Icons.Rounded.QrCodeScanner, null, tint = TextPrimary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Scan Barcode", color = TextPrimary)
                        }
                    }
                }
            }

            // MANUAL MODE SECTION
            item {
                Surface(
                    color = CardBackground,
                    shape = RoundedCornerShape(24.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Manual Mode", color = PrimaryPurple, fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedTextField(
                            value = manualFoodName,
                            onValueChange = { manualFoodName = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Type your food...", color = TextSecondary) },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryPurple,
                                unfocusedBorderColor = InputBackground
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        OutlinedTextField(
                            value = manualGrams,
                            onValueChange = { manualGrams = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Enter consumed grams (g)", color = TextSecondary) },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryPurple,
                                unfocusedBorderColor = InputBackground
                            )
                        )
                    }
                }
            }

            // PREVIEW CARD / LOG SECTION
            item {
                if (resultText == "LOADING") {
                    ScanShimmerEffect()
                } else if (analysis != null) {
                    // AI Result Preview
                    ScanResultCard(analysis!!, onLogMeal)
                } else if (manualFoodName.isNotBlank() && manualGrams.isNotEmpty()) {
                    // Manual Result Preview
                    val g = manualGrams.toIntOrNull() ?: 0
                    val manualAnalysis = FoodAnalysis(
                        name = manualFoodName,
                        calories = g, // Simple logic: 1kcal/g
                        protein = g / 10,
                        carbs = g / 5,
                        fat = g / 20
                    )
                    ScanResultCard(manualAnalysis, onLogMeal, initialGrams = g.toFloat())
                }
            }
            
            item { Spacer(modifier = Modifier.height(40.dp)) }
        }
    }
}

@Composable
fun ScanActionButton(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Surface(
        onClick = onClick,
        color = InputBackground,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.height(50.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = TextPrimary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ScanShimmerEffect() {
    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth().height(150.dp).alpha(0.5f)
    ) {
        Box(contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryPurple) }
    }
}

@Composable
fun ScanResultCard(analysis: FoodAnalysis, onLogMeal: (Int, Int, Int, Int) -> Unit, initialGrams: Float = 100f) {
    var grams by remember(analysis) { mutableStateOf(initialGrams) }
    val factor = if (initialGrams > 0) grams / initialGrams else grams / 100f
    
    val currentCals = (analysis.calories * factor).toInt()
    val currentProtein = (analysis.protein * factor).toInt()
    val currentCarbs = (analysis.carbs * factor).toInt()
    val currentFat = (analysis.fat * factor).toInt()

    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(2.dp, PrimaryPurple.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth().animateContentSize()
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(text = "Preview Food Data", color = PrimaryPurple, fontSize = 12.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = analysis.name, color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Bottom) {
                Text(text = currentCals.toString(), color = TextPrimary, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "kcal", color = TextSecondary, fontSize = 14.sp, modifier = Modifier.padding(bottom = 10.dp))
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Slider(
                value = grams,
                onValueChange = { grams = it },
                valueRange = 0f..1000f,
                colors = SliderDefaults.colors(thumbColor = PrimaryPurple, activeTrackColor = PrimaryPurple)
            )
            Text(text = "${grams.toInt()}g serving", color = TextSecondary, fontSize = 12.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MacroPreviewItem("P", "${currentProtein}g", Modifier.weight(1f))
                MacroPreviewItem("C", "${currentCarbs}g", Modifier.weight(1f))
                MacroPreviewItem("F", "${currentFat}g", Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = { onLogMeal(currentCals, currentProtein, currentCarbs, currentFat) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Text("Confirm & Log This Meal", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MacroPreviewItem(label: String, value: String, modifier: Modifier) {
    Surface(color = InputBackground, shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = label, color = TextSecondary, fontSize = 10.sp)
            Text(text = value, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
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
        val cleanJson = json.replace("```json", "").replace("```", "").trim()
        val obj = JSONObject(cleanJson)
        FoodAnalysis(
            name = obj.optString("name", "Unknown Food"),
            calories = obj.optInt("calories", 0),
            protein = obj.optInt("protein", 0),
            carbs = obj.optInt("carbs", 0),
            fat = obj.optInt("fat", 0)
        )
    } catch (e: Exception) { FoodAnalysis(name = "Analysis Error") }
}
