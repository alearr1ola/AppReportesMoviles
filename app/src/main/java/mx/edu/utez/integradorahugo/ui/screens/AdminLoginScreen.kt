package mx.edu.utez.integradorahugo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import mx.edu.utez.integradorahugo.ui.theme.Azul
import mx.edu.utez.integradorahugo.viewmodel.ReporteViewModel

@Composable
fun AdminLoginScreen(viewModel: ReporteViewModel, onListo: () -> Unit, onVolver: () -> Unit) {
    val context = LocalContext.current
    var correo by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth().background(Azul).statusBarsPadding().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar", tint = Color.White)
            }
            Text("Acceso de administrador", color = Color.White, style = MaterialTheme.typography.titleLarge)
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Text("Aquí llegan los reportes de la comunidad para darles seguimiento.")

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            )
            OutlinedTextField(
                value = codigo,
                onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) codigo = it },
                label = { Text("Código de 6 dígitos") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth()
            )

            Text(viewModel.mensaje, color = Color.Red)

            Button(
                onClick = { viewModel.entrarAdmin(context, correo, codigo, onListo) },
                enabled = correo.contains("@") && codigo.length == 6,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Entrar")
            }
        }
    }
}
