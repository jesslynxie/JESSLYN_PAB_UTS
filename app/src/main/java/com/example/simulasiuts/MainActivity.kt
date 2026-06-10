package com.example.simulasiuts

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.mimeTypes
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.simulasiuts.ui.theme.SimulasiUTSTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

enum class Screen {
    SPLASH, LOGIN, DASHBOARD, EDIT_PROFILE
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SimulasiUTSTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    var currentScreen by remember { mutableStateOf(Screen.SPLASH) }
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE) }

    // User Data State
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    
    var fullName by remember { mutableStateOf(prefs.getString("fullName", "Jesslyn") ?: "Jesslyn") }
    var username by remember { mutableStateOf(prefs.getString("username", "admin") ?: "admin") }
    var city by remember { mutableStateOf(prefs.getString("city", "Medan") ?: "Medan") }
    var birthDate by remember { mutableStateOf(prefs.getString("birthDate", "8/6/1996") ?: "8/6/1996") }
    var gender by remember { mutableStateOf(prefs.getString("gender", "Perempuan") ?: "Perempuan") }
    var hobbies by remember { mutableStateOf(prefs.getString("hobbies", "Programming, Desain Web") ?: "Programming, Desain Web") }
    var bio by remember { mutableStateOf(prefs.getString("bio", "Full Stack Developer") ?: "Full Stack Developer") }
    
    val savedUriString = prefs.getString("imageUri", null)
    var imageUri by remember { mutableStateOf(savedUriString?.let { Uri.parse(it) }) }

    val saveData = {
        prefs.edit().apply {
            putString("fullName", fullName)
            putString("username", username)
            putString("city", city)
            putString("birthDate", birthDate)
            putString("gender", gender)
            putString("hobbies", hobbies)
            putString("bio", bio)
            putString("imageUri", imageUri?.toString())
            apply()
        }
    }

    when (currentScreen) {
        Screen.SPLASH -> {
            SplashScreen(onTimeout = { currentScreen = Screen.LOGIN })
        }
        Screen.LOGIN -> {
            LoginScreen(
                username = usernameInput,
                onUsernameChange = { usernameInput = it },
                password = passwordInput,
                onPasswordChange = { passwordInput = it },
                onLogin = {
                    if (usernameInput == "admin" && passwordInput == "admin") {
                        currentScreen = Screen.DASHBOARD
                        Toast.makeText(context, "Login Successful!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Invalid Credentials", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
        Screen.DASHBOARD -> {
            DashboardScreen(
                fullName = fullName,
                username = username,
                city = city,
                birthDate = birthDate,
                gender = gender,
                hobbies = hobbies,
                bio = bio,
                imageUri = imageUri,
                onEditClick = { currentScreen = Screen.EDIT_PROFILE },
                onLogout = {
                    usernameInput = ""
                    passwordInput = ""
                    currentScreen = Screen.LOGIN
                }
            )
        }
        Screen.EDIT_PROFILE -> {
            EditProfileScreen(
                name = fullName, onNameChange = { fullName = it },
                username = username, onUsernameChange = { username = it },
                city = city, onCityChange = { city = it },
                birthDate = birthDate, onBirthDateChange = { birthDate = it },
                gender = gender, onGenderChange = { gender = it },
                hobbies = hobbies, onHobbiesChange = { hobbies = it },
                bio = bio, onBioChange = { bio = it },
                imageUri = imageUri, onImagePick = { imageUri = it },
                onSave = { 
                    if (fullName.isBlank() || username.isBlank() || city.isBlank() || 
                        birthDate.isBlank() || hobbies.isBlank() || bio.isBlank()) {
                        Toast.makeText(context, "Semua data harus diisi!", Toast.LENGTH_SHORT).show()
                    } else {
                        saveData()
                        currentScreen = Screen.DASHBOARD 
                    }
                }
            )
        }
    }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2D235C)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1E1645)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "24SI3",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "24 SI 3 UTS",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun LoginScreen(
    username: String, onUsernameChange: (String) -> Unit,
    password: String, onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Login UTS",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        TextField(
            value = username,
            onValueChange = onUsernameChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Username") },
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedIndicatorColor = Color.LightGray,
                focusedIndicatorColor = Color.Gray
            )
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        TextField(
            value = password,
            onValueChange = onPasswordChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedIndicatorColor = Color.LightGray,
                focusedIndicatorColor = Color.Gray
            )
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onLogin,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
            shape = MaterialTheme.shapes.extraSmall
        ) {
            Text("LOGIN", color = Color.Black)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    fullName: String, username: String, city: String, birthDate: String,
    gender: String, hobbies: String, bio: String, imageUri: Uri?,
    onEditClick: () -> Unit,
    onLogout: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2196F3)),
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = null, tint = Color.White)
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Edit Profile") },
                            onClick = { showMenu = false; onEditClick() }
                        )
                        DropdownMenuItem(
                            text = { Text("Logout") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, null) },
                            onClick = { showMenu = false; onLogout() }
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Welcome, $fullName!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 24.dp)
            )
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0E0E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (imageUri != null) {
                            AsyncImage(
                                model = imageUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Default.Person, null, modifier = Modifier.size(80.dp), tint = Color.Gray)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    DashboardInfoRow("Nama Lengkap", fullName)
                    DashboardInfoRow("Username", username)
                    DashboardInfoRow("Tempat Lahir", city)
                    DashboardInfoRow("Tanggal Lahir", birthDate)
                    DashboardInfoRow("Jenis Kelamin", gender)
                    DashboardInfoRow("Hobi", hobbies)
                    DashboardInfoRow("Bio", bio)
                }
            }
        }
    }
}

@Composable
fun DashboardInfoRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, color = Color.Gray, fontSize = 14.sp)
        Text(value, color = Color.DarkGray, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    name: String, onNameChange: (String) -> Unit,
    username: String, onUsernameChange: (String) -> Unit,
    city: String, onCityChange: (String) -> Unit,
    birthDate: String, onBirthDateChange: (String) -> Unit,
    gender: String, onGenderChange: (String) -> Unit,
    hobbies: String, onHobbiesChange: (String) -> Unit,
    bio: String, onBioChange: (String) -> Unit,
    imageUri: Uri?, onImagePick: (Uri?) -> Unit,
    onSave: () -> Unit
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> onImagePick(uri) }
    )

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val sdf = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
                        onBirthDateChange(sdf.format(Date(it)))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("CANCEL") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Edit Profile",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 16.dp)
            )
            
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(Color(0xFFF5F5F5))
                    .dragAndDropTarget(
                        shouldStartDragAndDrop = { event ->
                            event.mimeTypes().contains("image/*") || 
                            event.mimeTypes().contains("text/uri-list")
                        },
                        target = object : DragAndDropTarget {
                            override fun onDrop(event: DragAndDropEvent): Boolean {
                                val androidEvent = event.toAndroidDragEvent()
                                val clipData = androidEvent.clipData
                                if (clipData != null && clipData.itemCount > 0) {
                                    val uri = clipData.getItemAt(0).uri
                                    if (uri != null) {
                                        onImagePick(uri)
                                        return true
                                    }
                                }
                                return false
                            }
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    AsyncImage(model = imageUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Icon(Icons.Default.Person, null, modifier = Modifier.size(80.dp), tint = Color.Gray)
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
                shape = MaterialTheme.shapes.extraSmall
            ) {
                Text("CHANGE IMAGE", color = Color.Black, fontSize = 12.sp)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            ProfileTextField(value = name, onValueChange = onNameChange, placeholder = "Nama")
            Spacer(modifier = Modifier.height(12.dp))
            ProfileTextField(value = username, onValueChange = onUsernameChange, placeholder = "Username")
            Spacer(modifier = Modifier.height(12.dp))
            ProfileTextField(value = city, onValueChange = onCityChange, placeholder = "Tempat Lahir")
            Spacer(modifier = Modifier.height(12.dp))
            
            Box(modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }) {
                ProfileTextField(value = birthDate, onValueChange = {}, readOnly = true, enabled = false, placeholder = "Tanggal Lahir")
            }
            
            Spacer(modifier = Modifier.height(12.dp))

            // Gender Selection
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Jenis Kelamin", color = Color.Gray, fontSize = 14.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = gender == "Laki-laki",
                        onClick = { onGenderChange("Laki-laki") },
                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF00BCD4))
                    )
                    Text("Laki-laki", modifier = Modifier.padding(end = 16.dp))
                    RadioButton(
                        selected = gender == "Perempuan",
                        onClick = { onGenderChange("Perempuan") },
                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF00BCD4))
                    )
                    Text("Perempuan")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            ProfileTextField(value = hobbies, onValueChange = onHobbiesChange, placeholder = "Hobi")
            Spacer(modifier = Modifier.height(12.dp))
            ProfileTextField(value = bio, onValueChange = onBioChange, placeholder = "Bio")
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF66BB6A)),
                shape = MaterialTheme.shapes.extraSmall
            ) {
                Text("SAVE PROFILE", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ProfileTextField(value: String, onValueChange: (String) -> Unit, placeholder: String = "", readOnly: Boolean = false, enabled: Boolean = true) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        readOnly = readOnly,
        enabled = enabled,
        placeholder = { Text(placeholder, color = Color.Gray) },
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = Color.Transparent,
            focusedContainerColor = Color.Transparent,
            unfocusedIndicatorColor = Color.LightGray,
            focusedIndicatorColor = Color(0xFF00BCD4),
            disabledContainerColor = Color.Transparent,
            disabledIndicatorColor = Color.LightGray,
            disabledTextColor = Color.Black
        )
    )
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    SimulasiUTSTheme {
        MainApp()
    }
}
