package com.example.vybee

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.vybee.ui.theme.*

val PurpleNeon = Color(0xFF9D00FF)
val LightPurple = Color(0xFFE0B0FF)

class MainActivity : ComponentActivity() {
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = DatabaseHelper(this)

        setContent {
            VYBEETheme {
                val navController = rememberNavController()
                val startDest = if (db.isLoggedIn()) "home" else "welcome"

                // Состояния для ошибок
                var showError by remember { mutableStateOf(false) }
                var errorMessage by remember { mutableStateOf("") }

                NavHost(navController = navController, startDestination = startDest) {
                    composable("welcome") { WelcomeScreen(onStartClick = { navController.navigate("login") }) }

                    composable("login") {
                        LoginScreen(
                            onBackClick = { navController.popBackStack() },
                            onLoginClick = { email, pass ->
                                if (db.loginUser(email, pass)) {
                                    navController.navigate("home") { popUpTo("login") { inclusive = true } }
                                } else {
                                    errorMessage = "Неверный email или пароль."
                                    showError = true
                                }
                            },
                            onRegisterClick = { navController.navigate("register") }
                        )
                    }

                    composable("register") {
                        RegisterScreen(
                            onBackClick = { navController.popBackStack() },
                            onRegisterSuccess = { email, pass, name ->
                                if (db.registerUser(email, pass, name)) {
                                    navController.navigate("home") { popUpTo("welcome") { inclusive = true } }
                                } else {
                                    errorMessage = "Пользователь с таким email уже существует."
                                    showError = true
                                }
                            }
                        )
                    }

                    composable("home") {
                        HomeScreen(
                            db = db,
                            onLogout = { db.logout(); navController.navigate("welcome") { popUpTo("home") { inclusive = true } } },
                            onEditProfileClick = { navController.navigate("edit_profile") },
                            onAiClick = { navController.navigate("ai_analysis") }
                        )
                    }

                    composable("edit_profile") {
                        EditProfileScreen(
                            initialName = globalUserName, initialAge = globalUserAge, initialBio = globalUserBio, initialInterests = globalUserInterests, initialImageUri = globalUserImage,
                            onBackClick = { navController.popBackStack() },
                            onSaveClick = { newName, newAge, newBio, newInterests, newImage ->
                                globalUserName = newName; globalUserAge = newAge; globalUserBio = newBio; globalUserInterests = newInterests; globalUserImage = newImage; navController.popBackStack()
                            }
                        )
                    }

                    composable("ai_analysis") {
                        AiAnalysisScreen(
                            onBackClick = { navController.popBackStack() },
                            onPriceCalculated = { newPrice -> db.setMyPrice(newPrice); navController.popBackStack() }
                        )
                    }
                }

                // ВСПЛЫВАЮЩЕЕ ОКНО ОШИБКИ
                if (showError) {
                    AlertDialog(
                        onDismissRequest = { showError = false },
                        title = { Text("Ошибка", color = WhiteText) },
                        text = { Text(errorMessage, color = SoftPink) },
                        confirmButton = { TextButton(onClick = { showError = false }) { Text("ОК", color = NeonPink) } },
                        containerColor = CardBackground
                    )
                }
            }
        }
    }
}

@Composable
fun WelcomeScreen(onStartClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(colors = listOf(DarkBackground, Color(0xFF2D0F22), DarkBackground))), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            val infiniteTransition = rememberInfiniteTransition(label = "h")
            val scale by infiniteTransition.animateFloat(0.95f, 1.05f, infiniteRepeatable(tween(1000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "s")
            Canvas(modifier = Modifier.size(160.dp).padding(bottom = 32.dp).graphicsLayer { scaleX = scale; scaleY = scale }) {
                val path = Path(); val w = size.width; val h = size.height
                path.moveTo(w / 2, h * 0.25f); path.cubicTo(w * 0.2f, -h * 0.1f, -w * 0.1f, h * 0.5f, w / 2, h); path.cubicTo(w * 1.1f, h * 0.5f, w * 0.8f, -h * 0.1f, w / 2, h * 0.25f); path.close()
                listOf(Pair(40f, 0.05f), Pair(25f, 0.15f), Pair(12f, 0.3f), Pair(4f, 0.6f)).forEach { (width, alpha) -> drawPath(path = path, color = PurpleNeon.copy(alpha = alpha), style = Stroke(width = width)) }
                drawPath(path = path, brush = Brush.linearGradient(colors = listOf(LightPurple, NeonPink, PurpleNeon), start = Offset(0f, 0f), end = Offset(w, h)), style = Fill)
                drawPath(path = path, color = Color.White.copy(alpha = 0.3f), style = Stroke(width = 2f))
            }
            Text("VYBEE", fontSize = 48.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = WhiteText, letterSpacing = 4.sp)
            Text("ДЕЙТИНГ НОВОГО ПОКОЛЕНИЯ", fontSize = 12.sp, color = SoftPink, letterSpacing = 2.sp, modifier = Modifier.padding(top = 8.dp, bottom = 64.dp))
            Button(onClick = onStartClick, colors = ButtonDefaults.buttonColors(containerColor = NeonPink), shape = RoundedCornerShape(50.dp), modifier = Modifier.width(200.dp).height(50.dp)) { Text("НАЧАТЬ", color = WhiteText, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun LoginScreen(onBackClick: () -> Unit, onLoginClick: (String, String) -> Unit, onRegisterClick: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Box(modifier = Modifier.fillMaxSize().background(DarkBackground).padding(24.dp)) {
        Text("← Назад", color = SoftPink, fontSize = 16.sp, modifier = Modifier.align(Alignment.TopStart).clickable { onBackClick() }.padding(top = 16.dp))
        Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Вход в VYBEE", fontFamily = FontFamily.Serif, fontSize = 36.sp, color = WhiteText, modifier = Modifier.padding(bottom = 32.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email", color = SoftPink) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink, unfocusedBorderColor = SoftPink.copy(alpha = 0.5f), focusedTextColor = WhiteText, unfocusedTextColor = WhiteText), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), shape = RoundedCornerShape(16.dp))
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Пароль", color = SoftPink) }, visualTransformation = PasswordVisualTransformation(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink, unfocusedBorderColor = SoftPink.copy(alpha = 0.5f), focusedTextColor = WhiteText, unfocusedTextColor = WhiteText), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), shape = RoundedCornerShape(16.dp))
            Button(onClick = { onLoginClick(email, password) }, colors = ButtonDefaults.buttonColors(containerColor = NeonPink), shape = RoundedCornerShape(50.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("ВОЙТИ", color = WhiteText, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Нет аккаунта? Зарегистрироваться", color = SoftPink, fontSize = 14.sp, modifier = Modifier.clickable { onRegisterClick() }.padding(8.dp))
        }
    }
}

@Composable
fun RegisterScreen(onBackClick: () -> Unit, onRegisterSuccess: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Box(modifier = Modifier.fillMaxSize().background(DarkBackground).padding(24.dp)) {
        Text("← Назад", color = SoftPink, fontSize = 16.sp, modifier = Modifier.align(Alignment.TopStart).clickable { onBackClick() }.padding(top = 16.dp))
        Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Создать аккаунт", fontFamily = FontFamily.Serif, fontSize = 36.sp, color = WhiteText, modifier = Modifier.padding(bottom = 32.dp))
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Твое имя", color = SoftPink) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink, unfocusedBorderColor = SoftPink.copy(alpha = 0.5f), focusedTextColor = WhiteText, unfocusedTextColor = WhiteText), modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), shape = RoundedCornerShape(16.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email", color = SoftPink) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink, unfocusedBorderColor = SoftPink.copy(alpha = 0.5f), focusedTextColor = WhiteText, unfocusedTextColor = WhiteText), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), shape = RoundedCornerShape(16.dp))
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Пароль", color = SoftPink) }, visualTransformation = PasswordVisualTransformation(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink, unfocusedBorderColor = SoftPink.copy(alpha = 0.5f), focusedTextColor = WhiteText, unfocusedTextColor = WhiteText), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp), shape = RoundedCornerShape(16.dp))
            Button(onClick = { onRegisterSuccess(email, password, name) }, colors = ButtonDefaults.buttonColors(containerColor = NeonPink), shape = RoundedCornerShape(50.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("ЗАРЕГИСТРИРОВАТЬСЯ", color = WhiteText, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
        }
    }
}