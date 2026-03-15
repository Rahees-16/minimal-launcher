package com.rahees.minimallauncher

import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            LauncherScreen()
        }
    }
}

data class AppInfo(
    val label: String,
    val packageName: String,
    val icon: ImageBitmap?,
    val isInstalled: Boolean
)

private val launcherApps = listOf(
    "Gmail" to "com.google.android.gm",
    "WhatsApp" to "com.whatsapp",
    "PhonePe" to "com.phonepe.app",
    "Paytm" to "net.one97.paytm",
)

@Composable
fun LauncherScreen() {
    val context = LocalContext.current
    val pm = context.packageManager

    val apps = remember {
        launcherApps.map { (label, pkg) ->
            try {
                val drawable = pm.getApplicationIcon(pkg)
                AppInfo(label, pkg, drawable.toBitmap().asImageBitmap(), true)
            } catch (_: PackageManager.NameNotFoundException) {
                AppInfo(label, pkg, null, false)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Clock at top
        ClockSection(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 120.dp)
        )

        // Dock at bottom
        DockSection(
            apps = apps,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 80.dp)
        )
    }
}

@Composable
fun ClockSection(modifier: Modifier = Modifier) {
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()
            val delayUntilNextMinute = 60_000L - (now % 60_000L)
            delay(delayUntilNextMinute)
            currentTime = System.currentTimeMillis()
        }
    }

    val dateTime = remember(currentTime) { LocalDateTime.now() }
    val context = LocalContext.current
    val is24Hour = android.text.format.DateFormat.is24HourFormat(context)

    val timeText = remember(currentTime, is24Hour) {
        val pattern = if (is24Hour) "HH:mm" else "hh:mm a"
        dateTime.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }

    val dateText = remember(currentTime) {
        dateTime.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()))
    }

    val shadowStyle = Shadow(
        color = Color.Black.copy(alpha = 0.5f),
        offset = Offset(1f, 1f),
        blurRadius = 4f
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = timeText,
            style = TextStyle(
                fontSize = 48.sp,
                fontWeight = FontWeight.Light,
                color = Color.White,
                shadow = shadowStyle
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = dateText,
            style = TextStyle(
                fontSize = 16.sp,
                color = Color.White,
                shadow = shadowStyle
            )
        )
    }
}

@Composable
fun DockSection(apps: List<AppInfo>, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(32.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        apps.forEach { app ->
            AppIcon(
                app = app,
                onClick = { launchApp(context, app) }
            )
        }
    }
}

@Composable
fun AppIcon(app: AppInfo, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .alpha(if (app.isInstalled) 1f else 0.3f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                modifier = Modifier.size(48.dp)
            )
        } else {
            // Placeholder for uninstalled apps
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        Color.White.copy(alpha = 0.2f),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.label.first().toString(),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = app.label,
            style = TextStyle(
                fontSize = 12.sp,
                color = Color.White,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.5f),
                    offset = Offset(1f, 1f),
                    blurRadius = 4f
                )
            ),
            textAlign = TextAlign.Center
        )
    }
}

private fun launchApp(context: Context, app: AppInfo) {
    val intent = context.packageManager.getLaunchIntentForPackage(app.packageName)
    if (intent != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "App not installed", Toast.LENGTH_SHORT).show()
    }
}
