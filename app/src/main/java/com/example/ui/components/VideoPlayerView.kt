package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerView(
    streamUrl: String,
    title: String,
    isLive: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    autoLandscape: Boolean = false
) {
    val context = LocalContext.current
    
    // Handle back button to close the video player instead of exiting the App
    BackHandler(enabled = true) {
        onClose()
    }
    val activity = remember(context) { context.findActivity() }

    // State indicators
    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var showControls by remember { mutableStateOf(true) }
    var progressMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var bufferMs by remember { mutableLongStateOf(0L) }
    // Aspect Ratio options: "fit" (Aspect ratio keeping FIT), "16_9" (Fixed 16:9 ratio in center), "fill" (Aspect ratio FILL)
    var playerAspectRatioMode by remember { mutableStateOf("fit") }
    var isMuted by remember { mutableStateOf(false) }

    // Lock Screen to Landscape for Player view and hide system bars
    DisposableEffect(Unit) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        activity?.window?.let { window ->
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            activity?.requestedOrientation = if (autoLandscape) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
            activity?.window?.let { window ->
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Initialize ExoPlayer
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
            repeatMode = Player.REPEAT_MODE_OFF
        }
    }

    var isPlayerReleased by remember { mutableStateOf(false) }

    // Safely declare PlayerView early in remember to decouple player binding
    val playerView = remember {
        PlayerView(context).apply {
            useController = false
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }

    // React to stream input changes
    LaunchedEffect(streamUrl) {
        try {
            if (!isPlayerReleased) {
                Log.d("VideoPlayerView", "Streaming: $streamUrl")
                val mediaItem = MediaItem.fromUri(Uri.parse(streamUrl))
                exoPlayer.setMediaItem(mediaItem)
                exoPlayer.prepare()
                playbackError = null
            }
        } catch (e: Exception) {
            playbackError = "فشل في تشغيل هذا الرابط المباشر"
        }
    }

    // Attach Player Custom Listeners & safely bind PlayerView
    DisposableEffect(exoPlayer) {
        playerView.player = exoPlayer
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING
                if (state == Player.STATE_READY) {
                    try {
                        durationMs = exoPlayer.duration.coerceAtLeast(0L)
                    } catch (e: Exception) {
                        Log.e("VideoPlayerView", "Error updating duration", e)
                    }
                }
            }

            override fun onIsPlayingChanged(isPlayingChanged: Boolean) {
                isPlaying = isPlayingChanged
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.e("VideoPlayerView", "ExoPlayer Error Code: ${error.errorCode}", error)
                playbackError = "خطأ في تشغيل الرابط: تأكّد من كود التفعيل والاتصال بالشبكة."
                isBuffering = false
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            isPlayerReleased = true
            playerView.player = null
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Continuously monitor playback progress times
    LaunchedEffect(isPlaying) {
        while (isPlaying && !isPlayerReleased) {
            try {
                progressMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                bufferMs = exoPlayer.bufferedPosition.coerceAtLeast(0L)
            } catch (e: Exception) {
                break
            }
            delay(1000L)
        }
    }

    // Auto-hide controls timer
    LaunchedEffect(showControls) {
        if (showControls) {
            delay(4000L)
            showControls = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("cinematic_video_player")
    ) {
        // Player Container Component
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { showControls = !showControls }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { playerView },
                update = { view ->
                    view.resizeMode = when (playerAspectRatioMode) {
                        "fit" -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
                        "fill" -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL
                        else -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                },
                modifier = Modifier
                    .then(
                        if (playerAspectRatioMode == "16_9") {
                            Modifier.aspectRatio(16f / 9f)
                        } else {
                            Modifier.fillMaxSize()
                        }
                    )
            )
        }

        // Backdrop visual gradients to highlight controls when visible
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(animationSpec = tween(250)),
            exit = fadeOut(animationSpec = tween(250))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.7f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
            )
        }

        // Buffer Indicator Spinner
        if (isBuffering) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 4.dp,
                modifier = Modifier
                    .size(54.dp)
                    .align(Alignment.Center)
            )
        }

        // Playback Error alert card
        if (playbackError != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .padding(16.dp)
                    .align(Alignment.Center)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "تحذير",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = playbackError ?: "",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            try {
                                if (!isPlayerReleased) {
                                    exoPlayer.prepare()
                                    exoPlayer.play()
                                }
                            } catch (e: Exception) {
                                Log.e("VideoPlayerView", "Error on retry", e)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("إعادة المحاولة", color = Color.White)
                    }
                }
            }
        }

        // Overlay Interactive controls HUD
        AnimatedVisibility(
            visible = showControls,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        .testTag("player_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "رجوع",
                        tint = Color.White
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = title,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (isLive) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color.Red, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "بث مباشر (LIVE)",
                                color = Color.Red,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }

        // Bottom Controls HUD
        AnimatedVisibility(
            visible = showControls,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Sizing and scaling, forward and rewind buttons row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {
                                playerAspectRatioMode = when (playerAspectRatioMode) {
                                    "fit" -> "16_9"
                                    "16_9" -> "fill"
                                    else -> "fit"
                                }
                            },
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(
                                imageVector = when (playerAspectRatioMode) {
                                    "fit" -> Icons.Default.AspectRatio
                                    "16_9" -> Icons.Default.Tv
                                    else -> Icons.Default.Fullscreen
                                },
                                contentDescription = "أبعاد الفيديو",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = when (playerAspectRatioMode) {
                                "fit" -> "ملء شاشة"
                                "16_9" -> "نسبة 16:9"
                                else -> "تعبئة بالكامل"
                            },
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(24.dp))

                    IconButton(
                        onClick = {
                            try {
                                if (!isPlayerReleased) {
                                    val currentPos = exoPlayer.currentPosition
                                    exoPlayer.seekTo((currentPos - 10000).coerceAtLeast(0L))
                                }
                            } catch (e: Exception) {
                                Log.e("VideoPlayerView", "Error seeking backward", e)
                            }
                        },
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FastRewind,
                            contentDescription = "تراجع 10 ثوان",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(24.dp))

                    IconButton(
                        onClick = {
                            try {
                                if (!isPlayerReleased) {
                                    if (isPlaying) exoPlayer.pause() else exoPlayer.play()
                                }
                            } catch (e: Exception) {
                                Log.e("VideoPlayerView", "Error on play/pause toggle", e)
                            }
                        },
                        modifier = Modifier
                            .size(56.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .testTag("player_play_pause")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "تشغيل/إيقاف مؤقت",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(24.dp))

                    IconButton(
                        onClick = {
                            try {
                                if (!isPlayerReleased) {
                                    val currentPos = exoPlayer.currentPosition
                                    exoPlayer.seekTo((currentPos + 15000).coerceAtMost(durationMs))
                                }
                            } catch (e: Exception) {
                                Log.e("VideoPlayerView", "Error seeking forward", e)
                            }
                        },
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FastForward,
                            contentDescription = "تقديم 15 ثانية",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(24.dp))

                    IconButton(
                        onClick = {
                            try {
                                if (!isPlayerReleased) {
                                    val currVol = exoPlayer.volume
                                    val nextVol = if (currVol > 0f) 0f else 1f
                                    exoPlayer.volume = nextVol
                                    isMuted = nextVol == 0f
                                }
                            } catch (e: Exception) {
                                Log.e("VideoPlayerView", "Error toggling volume", e)
                            }
                        },
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                            contentDescription = "كتم الصوت",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Progress Bar tracker (Only draw if NOT live streaming!)
                if (!isLive && durationMs > 0) {
                    Column {
                        Slider(
                            value = progressMs.toFloat(),
                            onValueChange = { floatVal ->
                                progressMs = floatVal.toLong()
                                try {
                                    if (!isPlayerReleased) {
                                        exoPlayer.seekTo(progressMs)
                                    }
                                } catch (e: Exception) {
                                    Log.e("VideoPlayerView", "Error from slider seek", e)
                                }
                            },
                            valueRange = 0f..durationMs.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatTime(progressMs),
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = formatTime(durationMs),
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

// Locate matching host activity programmatically
fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

// Convert Ms to elegant digital string
private fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    val seconds = totalSeconds % 60
    val minutes = (totalSeconds / 60) % 60
    val hours = totalSeconds / 3600
    return if (hours > 0) {
        String.format("%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
