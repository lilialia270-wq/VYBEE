package com.example.vybee

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.vybee.ui.theme.*

data class User(val id: Int, val name: String, val age: Int, val price: Int, val style: String, val bio: String)
data class Notification(val id: Long, val title: String, val message: String, val isRead: Boolean = false)

var globalUserName by mutableStateOf("vbrz")
var globalUserAge by mutableStateOf(23)
var globalUserBio by mutableStateOf("сорцдфмрмдр")
var globalUserInterests by mutableStateOf(listOf("мрдцрм", "котики", "аниме"))
var globalUserImage by mutableStateOf<Uri?>(null)

@Composable
fun HomeScreen(db: DatabaseHelper, onLogout: () -> Unit, onEditProfileClick: () -> Unit, onAiClick: () -> Unit) {
    var balance by remember { mutableStateOf(500) }
    var selectedTab by remember { mutableStateOf(0) }
    var currentPrice by remember { mutableStateOf(db.getMyPrice()) }
    var canClaim by remember { mutableStateOf(db.canClaimBonus()) } // Проверка бонуса

    val notifications = remember { mutableStateListOf(
        Notification(1, "🎁 Ежедневный подарок!", "Зайди на главную и забери 1000 VYBE."),
        Notification(2, "💌 Новый запрос", "Пользователь @anna приняла твой запрос.")
    )}
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val mockUsers = listOf(
        User(1, "vbrz", 23, 600, "Сатина и шерсть", "сорцдфмрмдр"),
        User(2, "anna", 21, 850, "Минимализм", "люблю кофе и книги"),
        User(3, "mike", 25, 400, "Стритвир", "ищу приключения")
    )

    LaunchedEffect(Unit) { currentPrice = db.getMyPrice() }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = CardBackground, contentColor = NeonPink, tonalElevation = 8.dp) {
                NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 }, icon = { Icon(Icons.Default.Home, contentDescription = null) }, label = { Text("Главная", fontSize = 10.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = NeonPink, selectedTextColor = NeonPink, unselectedIconColor = SoftPink, unselectedTextColor = SoftPink, indicatorColor = DarkBackground))
                NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 }, icon = { Icon(Icons.Default.Favorite, contentDescription = null) }, label = { Text("Лента", fontSize = 10.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = NeonPink, selectedTextColor = NeonPink, unselectedIconColor = SoftPink, unselectedTextColor = SoftPink, indicatorColor = DarkBackground))
                NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 }, icon = { BadgedBox(badge = { if (notifications.any { !it.isRead }) Badge { Text(notifications.count { !it.isRead }.toString()) } }) { Icon(Icons.Default.Notifications, contentDescription = null) } }, label = { Text("Уведомления", fontSize = 10.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = NeonPink, selectedTextColor = NeonPink, unselectedIconColor = SoftPink, unselectedTextColor = SoftPink, indicatorColor = DarkBackground))
                NavigationBarItem(selected = selectedTab == 3, onClick = { selectedTab = 3 }, icon = { Icon(Icons.Default.Person, contentDescription = null) }, label = { Text("Профиль", fontSize = 10.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = NeonPink, selectedTextColor = NeonPink, unselectedIconColor = SoftPink, unselectedTextColor = SoftPink, indicatorColor = DarkBackground))
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(colors = listOf(DarkBackground, Color(0xFF1E131C), DarkBackground))).padding(innerPadding)) {
            when (selectedTab) {
                0 -> MainTab(
                    balance = balance,
                    price = currentPrice,
                    canClaimBonus = canClaim,
                    onBonusClick = {
                        if (db.claimBonus()) {
                            balance += 1000
                            canClaim = false
                            notifications.add(0, Notification(System.currentTimeMillis(), "🎁 Бонус получен!", "Вы забрали 1000 VYBE."))
                        }
                    },
                    onAiClick = onAiClick
                )
                1 -> FeedTab(users = mockUsers, onSendRequest = { user ->
                    if (balance >= user.price) { balance -= user.price; notifications.add(0, Notification(System.currentTimeMillis(), "📨 Запрос отправлен", "Вы отправили запрос @${user.name}.")) }
                    else { errorMessage = "Недостаточно средств! Ваш баланс: $balance VYBE."; showError = true }
                })
                2 -> NotificationsTab(notifications = notifications, onMarkAllRead = { for (i in notifications.indices) notifications[i] = notifications[i].copy(isRead = true) })
                3 -> ProfileTab(balance = balance, onEditClick = onEditProfileClick, onLogout = onLogout)
            }
            if (showError) { AlertDialog(onDismissRequest = { showError = false }, title = { Text("Ошибка", color = WhiteText) }, text = { Text(errorMessage, color = SoftPink) }, confirmButton = { TextButton(onClick = { showError = false }) { Text("ОК", color = NeonPink) } }, containerColor = CardBackground) }
        }
    }
}

@Composable
fun MainTab(balance: Int, price: Int, canClaimBonus: Boolean, onBonusClick: () -> Unit, onAiClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("VYBEE ♡", fontFamily = FontFamily.Serif, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = NeonPink)
            Surface(color = CardBackground, shape = RoundedCornerShape(50.dp), border = androidx.compose.foundation.BorderStroke(1.dp, NeonPink.copy(alpha = 0.5f))) {
                Text("Баланс: $balance VYBE", color = WhiteText, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
        Text("ТВОЯ ТЕКУЩАЯ ЦЕННОСТЬ", color = SoftPink, fontSize = 14.sp, letterSpacing = 2.sp)

        // Цена теперь не наезжает (уменьшен шрифт, maxLines)
        Text(
            text = "$price VYBE",
            fontFamily = FontFamily.Serif,
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = WhiteText,
            modifier = Modifier.fillMaxWidth(),
            maxLines = 1
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onAiClick, colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent), border = androidx.compose.foundation.BorderStroke(1.dp, NeonPink), shape = RoundedCornerShape(50.dp), modifier = Modifier.fillMaxWidth()) {
            Text("📸 УЗНАТЬ ЦЕНУ ЗАНОВО (ИИ)", color = NeonPink)
        }

        Spacer(modifier = Modifier.height(24.dp))
        Card(colors = CardDefaults.cardColors(containerColor = CardBackground), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Ежедневный бонус", color = WhiteText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("+ 1000 VYBE", color = NeonPink, fontSize = 32.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))

                // Кнопка блокируется, если бонус уже взят сегодня
                Button(
                    onClick = onBonusClick,
                    enabled = canClaimBonus,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canClaimBonus) NeonPink else CardBackground,
                        disabledContainerColor = CardBackground
                    ),
                    border = if (!canClaimBonus) androidx.compose.foundation.BorderStroke(1.dp, SoftPink.copy(alpha = 0.3f)) else null,
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text(
                        text = if (canClaimBonus) "ЗАБРАТЬ БОНУС" else "БОНУС ПОЛУЧЕН ДО ЗАВТРА",
                        color = if (canClaimBonus) WhiteText else SoftPink,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun FeedTab(users: List<User>, onSendRequest: (User) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Лента VYBEE", fontFamily = FontFamily.Serif, fontSize = 32.sp, color = WhiteText, modifier = Modifier.padding(bottom = 16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(users) { user ->
                Card(colors = CardDefaults.cardColors(containerColor = CardBackground), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(Brush.linearGradient(listOf(NeonPink, PurpleNeon))), contentAlignment = Alignment.Center) { Text(user.name.take(1).uppercase(), color = WhiteText, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column { Text("${user.name}, ${user.age}", color = WhiteText, fontSize = 20.sp, fontWeight = FontWeight.Bold); Text("Цена: ${user.price} VYBE", color = NeonPink, fontSize = 14.sp) }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Стиль: ${user.style}", color = SoftPink, fontSize = 14.sp)
                        Text(user.bio, color = WhiteText.copy(alpha = 0.7f), fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { onSendRequest(user) }, colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent), border = androidx.compose.foundation.BorderStroke(1.dp, NeonPink), shape = RoundedCornerShape(50.dp), modifier = Modifier.fillMaxWidth()) { Text("Отправить запрос (${user.price} VYBE)", color = NeonPink) }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsTab(notifications: List<Notification>, onMarkAllRead: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Уведомления", fontFamily = FontFamily.Serif, fontSize = 32.sp, color = WhiteText)
            TextButton(onClick = onMarkAllRead) { Text("Прочитать все", color = NeonPink, fontSize = 14.sp) }
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(notifications) { notif ->
                Card(colors = CardDefaults.cardColors(containerColor = if (notif.isRead) CardBackground.copy(alpha = 0.5f) else CardBackground), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) { Text(notif.title, color = if (notif.isRead) SoftPink else NeonPink, fontWeight = FontWeight.Bold); Text(notif.message, color = if (notif.isRead) WhiteText.copy(alpha = 0.5f) else SoftPink, fontSize = 14.sp) }
                }
            }
        }
    }
}

@Composable
fun ProfileTab(balance: Int, onEditClick: () -> Unit, onLogout: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Мой профиль", fontFamily = FontFamily.Serif, fontSize = 32.sp, color = WhiteText, modifier = Modifier.padding(bottom = 24.dp))
        Box(modifier = Modifier.size(100.dp).clip(CircleShape).background(if (globalUserImage == null) Brush.linearGradient(listOf(SoftPink, NeonPink)) else Brush.linearGradient(listOf(CardBackground, CardBackground))), contentAlignment = Alignment.Center) {
            if (globalUserImage != null) { AsyncImage(model = globalUserImage, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) } else { Icon(Icons.Default.Person, contentDescription = null, tint = WhiteText, modifier = Modifier.size(50.dp)) }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("$globalUserName, $globalUserAge", color = WhiteText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Баланс: $balance VYBE", color = NeonPink, fontSize = 16.sp, modifier = Modifier.padding(top = 4.dp))

        Spacer(modifier = Modifier.height(16.dp))
        Card(colors = CardDefaults.cardColors(containerColor = CardBackground), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) { Column(modifier = Modifier.padding(16.dp)) { Text("О себе", color = SoftPink, fontSize = 12.sp); Text(globalUserBio, color = WhiteText, fontSize = 16.sp, modifier = Modifier.padding(top = 4.dp)) } }
        Spacer(modifier = Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = CardBackground), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Интересы", color = SoftPink, fontSize = 12.sp)
                Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    globalUserInterests.forEach { interest -> Surface(color = DarkBackground, shape = RoundedCornerShape(50.dp), border = androidx.compose.foundation.BorderStroke(1.dp, SoftPink)) { Text(interest, color = WhiteText, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) } }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onEditClick, colors = ButtonDefaults.buttonColors(containerColor = NeonPink), shape = RoundedCornerShape(50.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Редактировать профиль", color = WhiteText, fontWeight = FontWeight.Bold) }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onLogout, colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent), border = androidx.compose.foundation.BorderStroke(1.dp, NeonPink), shape = RoundedCornerShape(50.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Выйти из аккаунта", color = NeonPink) }
    }
}