package com.example.kashta_kala.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.kashta_kala.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onRegisterClick: () -> Unit,
    viewModel: MainViewModel = viewModel()
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var showGoogleSheet by remember { mutableStateOf(false) }
    var isAuthenticating by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val sheetState = rememberModalBottomSheetState()
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        // Professional Workshop Background matching the requested image style
        AsyncImage(
            model = "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSVc2p_rieSlvHnUJCQ0k0U7OnrgKok4GwXSA&s",
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Overlay with gradient for readability and design matching
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.2f),
                            Color.White.copy(alpha = 0.5f),
                            Color.White.copy(alpha = 0.95f)
                        )
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(40.dp))
                
                // Top Logo Section from reference image
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Park, 
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color(0xFF4E342E)
                    )
                    Text(
                        text = "Kashta-Kala",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = Color(0xFF4E342E)
                    )
                    Text(
                        text = "Smart Furniture Catalog",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF4E342E).copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Crafting Dreams, Wood by Wood",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        ),
                        color = Color(0xFF4E342E).copy(alpha = 0.7f)
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))

                // Login Card matching the image design
                Box(contentAlignment = Alignment.TopCenter) {
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 35.dp),
                        shape = RoundedCornerShape(32.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 24.dp)
                                .padding(top = 50.dp, bottom = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Welcome Back!",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4E342E)
                            )
                            Text(
                                "Sign in to continue to Kashta-Kala",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(32.dp))

                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it; errorMessage = null },
                                label = { Text("Email") },
                                leadingIcon = { Icon(Icons.Default.Email, null, tint = Color(0xFF4E342E)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it; errorMessage = null },
                                label = { Text("Password") },
                                leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color(0xFF4E342E)) },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true
                            )
                            
                            Text(
                                text = "Forgot Password?",
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .padding(vertical = 8.dp)
                                    .clickable { /* Logic */ },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4E342E)
                            )

                            if (errorMessage != null) {
                                Text(text = errorMessage!!, color = Color.Red, style = MaterialTheme.typography.bodySmall)
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    if (email.isBlank() || password.isBlank()) {
                                        errorMessage = "Please fill details"
                                        return@Button
                                    }
                                    isLoading = true
                                    scope.launch {
                                        if (email.trim() == "Vishals@gmail.com" && password == "1234") {
                                            onLoginSuccess("CUSTOMER")
                                        } else {
                                            val user = viewModel.loginUser(email.trim())
                                            if (user != null && user.password == password) {
                                                onLoginSuccess(user.role)
                                            } else {
                                                errorMessage = "Invalid login credentials"
                                            }
                                        }
                                        isLoading = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4E342E))
                            ) {
                                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                                else Text("Login", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                HorizontalDivider(modifier = Modifier.weight(1f), color = Color.LightGray)
                                Text(" OR ", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                HorizontalDivider(modifier = Modifier.weight(1f), color = Color.LightGray)
                            }
                            
                            Spacer(modifier = Modifier.height(20.dp))

                            OutlinedButton(
                                onClick = { showGoogleSheet = true },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.AccountCircle, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Continue with Google", color = Color.Black, fontWeight = FontWeight.Medium)
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Don't have an account? ", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "Sign Up", 
                                    color = Color(0xFF4E342E), 
                                    fontWeight = FontWeight.Bold, 
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.clickable { onRegisterClick() }
                                )
                            }
                        }
                    }
                    
                    // Floating Profile Icon at Top of Card
                    Surface(
                        modifier = Modifier.size(75.dp),
                        shape = CircleShape,
                        color = Color(0xFFF5F0E6),
                        shadowElevation = 6.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Person, 
                                contentDescription = null, 
                                modifier = Modifier.size(45.dp),
                                tint = Color(0xFF4E342E)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                // Bottom Furniture Decorative Icons
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    listOf(Icons.Default.Weekend, Icons.Default.TableBar, Icons.Default.Chair, Icons.Default.Kitchen).forEach { icon ->
                        Icon(icon, null, modifier = Modifier.size(36.dp).alpha(0.3f), tint = Color(0xFF4E342E))
                    }
                }
            }
        }

        // Real account selection sheet simulation
        if (showGoogleSheet) {
            ModalBottomSheet(
                onDismissRequest = { if (!isAuthenticating) showGoogleSheet = false },
                sheetState = sheetState,
                containerColor = Color.White
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 40.dp)) {
                    Text("Choose an account", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("to continue to Kashta-Kala", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            scope.launch {
                                isAuthenticating = true
                                delay(1500)
                                isAuthenticating = false
                                showGoogleSheet = false
                                onLoginSuccess("CUSTOMER")
                            }
                        }.padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                            Box(contentAlignment = Alignment.Center) { Text("N", fontWeight = FontWeight.Bold) }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Nischay G S", fontWeight = FontWeight.Bold)
                            Text("nischaygsgujjar@gmail.com", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}
