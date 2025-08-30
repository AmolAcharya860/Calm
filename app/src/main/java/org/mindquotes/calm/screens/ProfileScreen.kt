package org.mindquotes.calm.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, onBackClick: () -> Unit) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
    val profileUrl = prefs.getString("profile_url", null)
    val email = prefs.getString("email", null)
    val name = prefs.getString("name", null)
    Scaffold(
        topBar = {
          CenterAlignedTopAppBar(
              title = { Text(email.toString()) },
              actions = {
                  IconButton(onClick = { onBackClick }) {
                      Icon(imageVector = Icons.Default.Cancel, contentDescription = "Back")
                  }
              }
          )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = rememberAsyncImagePainter(profileUrl),
                contentDescription = "Profile Picture",
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = ("Hi, $name"),
                style = MaterialTheme.typography.headlineMedium
            )

            Button(
                onClick = {
                    logoutUser(context) {
                        navController.navigate("login") {
                            popUpTo("noteScreen") { inclusive = true }
                        }
                    }
                },
                modifier = Modifier
                    .padding(top = 32.dp)
                ) {
                Text("Logout")
            }
        }
    }
}

fun logoutUser(context: Context, onLoggedOut: () -> Unit) {
    val auth = FirebaseAuth.getInstance()

    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken(context.getString(org.mindquotes.calm.R.string.default_web_client_id))
        .requestEmail()
        .build()
    val googleSignInClient = GoogleSignIn.getClient(context, gso)

    // Firebase sign out
    auth.signOut()

    // Google sign out
    googleSignInClient.signOut().addOnCompleteListener {
        // Clear preferences
        val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()

        Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show()

        onLoggedOut()
    }
}
