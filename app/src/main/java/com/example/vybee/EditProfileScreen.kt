package com.example.vybee

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.vybee.ui.theme.*

@Composable
fun EditProfileScreen(
    initialName: String, initialAge: Int, initialBio: String, initialInterests: List<String>, initialImageUri: Uri?,
    onBackClick: () -> Unit, onSaveClick: (String, Int, String, List<String>, Uri?) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var age by remember { mutableStateOf(initialAge.toString()) }
    var bio by remember { mutableStateOf(initialBio) }
    var interestsText by remember { mutableStateOf(initialInterests.joinToString(", ")) }
    var imageUri by remember { mutableStateOf(initialImageUri) }

    val photoPickerLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) imageUri = uri
    }

    Box(modifier = Modifier.fillMaxSize().background(DarkBackground).padding(24.dp)) {
        Text("← Отмена", color = SoftPink, fontSize = 16.sp, modifier = Modifier.align(Alignment.TopStart).clickable { onBackClick() }.padding(top = 16.dp))

        Column(modifier = Modifier.fillMaxSize().padding(top = 60.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Редактирование", fontFamily = FontFamily.Serif, fontSize = 36.sp, color = WhiteText, modifier = Modifier.padding(bottom = 24.dp))

            Box(
                modifier = Modifier.size(120.dp).clip(CircleShape)
                    .background(if (imageUri == null) Brush.linearGradient(listOf(SoftPink, NeonPink)) else Brush.linearGradient(listOf(CardBackground, CardBackground)))
                    .clickable { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    AsyncImage(model = imageUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = WhiteText, modifier = Modifier.size(40.dp))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Имя", color = SoftPink) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink, unfocusedBorderColor = SoftPink.copy(alpha = 0.5f), focusedTextColor = WhiteText, unfocusedTextColor = WhiteText), modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), shape = RoundedCornerShape(16.dp))
            OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Возраст", color = SoftPink) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink, unfocusedBorderColor = SoftPink.copy(alpha = 0.5f), focusedTextColor = WhiteText, unfocusedTextColor = WhiteText), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), shape = RoundedCornerShape(16.dp))
            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("О себе", color = SoftPink) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink, unfocusedBorderColor = SoftPink.copy(alpha = 0.5f), focusedTextColor = WhiteText, unfocusedTextColor = WhiteText), modifier = Modifier.fillMaxWidth().height(120.dp).padding(bottom = 16.dp), shape = RoundedCornerShape(16.dp))
            OutlinedTextField(value = interestsText, onValueChange = { interestsText = it }, label = { Text("Интересы (через запятую)", color = SoftPink) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink, unfocusedBorderColor = SoftPink.copy(alpha = 0.5f), focusedTextColor = WhiteText, unfocusedTextColor = WhiteText), modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp), shape = RoundedCornerShape(16.dp))

            Button(
                onClick = {
                    val ageInt = age.toIntOrNull() ?: 18
                    val interestsList = interestsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    onSaveClick(name, ageInt, bio, interestsList, imageUri)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonPink), shape = RoundedCornerShape(50.dp), modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("СОХРАНИТЬ", color = WhiteText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}