package com.example.vybee

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vybee.ui.theme.*

@Composable
fun RegisterScreen(onBackClick: () -> Unit, onRegisterSuccess: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(DarkBackground).padding(24.dp)) {
        Text("← Назад", color = SoftPink, fontSize = 16.sp, modifier = Modifier.align(Alignment.TopStart).clickable { onBackClick() }.padding(top = 16.dp))

        Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Создать аккаунт", fontFamily = FontFamily.Serif, fontSize = 36.sp, color = WhiteText, modifier = Modifier.padding(bottom = 32.dp))

            OutlinedTextField(
                value = name, onValueChange = { name = it }, label = { Text("Твое имя", color = SoftPink) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink, unfocusedBorderColor = SoftPink.copy(alpha = 0.5f), focusedTextColor = WhiteText, unfocusedTextColor = WhiteText),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), shape = RoundedCornerShape(16.dp)
            )
            OutlinedTextField(
                value = email, onValueChange = { email = it }, label = { Text("Email", color = SoftPink) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink, unfocusedBorderColor = SoftPink.copy(alpha = 0.5f), focusedTextColor = WhiteText, unfocusedTextColor = WhiteText),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), shape = RoundedCornerShape(16.dp)
            )
            OutlinedTextField(
                value = password, onValueChange = { password = it }, label = { Text("Пароль", color = SoftPink) },
                visualTransformation = PasswordVisualTransformation(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink, unfocusedBorderColor = SoftPink.copy(alpha = 0.5f), focusedTextColor = WhiteText, unfocusedTextColor = WhiteText),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp), shape = RoundedCornerShape(16.dp)
            )

            Button(onClick = onRegisterSuccess, colors = ButtonDefaults.buttonColors(containerColor = NeonPink), shape = RoundedCornerShape(50.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text("ЗАРЕГИСТРИРОВАТЬСЯ", color = WhiteText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}