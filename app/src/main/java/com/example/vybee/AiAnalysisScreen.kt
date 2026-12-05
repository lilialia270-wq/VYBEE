package com.example.vybee

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.vybee.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun AiAnalysisScreen(onBackClick: () -> Unit, onPriceCalculated: (Int) -> Unit) {
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var resultPrice by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            imageUri = uri
            resultPrice = null
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1500, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
        label = "y"
    )

    Box(modifier = Modifier.fillMaxSize().background(DarkBackground).padding(24.dp)) {
        Text("← На главную", color = SoftPink, fontSize = 16.sp, modifier = Modifier.align(Alignment.TopStart).clickable { onBackClick() }.padding(top = 16.dp))

        Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Анализ твоего VYBE", fontFamily = FontFamily.Serif, fontSize = 32.sp, color = WhiteText, modifier = Modifier.padding(bottom = 24.dp))

            Box(
                modifier = Modifier
                    .size(250.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, if (isAnalyzing) NeonPink else SoftPink, RoundedCornerShape(24.dp))
                    .background(CardBackground),
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    AsyncImage(model = imageUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    if (isAnalyzing) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val y = size.height * scanLineY
                            drawLine(color = NeonPink, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 5f)
                            drawRect(brush = Brush.verticalGradient(listOf(NeonPink.copy(alpha = 0.3f), Color.Transparent)), topLeft = Offset(0f, y), size = androidx.compose.ui.geometry.Size(size.width, 50f))
                        }
                    }
                } else {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = SoftPink, modifier = Modifier.size(64.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (resultPrice != null) {
                Text("ТВОЯ ЦЕНА", color = SoftPink, fontSize = 14.sp)
                Text("${resultPrice} VYBE", fontFamily = FontFamily.Serif, fontSize = 48.sp, fontWeight = FontWeight.Bold, color = NeonPink)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { onPriceCalculated(resultPrice!!) }, colors = ButtonDefaults.buttonColors(containerColor = NeonPink), shape = RoundedCornerShape(50.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    Text("ПРИМЕНИТЬ ЦЕНУ", color = WhiteText, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(onClick = { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent), border = androidx.compose.foundation.BorderStroke(1.dp, SoftPink), shape = RoundedCornerShape(50.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    Text("ВЫБРАТЬ ФОТО", color = WhiteText)
                }
                if (imageUri != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            isAnalyzing = true
                            scope.launch {
                                delay(2500)
                                isAnalyzing = false
                                resultPrice = Random.nextInt(400, 1200)
                            }
                        },
                        enabled = !isAnalyzing,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPink),
                        shape = RoundedCornerShape(50.dp), modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text(if (isAnalyzing) "АНАЛИЗ..." else "ЗАПУСТИТЬ ИИ", color = WhiteText, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}