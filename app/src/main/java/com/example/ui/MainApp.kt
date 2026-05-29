package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.*
import com.example.ui.components.VideoPlayerView
import com.example.ui.theme.*
import kotlinx.coroutines.delay

// Helper method to retrieve activity from compose context context safely
private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return ctx as? Activity
}

@Composable
fun SafeAsyncImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        error = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
        fallback = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
        modifier = modifier.background(MidnightGrey),
        contentScale = contentScale
    )
}

@Composable
fun MainApp(viewModel: MainViewModel) {
    val accessCode by viewModel.accessCode.collectAsState()
    val playingStreamUrl by viewModel.playingStreamUrl.collectAsState()
    val playingTitle by viewModel.playingTitle.collectAsState()
    val playingIsLive by viewModel.playingIsLive.collectAsState()
    val autoLandscape by viewModel.autoLandscape.collectAsState()

    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ObsidianBlack
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (accessCode == null) {
                LoginScreen(viewModel = viewModel)
            } else {
                DashboardScreen(viewModel = viewModel)
            }

            // High Quality Cinematic Video Player View
            playingStreamUrl?.let { url ->
                VideoPlayerView(
                    streamUrl = url,
                    title = playingTitle,
                    isLive = playingIsLive,
                    onClose = { viewModel.stopPlaying() },
                    modifier = Modifier.fillMaxSize(),
                    autoLandscape = autoLandscape
                )
            }
        }
    }
}

@Composable
fun LoginScreen(viewModel: MainViewModel) {
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    var inputCode by remember { mutableStateOf("") }
    val context = LocalContext.current

    // Aesthetic pulse glow effect in the dark
    val infiniteTransition = rememberInfiniteTransition(label = "ring_glow_transition")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentAlignment = Alignment.Center
    ) {
        // High quality background gradient ambient light
        Box(
            modifier = Modifier
                .size(360.dp)
                .graphicsLayer(scaleX = glowScale, scaleY = glowScale)
                .blur(90.dp)
                .background(Brush.radialGradient(listOf(LoopRed.copy(alpha = 0.25f), Color.Transparent)))
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Rounded glass brand logo
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(LoopRed, MidnightGrey)))
                    .border(2.dp, GoldGlow.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircleFilled,
                    contentDescription = "Loop Live Logo",
                    tint = Color.White,
                    modifier = Modifier.size(72.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "LOOP LIVE",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = "بث كود IPTV السينمائي الفاخر",
                color = SoftGreyText,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Glassmorphic interactive input panel
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = MidnightGrey.copy(alpha = 0.9f)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "تفويض كود التفعيل",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "أدخل كود تفعيل Xtream IPTV للاتصال التلقائي بالخوادم",
                        color = SoftGreyText,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Activation Code Input Box
                    OutlinedTextField(
                        value = inputCode,
                        onValueChange = { inputCode = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("activation_code_input"),
                        placeholder = { Text(text = "مثال: A1 أو كود Xtream الخاص بك", color = SoftGreyText.copy(alpha = 0.6f)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LoopRed,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                            focusedContainerColor = ObsidianBlack,
                            unfocusedContainerColor = ObsidianBlack,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                    )

                    errorMessage?.let { err ->
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = err,
                            color = LoopRedGlow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Login Action Button
                    Button(
                        onClick = {
                            if (inputCode.trim().isNotEmpty()) {
                                viewModel.loginWithCode(inputCode.trim())
                            } else {
                                Toast.makeText(context, "الرجاء كود تفعيل صالح!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("login_submit_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = LoopRed),
                        shape = RoundedCornerShape(14.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.VpnKey, contentDescription = "بوابة", tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "تسجيل الدخول الفوري والمزامنة",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Professional Support Notice Footer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/jdj_q"))
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "لا يمكن فتح تليجرام حالياً", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .background(Color.White.copy(alpha = 0.03f))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.HeadsetMic,
                    contentDescription = "Telegram Support",
                    tint = GoldGlow,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "هل واجهت مشكلة؟ تواصل مع دعم Loop Live فورا عبر تليجرام",
                    color = SoftGreyText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun DashboardScreen(viewModel: MainViewModel) {
    val activeAccount by viewModel.activeAccount.collectAsState()
    val channels by viewModel.channels.collectAsState()
    val movies by viewModel.movies.collectAsState()
    val series by viewModel.series.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val selectedMovie by viewModel.selectedMovie.collectAsState()
    val selectedSeries by viewModel.selectedSeries.collectAsState()

    var activeTab by remember { mutableStateOf("channels") } // "channels", "movies", "series", "favorites", "settings"
    val context = LocalContext.current
    val autoLandscape by viewModel.autoLandscape.collectAsState()
    val activity = remember(context) { context.findActivity() }

    LaunchedEffect(autoLandscape) {
        activity?.requestedOrientation = if (autoLandscape) {
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Tab categories filter mapping
    val currentTabCategoryType = when (activeTab) {
        "channels" -> "channel"
        "movies" -> "movie"
        "series" -> "series"
        else -> "all"
    }

    val filteredCategories = remember(categories, currentTabCategoryType) {
        if (currentTabCategoryType == "all") {
            emptyList()
        } else {
            categories.filter { it.type == currentTabCategoryType }
        }
    }

    // Safely reset chosen category when tab shifts to avoid showing category items from other tabs
    LaunchedEffect(activeTab) {
        viewModel.selectCategory("all")
        viewModel.updateSearchQuery("")
    }

    // Filter contents dynamically based on selected tabs/searches
    val categoryName = remember(categories, selectedCategory) {
        categories.find { it.id == selectedCategory }?.name
    }

    val filteredChannels = remember(channels, selectedCategory, categoryName, searchQuery) {
        channels.filter {
            val matchesCategory = selectedCategory == "all" || 
                    it.category == selectedCategory || 
                    (categoryName != null && it.category.trim().equals(categoryName.trim(), ignoreCase = true))
            matchesCategory && (searchQuery.isEmpty() || it.name.contains(searchQuery, ignoreCase = true))
        }
    }
    val filteredMovies = remember(movies, selectedCategory, categoryName, searchQuery) {
        movies.filter {
            val matchesCategory = selectedCategory == "all" || 
                    it.category == selectedCategory || 
                    (categoryName != null && it.category.trim().equals(categoryName.trim(), ignoreCase = true))
            matchesCategory && (searchQuery.isEmpty() || it.title.contains(searchQuery, ignoreCase = true))
        }
    }
    val filteredSeries = remember(series, selectedCategory, categoryName, searchQuery) {
        series.filter {
            val matchesCategory = selectedCategory == "all" || 
                    it.category == selectedCategory || 
                    (categoryName != null && it.category.trim().equals(categoryName.trim(), ignoreCase = true))
            matchesCategory && (searchQuery.isEmpty() || it.title.contains(searchQuery, ignoreCase = true))
        }
    }

    // Favorites mapping
    val favoritesSet by viewModel.favorites.collectAsState()
    val favoriteChannels = remember(channels, favoritesSet) { channels.filter { favoritesSet.contains(it.id) } }
    val favoriteMovies = remember(movies, favoritesSet) { movies.filter { favoritesSet.contains(it.id) } }
    val favoriteSeries = remember(series, favoritesSet) { series.filter { favoritesSet.contains(it.id) } }

    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        topBar = {
            if (!isLandscape) {
                // Minimal header top layout
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianBlack)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Title/Status Dot
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color.Green)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "LOOP LIVE",
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        }

                        // Top Menu Actions
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/jdj_q"))
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "لا يمكن فتح تليجرام حالياً", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .background(Color.White.copy(alpha = 0.05f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = "الدعم المباشر",
                                    tint = Color(0xFF229ED9),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            IconButton(
                                onClick = { viewModel.logout() },
                                modifier = Modifier.background(LoopRed.copy(alpha = 0.15f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Logout,
                                    contentDescription = "تسجيل الخروج",
                                    tint = LoopRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (!isLandscape) {
                // Premium portrait bottom navigation dock
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .background(ObsidianBlack)
                        .padding(bottom = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MidnightGrey)
                            .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(20.dp))
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val tabs = listOf(
                            Triple("channels", Icons.Default.Tv, "بث مباشر"),
                            Triple("movies", Icons.Default.Movie, "الأفلام"),
                            Triple("series", Icons.Default.PlayCircle, "المسلسلات"),
                            Triple("favorites", Icons.Default.Favorite, "المفضلة"),
                            Triple("settings", Icons.Default.Settings, "الإعدادات")
                        )

                        tabs.forEach { (tabId, icon, label) ->
                            val isSelected = activeTab == tabId
                            val activeColor = if (isSelected) LoopRed else SoftGreyText
                            val bgAlpha = if (isSelected) 0.08f else 0f

                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = bgAlpha))
                                    .clickable { activeTab = tabId }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = activeColor,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = label,
                                    color = activeColor,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        },
        containerColor = ObsidianBlack
    ) { padValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padValues)
                .background(ObsidianBlack)
        ) {
            if (isLandscape) {
                // Modern double-pane layout with unified navigation side bar for landscape devices
                Row(modifier = Modifier.fillMaxSize()) {
                    // Left element of Row: Main Section Details
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(Color.Green)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "LOOP LIVE",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "حساب Xtream IPTV مفعّل ونشط",
                                    color = SoftGreyText,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                IconButton(
                                    onClick = { viewModel.logout() },
                                    modifier = Modifier.background(LoopRed.copy(alpha = 0.12f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Logout,
                                        contentDescription = "تسجيل الخروج",
                                        tint = LoopRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            TabContent(
                                activeTab = activeTab,
                                filteredCategories = filteredCategories,
                                selectedCategory = selectedCategory,
                                searchQuery = searchQuery,
                                filteredChannels = filteredChannels,
                                filteredMovies = filteredMovies,
                                filteredSeries = filteredSeries,
                                favoriteChannels = favoriteChannels,
                                favoriteMovies = favoriteMovies,
                                favoriteSeries = favoriteSeries,
                                viewModel = viewModel
                            )
                        }
                    }

                    // Divider Line
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp)
                            .background(Color.White.copy(alpha = 0.05f))
                    )

                    // Right navigation bar for landscape
                    Column(
                        modifier = Modifier
                            .width(100.dp)
                            .fillMaxHeight()
                            .background(MidnightGrey)
                            .navigationBarsPadding()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val tabs = listOf(
                            Triple("channels", Icons.Default.Tv, "بث مباشر"),
                            Triple("movies", Icons.Default.Movie, "الأفلام"),
                            Triple("series", Icons.Default.PlayCircle, "المسلسلات"),
                            Triple("favorites", Icons.Default.Favorite, "المفضلة"),
                            Triple("settings", Icons.Default.Settings, "الإعدادات")
                        )

                        tabs.forEach { (tabId, icon, label) ->
                            val isSelected = activeTab == tabId
                            val activeColor = if (isSelected) LoopRed else SoftGreyText
                            val bgAlpha = if (isSelected) 0.08f else 0f

                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = bgAlpha))
                                    .clickable { activeTab = tabId }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = activeColor,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = label,
                                    color = activeColor,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            } else {
                // Portrait Main Tab content switcher
                TabContent(
                    activeTab = activeTab,
                    filteredCategories = filteredCategories,
                    selectedCategory = selectedCategory,
                    searchQuery = searchQuery,
                    filteredChannels = filteredChannels,
                    filteredMovies = filteredMovies,
                    filteredSeries = filteredSeries,
                    favoriteChannels = favoriteChannels,
                    favoriteMovies = favoriteMovies,
                    favoriteSeries = favoriteSeries,
                    viewModel = viewModel
                )
            }

            // Cinematic Movie details dialog
            selectedMovie?.let { movie ->
                MovieDetailsDialog(
                    movie = movie,
                    isFavorite = favoritesSet.contains(movie.id),
                    onToggleFavorite = { viewModel.toggleFavorite(movie.id) },
                    onPlay = { viewModel.startPlaying(it, movie.title, isLive = false) },
                    onDismiss = { viewModel.selectMovie(null) }
                )
            }

            // TV Series expansion dialog
            selectedSeries?.let { series ->
                val seasons by viewModel.seasons.collectAsState()
                val episodes by viewModel.episodes.collectAsState()
                val isLoadingEpisodes by viewModel.isLoading.collectAsState()

                SeriesDetailsDialog(
                    series = series,
                    seasons = seasons,
                    episodes = episodes,
                    isLoadingEpisodes = isLoadingEpisodes,
                    isFavorite = favoritesSet.contains(series.id),
                    onToggleFavorite = { viewModel.toggleFavorite(series.id) },
                    onPlayEpisode = { ep -> viewModel.startPlaying(ep.streamUrl, ep.title, isLive = false) },
                    onSeasonTabSelected = { seasonId -> viewModel.loadEpisodes(series.id, seasonId) },
                    onDismiss = { viewModel.selectSeries(null) }
                )
            }
        }
    }
}

@Composable
fun TabContent(
    activeTab: String,
    filteredCategories: List<IPTVCategory>,
    selectedCategory: String,
    searchQuery: String,
    filteredChannels: List<Channel>,
    filteredMovies: List<Movie>,
    filteredSeries: List<Series>,
    favoriteChannels: List<Channel>,
    favoriteMovies: List<Movie>,
    favoriteSeries: List<Series>,
    viewModel: MainViewModel
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val cardColumns by viewModel.cardColumnsCount.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        if (activeTab != "favorites" && activeTab != "settings" && activeTab != "about") {
            // High level Search field
            SearchBarWidget(
                query = searchQuery,
                placeholder = "ابحث بالاسم هنا...",
                onQueryChange = { viewModel.updateSearchQuery(it) }
            )

            // Dynamic categories horizontal shelf
            CategoryRow(
                categories = filteredCategories,
                selectedCategory = selectedCategory,
                onSelectCategory = { viewModel.selectCategory(it) }
            )
        }

        if (isLoading && filteredChannels.isEmpty() && filteredMovies.isEmpty() && filteredSeries.isEmpty()) {
            // Elegant loading spinner
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(54.dp))
            }
        } else {
            when (activeTab) {
                "channels" -> {
                    if (filteredChannels.isEmpty()) {
                        EmptyStateView("لا توجد قنوات مباشرة بحسب الفئة أو البحث المجرى.")
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(cardColumns),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("channels_grid"),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredChannels) { chan ->
                                ChannelGridCard(chan = chan) {
                                    viewModel.startPlaying(chan.streamUrl, chan.name, isLive = true)
                                }
                            }
                        }
                    }
                }
                "movies" -> {
                    if (filteredMovies.isEmpty()) {
                        EmptyStateView("لا توجد أفلام سينمائية بحسب الفئة المرشحة حالياً.")
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("movies_grid"),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            // Cinematic featured hero poster
                            item {
                                CinematicHeroBanner(movie = filteredMovies.first()) {
                                    viewModel.selectMovie(filteredMovies.first())
                                }
                            }

                            // Horizontal scroll categories rows
                            item {
                                Text(
                                    text = "العروض المتاحة الآن للترفيه",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 12.dp)
                                )
                            }

                            item {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(filteredMovies) { movie ->
                                         MovieGridCard(movie = movie) {
                                            viewModel.selectMovie(movie)
                                        }
                                    }
                                }
                            }

                            // Dynamic Grid View Below
                            item {
                                Text(
                                    text = "كل المجموعات السينمائية",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 12.dp)
                                )
                            }

                            items(filteredMovies.chunked(cardColumns)) { chunk ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    for (movie in chunk) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            MovieGridCard(movie = movie) {
                                                viewModel.selectMovie(movie)
                                            }
                                        }
                                    }
                                    // spacer weighting if row incomplete
                                    if (chunk.size < cardColumns) {
                                        for (i in 0 until (cardColumns - chunk.size)) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "series" -> {
                    if (filteredSeries.isEmpty()) {
                        EmptyStateView("لا توجد مسلسلات تلفزيونية في الفئة الحالية.")
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(cardColumns),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("series_grid"),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredSeries) { series ->
                                SeriesGridCard(series = series) {
                                    viewModel.selectSeries(series)
                                }
                            }
                        }
                    }
                }
                "favorites" -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("favorites_list"),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Text(
                                text = "مفضلتك الشخصية",
                                color = Color.White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Favorite Channels Shelf
                        if (favoriteChannels.isNotEmpty()) {
                            item {
                                Text(
                                    text = "القنوات المباشرة المفضلة (${favoriteChannels.size})",
                                    color = LoopRedGlow,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    items(favoriteChannels) { chan ->
                                        ChannelGridCard(chan = chan) {
                                            viewModel.startPlaying(chan.streamUrl, chan.name, isLive = true)
                                        }
                                    }
                                }
                            }
                        }

                        // Favorite Movies Shelf
                        if (favoriteMovies.isNotEmpty()) {
                            item {
                                Text(
                                    text = "الأفلام المفضلة (${favoriteMovies.size})",
                                    color = LoopRedGlow,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    items(favoriteMovies) { movie ->
                                        MovieGridCard(movie = movie) {
                                            viewModel.selectMovie(movie)
                                        }
                                    }
                                }
                            }
                        }

                        // Favorite Series Shelf
                        if (favoriteSeries.isNotEmpty()) {
                            item {
                                Text(
                                    text = "المسلسلات المفضلة (${favoriteSeries.size})",
                                    color = LoopRedGlow,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    items(favoriteSeries) { series ->
                                        SeriesGridCard(series = series) {
                                            viewModel.selectSeries(series)
                                        }
                                    }
                                }
                            }
                        }

                        if (favoriteChannels.isEmpty() && favoriteMovies.isEmpty() && favoriteSeries.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.FavoriteBorder,
                                            contentDescription = "خالي",
                                            tint = SoftGreyText.copy(alpha = 0.4f),
                                            modifier = Modifier.size(64.dp)
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "لم تقم بإضافة أي محتوى للمفضلة بعد.",
                                            color = SoftGreyText,
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                "settings" -> {
                    SettingsPanel(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun CinematicHeroBanner(movie: Movie, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .clickable { onClick() }
    ) {
        SafeAsyncImage(
            model = movie.posterUrl,
            contentDescription = movie.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Backdrop dark cinematics overlay gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.5f), ObsidianBlack),
                        startY = 0f
                    )
                )
        )

        // Floating Title text container
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Yellow)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "العرض الرئيس البارز اليوم",
                    color = Color.Black,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = movie.title,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = "تقييم", tint = GoldGlow, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = movie.rating.toString() + " • " + movie.year, color = Color.White, fontSize = 11.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Text(text = movie.duration, color = SoftGreyText, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun SearchBarWidget(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_field"),
            placeholder = { Text(text = placeholder, color = SoftGreyText.copy(alpha = 0.6f), fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث", tint = SoftGreyText) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "مسح", tint = SoftGreyText)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.White.copy(alpha = 0.2f),
                unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                focusedContainerColor = MidnightGrey,
                unfocusedContainerColor = MidnightGrey,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
fun CategoryRow(
    categories: List<IPTVCategory>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit
) {
    if (categories.isEmpty()) return
    val lazyListState = rememberLazyListState()
    val activeColor = MaterialTheme.colorScheme.primary

    LazyRow(
        state = lazyListState,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            val isAllSelected = selectedCategory == "all"
            FilterChip(
                selected = isAllSelected,
                onClick = { onSelectCategory("all") },
                label = { Text("الكل", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = activeColor,
                    selectedLabelColor = Color.White,
                    containerColor = MidnightGrey,
                    labelColor = SoftGreyText
                ),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.04f))
            )
        }

        items(categories) { cat ->
            val isSelected = selectedCategory == cat.id
            FilterChip(
                selected = isSelected,
                onClick = { onSelectCategory(cat.id) },
                label = { Text(cat.name, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = activeColor,
                    selectedLabelColor = Color.White,
                    containerColor = MidnightGrey,
                    labelColor = SoftGreyText
                ),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.04f))
            )
        }
    }
}

@Composable
fun ChannelGridCard(chan: Channel, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MidnightGrey)
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            SafeAsyncImage(
                model = chan.logoUrl,
                contentDescription = chan.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = chan.name,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MovieGridCard(movie: Movie, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(110.dp)
            .clickable { onClick() }
    ) {
        SafeAsyncImage(
            model = movie.posterUrl,
            contentDescription = movie.title,
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(12.dp))
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = movie.title,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SeriesGridCard(series: Series, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        SafeAsyncImage(
            model = series.posterUrl,
            contentDescription = series.title,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(12.dp))
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = series.title,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EmptyStateView(msg: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Inbox,
                contentDescription = "قائمة فارغة",
                tint = SoftGreyText.copy(alpha = 0.3f),
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = msg,
                color = SoftGreyText,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun MovieDetailsDialog(
    movie: Movie,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onPlay: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(24.dp)),
            color = MidnightGrey
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Blurred Movie Backdrop Image Overlay
                SafeAsyncImage(
                    model = movie.posterUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .blur(8.dp)
                        .graphicsLayer(alpha = 0.4f)
                )

                // Close floating action trigger
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = Color.White)
                }

                Column(
                    modifier = Modifier
                        .padding(top = 130.dp)
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SafeAsyncImage(
                            model = movie.posterUrl,
                            contentDescription = movie.title,
                            modifier = Modifier
                                .width(100.dp)
                                .height(150.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = movie.title,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = "تقييم", tint = GoldGlow, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = movie.rating.toString(), color = Color.White, fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(text = "سنة: ${movie.year}", color = SoftGreyText, fontSize = 12.sp)
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "المدة: ${movie.duration}",
                                color = SoftGreyText,
                                fontSize = 11.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Favorite Toggle
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onToggleFavorite() }
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (isFavorite) LoopRed else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isFavorite) "مفضل مضاف" else "إضافة للمفضلة",
                                    color = Color.White,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "تفاصيل العرض",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = movie.description.ifEmpty { "لا يوجد وصف لهذا الفيلم في الوقت الحالي." },
                        color = SoftGreyText,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            onPlay(movie.streamUrl)
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("play_movie_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = LoopRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "شغل", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "مشاهدة الفيلم الآن", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SeriesDetailsDialog(
    series: Series,
    seasons: List<Season>,
    episodes: List<Episode>,
    isLoadingEpisodes: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onPlayEpisode: (Episode) -> Unit,
    onSeasonTabSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedSeasonId by remember { mutableStateOf("") }
    
    // Automatically query first season when seasons first load
    LaunchedEffect(seasons) {
        if (seasons.isNotEmpty() && selectedSeasonId.isEmpty()) {
            selectedSeasonId = seasons.first().id
            onSeasonTabSelected(seasons.first().id)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f)
                .clip(RoundedCornerShape(24.dp)),
            color = MidnightGrey
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Background blurry cover overlay
                SafeAsyncImage(
                    model = series.posterUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .blur(8.dp)
                        .graphicsLayer(alpha = 0.35f)
                )

                // Close Trigger
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = Color.White)
                }

                Column(
                    modifier = Modifier
                        .padding(top = 130.dp)
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SafeAsyncImage(
                            model = series.posterUrl,
                            contentDescription = series.title,
                            modifier = Modifier
                                .width(90.dp)
                                .height(130.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = series.title,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = "تقييم", tint = GoldGlow, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = series.rating.toString(), color = Color.White, fontSize = 11.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = "سنة: ${series.year}", color = SoftGreyText, fontSize = 11.sp)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Favorites Toggle
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onToggleFavorite() }
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (isFavorite) LoopRed else Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isFavorite) "مفضل مضاف" else "إضافة للمفضلة",
                                    color = Color.White,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "قصة المسلسل",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = series.description.ifEmpty { "لا يوجد وصف مختصر متوفر حالياً لهذا المسلسل التلفزيوني." },
                        color = SoftGreyText,
                        fontSize = 11.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Seasons selector carousel
                    if (seasons.isNotEmpty()) {
                        Text(
                            text = "المواسم المتاحة",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(seasons) { s ->
                                val isSelectedColor = if (selectedSeasonId == s.id) LoopRed else MidnightGrey
                                val isTextColor = if (selectedSeasonId == s.id) Color.White else SoftGreyText
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(isSelectedColor)
                                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                        .clickable {
                                            selectedSeasonId = s.id
                                            onSeasonTabSelected(s.id)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(text = s.title, color = isTextColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "قائمة الحلقات لهذا الموسم",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Episodes listing container
                    if (isLoadingEpisodes) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = LoopRed, modifier = Modifier.size(32.dp))
                        }
                    } else if (episodes.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "لا توجد أي حلقات متاحة في هذا الموسم حالياً.", color = SoftGreyText, fontSize = 12.sp)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("episodes_list"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(episodes) { ep ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ObsidianBlack)
                                        .clickable {
                                            onPlayEpisode(ep)
                                            onDismiss()
                                        }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(LoopRed.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "شغل", tint = LoopRed)
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "حلقة ${ep.number}: ${ep.title}",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (ep.duration.isNotEmpty()) {
                                            Text(
                                                text = "المدة: ${ep.duration}",
                                                color = SoftGreyText,
                                                fontSize = 10.sp,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsPanel(viewModel: MainViewModel) {
    val activeAccount by viewModel.activeAccount.collectAsState()
    val context = LocalContext.current
    val currentMode by viewModel.playerMode.collectAsState()
    val autoLandscape by viewModel.autoLandscape.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "إعدادات تطبيق Loop Live",
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Account Subscription Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MidnightGrey),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "بيانات حسابك والاشتراك", color = LoopRedGlow, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Green.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = "مزامنة نشطة", color = Color.Green, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val hostName = activeAccount?.host?.ifEmpty { "بوابة Xtream IPTV الافتراضية" } ?: "خادم داخلي"
                    val userNameText = activeAccount?.username?.ifEmpty { "المستخدم الافتراضي" } ?: "vip_loop_user"
                    val expiry = activeAccount?.expiryDate?.ifEmpty { "مفتوح تلقائياً" } ?: "مفتوح تلقائياً"

                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "خادم الاتصال:", color = SoftGreyText, fontSize = 12.sp)
                        Text(text = hostName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "اسم المستخدم:", color = SoftGreyText, fontSize = 12.sp)
                        Text(text = userNameText, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "صلاحية الحساب:", color = SoftGreyText, fontSize = 12.sp)
                        Text(text = expiry, color = GoldGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Stream and Player Configuration Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MidnightGrey),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "تعديلات مشغل الفيديو", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "تعديل محاذاة صيغة البث (Stream Type):", color = SoftGreyText, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    val playerModes = listOf(
                        "smart" to "الذكي (تلقائي)",
                        "ts" to "بث (TS)",
                        "m3u8" to "بث (M3U8)"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        playerModes.forEach { (mode, label) ->
                            val isSelected = currentMode == mode
                            val bgSelected = if (isSelected) LoopRed else ObsidianBlack
                            val textSelected = if (isSelected) Color.White else SoftGreyText

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bgSelected)
                                    .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(8.dp))
                                    .clickable { viewModel.setPlayerMode(mode) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = label, color = textSelected, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "التدوير التلقائي الذكي للشاشة", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(text = "تشغيل الشاشة تلقائياً بالكامل بالوضع الأفقي عند العرض فقط", color = SoftGreyText, fontSize = 10.sp)
                        }
                        Switch(
                            checked = autoLandscape,
                            onCheckedChange = { viewModel.setAutoLandscape(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = LoopRed,
                                uncheckedThumbColor = SoftGreyText,
                                uncheckedTrackColor = ObsidianBlack
                            )
                        )
                    }
                }
            }
        }

        // Premium Custom Themes Card
        item {
            val selectedTheme by viewModel.selectedTheme.collectAsState()
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MidnightGrey),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ثيمات واجهة التطبيق (Themes)",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "اختر مظهراً احترافياً ليتناسب مع ذوقك وراحتك البصرية أثناء تصفح القنوات المفضلة:",
                        color = SoftGreyText,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    val themes = listOf(
                        Triple("red", "الأحمر المتوهج الساحر (Red Glow)", Color(0xFFE50914)),
                        Triple("gold", "الملكي الذهبي الفاخر (Premium Gold)", Color(0xFFFFD700)),
                        Triple("purple", "البربل الفضائي اللامع (Purple Nebula)", Color(0xFF9D4EDD)),
                        Triple("emerald", "الزمرد الهادئ والأنيق (Midnight Emerald)", Color(0xFF00C9A7)),
                        Triple("blue", "الياقوت الأزرق العميق (Ocean Blue)", Color(0xFF007BFF))
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        themes.forEach { (themeId, label, colorAccent) ->
                            val isSelected = selectedTheme == themeId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) colorAccent.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.02f))
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) colorAccent else Color.White.copy(alpha = 0.05f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { viewModel.setTheme(themeId) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(colorAccent)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = label,
                                        color = if (isSelected) Color.White else SoftGreyText,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "محدد",
                                        tint = colorAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Card Grid Layout Columns Configuration Card
        item {
            val cardColumns by viewModel.cardColumnsCount.collectAsState()
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MidnightGrey),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "طريقة عرض وترتيب البطاقات",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "تحكم في شبكة القنوات ومحتوى الفيديو عبر تحديد حجم الشبكة المفضل لشاشتك:",
                        color = SoftGreyText,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    val columnChoices = listOf(
                        Triple(2, "شبكة ثنائية 2*2 لسهولة التصفح", "بطاقات واضحة بحجم كبير تناسب القنوات الرياضية والتحكم اللمسي المريح"),
                        Triple(3, "شبكة ثلاثية 3*3 للعرض المتوازن", "التنظيم الافتراضي والمثالي لعرض تفاصيل القناة وعدد المربعات المريح"),
                        Triple(4, "شبكة رباعية 4*4 للمشاهدة السريعة", "بطاقات مصغرة تمكنك من رؤية ومسح أكبر عدد ممكن من القنوات والبثوث دفعة واحدة")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        columnChoices.forEach { (count, label, desc) ->
                            val isSelected = cardColumns == count
                            val activeColor = MaterialTheme.colorScheme.primary
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) activeColor.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.02f))
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) activeColor else Color.White.copy(alpha = 0.05f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { viewModel.setCardColumnsCount(count) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1.0f).padding(end = 8.dp)) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) Color.White else SoftGreyText,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = desc,
                                        color = SoftGreyText.copy(alpha = 0.7f),
                                        fontSize = 8.sp,
                                        lineHeight = 11.sp
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "محدد",
                                        tint = activeColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Support Details and Link Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MidnightGrey),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "دعم Loop Live الفني",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "نحن جاهزون لمساعدتك فوراً في إدخال وتفعيل اشتراكاتك أو سيرفرات Xtream ومشاكل تحميل القنوات.",
                        color = SoftGreyText,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/jdj_q"))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "تليجرام غير متوفر على جهازك", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF229ED9)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Send, contentDescription = "تواصل", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "مراسلة الدعم والوكلاء", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Dedicated secure Exit Button
        item {
            Button(
                onClick = { viewModel.logout() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LoopRed.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Logout, contentDescription = null, tint = LoopRed)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "تسجيل خروج آمن من الحساب الحالي", color = LoopRed, fontWeight = FontWeight.Bold)
            }
        }
    }
}
