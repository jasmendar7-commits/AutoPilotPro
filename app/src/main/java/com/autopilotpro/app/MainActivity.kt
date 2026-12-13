package com.autopilotpro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AutoPilotApp() }
    }
}

@Composable
fun AutoPilotApp() {
    val auth = remember { FirebaseAuth.getInstance() }
    var signedIn by remember { mutableStateOf(auth.currentUser != null) }
    var signup by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = darkColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF60A5FA))) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (signedIn) {
                Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.AccountCircle, null, Modifier.size(76.dp), tint = MaterialTheme.colorScheme.primary)
                    Text("Your Profile", style = MaterialTheme.typography.headlineMedium)
                    Text(auth.currentUser?.displayName ?: "AutoPilot User")
                    Text(auth.currentUser?.email ?: "")
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = { auth.signOut(); signedIn = false }) {
                        Icon(Icons.Default.Logout, null); Spacer(Modifier.width(8.dp)); Text("Logout")
                    }
                }
            } else {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(52.dp))
                    Text("AutoPilot Pro", style = MaterialTheme.typography.headlineLarge)
                    Text(if (signup) "Create your account" else "Welcome back")
                    Spacer(Modifier.height(24.dp))
                    if (signup) OutlinedTextField(fullName, { fullName = it }, label = { Text("Full name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(email, { email = it }, label = { Text("Email address") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(password, { password = it }, label = { Text("Password (6+ characters)") },
                        visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    Button(enabled = !busy, modifier = Modifier.fillMaxWidth(), onClick = {
                        if (email.isBlank() || password.length < 6 || (signup && fullName.isBlank())) {
                            message = "Enter valid details. Password must contain at least 6 characters."
                        } else scope.launch {
                            busy = true; message = ""
                            try {
                                if (signup) {
                                    val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
                                    val profile = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                                        .setDisplayName(fullName.trim()).build()
                                    result.user?.updateProfile(profile)?.await()
                                    result.user?.sendEmailVerification()?.await()
                                    auth.signOut()
                                    signup = false
                                    message = "Account created. Verify your email, then log in."
                                } else {
                                    auth.signInWithEmailAndPassword(email.trim(), password).await()
                                    signedIn = true
                                }
                            } catch (e: Exception) { message = e.localizedMessage ?: "Authentication failed. Check Firebase setup." }
                            finally { busy = false }
                        }
                    }) { if (busy) CircularProgressIndicator(Modifier.size(20.dp)) else Text(if (signup) "Create account" else "Login") }
                    TextButton(onClick = { signup = !signup; message = "" }) {
                        Text(if (signup) "Already registered? Login" else "Create a new account")
                    }
                    if (!signup) TextButton(onClick = {
                        if (email.isBlank()) message = "Enter your email first."
                        else scope.launch { try { auth.sendPasswordResetEmail(email.trim()).await(); message = "Password reset email sent." }
                            catch (e: Exception) { message = e.localizedMessage ?: "Could not send reset email." } }
                    }) { Text("Forgot password?") }
                    if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(16.dp))
                    Text("Google sign-in will be added after OAuth/Firebase setup.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
