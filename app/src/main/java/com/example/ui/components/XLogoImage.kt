package com.example.ui.components

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.repository.KeyboardPreferences
import java.io.File

object LogoManager {
    fun saveCustomLogoFromUri(context: Context, sourceUri: Uri): String? {
        return try {
            val destFile = File(context.filesDir, "custom_x_logo.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            destFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun removeCustomLogo(context: Context) {
        try {
            val destFile = File(context.filesDir, "custom_x_logo.jpg")
            if (destFile.exists()) {
                destFile.delete()
            }
        } catch (_: Exception) {}
        val prefs = KeyboardPreferences(context)
        prefs.customLogoUri = ""
    }
}

@Composable
fun XLogoImage(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    contentDescription: String = "X-KEYBOARD Logo",
    customUri: String? = null
) {
    val context = LocalContext.current
    val prefs = remember { KeyboardPreferences(context) }
    val uriToUse = customUri ?: prefs.customLogoUri

    val model: Any = when {
        !uriToUse.isNullOrBlank() && File(uriToUse).exists() -> File(uriToUse)
        !uriToUse.isNullOrBlank() -> Uri.parse(uriToUse)
        else -> R.drawable.x_keyboard_logo
    }

    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier.clip(shape),
        error = painterResource(id = R.drawable.x_keyboard_logo),
        fallback = painterResource(id = R.drawable.x_keyboard_logo)
    )
}
