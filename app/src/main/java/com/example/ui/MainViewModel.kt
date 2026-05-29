package com.example.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirebaseService
import com.example.data.await
import com.example.model.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.*

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("loop_live_prefs", Context.MODE_PRIVATE)

    // UI States
    private val _accessCode = MutableStateFlow<String?>(null)
    val accessCode: StateFlow<String?> = _accessCode.asStateFlow()

    private val _activeAccount = MutableStateFlow<IPTVAccount?>(null)
    val activeAccount: StateFlow<IPTVAccount?> = _activeAccount.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _channels = MutableStateFlow<List<Channel>>(emptyList())
    val channels: StateFlow<List<Channel>> = _channels.asStateFlow()

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    private val _series = MutableStateFlow<List<Series>>(emptyList())
    val series: StateFlow<List<Series>> = _series.asStateFlow()

    private val _categories = MutableStateFlow<List<IPTVCategory>>(emptyList())
    val categories: StateFlow<List<IPTVCategory>> = _categories.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Interactive UI variables
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String>("all")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Favorites & Recent
    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    private val _continueWatching = MutableStateFlow<List<Movie>>(emptyList())
    val continueWatching: StateFlow<List<Movie>> = _continueWatching.asStateFlow()

    // Navigation and Popups
    private val _selectedMovie = MutableStateFlow<Movie?>(null)
    val selectedMovie: StateFlow<Movie?> = _selectedMovie.asStateFlow()

    private val _selectedSeries = MutableStateFlow<Series?>(null)
    val selectedSeries: StateFlow<Series?> = _selectedSeries.asStateFlow()

    private val _seasons = MutableStateFlow<List<Season>>(emptyList())
    val seasons: StateFlow<List<Season>> = _seasons.asStateFlow()

    private val _episodes = MutableStateFlow<List<Episode>>(emptyList())
    val episodes: StateFlow<List<Episode>> = _episodes.asStateFlow()

    // Player routing
    private val _playingStreamUrl = MutableStateFlow<String?>(null)
    val playingStreamUrl: StateFlow<String?> = _playingStreamUrl.asStateFlow()

    private val _playingTitle = MutableStateFlow("")
    val playingTitle: StateFlow<String> = _playingTitle.asStateFlow()

    private val _playingIsLive = MutableStateFlow(false)
    val playingIsLive: StateFlow<Boolean> = _playingIsLive.asStateFlow()

    // Player format preferences: "smart", "ts", "m3u8", "normal"
    private val _playerMode = MutableStateFlow(prefs.getString("saved_player_type", "smart") ?: "smart")
    val playerMode: StateFlow<String> = _playerMode.asStateFlow()

    fun setPlayerMode(mode: String) {
        _playerMode.value = mode
        prefs.edit().putString("saved_player_type", mode).apply()
    }

    // Auto landscape setting: saves state and triggers horizontal orientation immediately
    private val _autoLandscape = MutableStateFlow(prefs.getBoolean("saved_auto_landscape", false))
    val autoLandscape: StateFlow<Boolean> = _autoLandscape.asStateFlow()

    fun setAutoLandscape(enabled: Boolean) {
        _autoLandscape.value = enabled
        prefs.edit().putBoolean("saved_auto_landscape", enabled).apply()
    }

    // Theme preferences: "red", "gold", "purple", "emerald", "blue"
    private val _selectedTheme = MutableStateFlow(prefs.getString("saved_theme", "red") ?: "red")
    val selectedTheme: StateFlow<String> = _selectedTheme.asStateFlow()

    fun setTheme(theme: String) {
        _selectedTheme.value = theme
        prefs.edit().putString("saved_theme", theme).apply()
    }

    // Grid Column Count: 2, 3, or 4
    private val _cardColumnsCount = MutableStateFlow(prefs.getInt("saved_card_columns", 3))
    val cardColumnsCount: StateFlow<Int> = _cardColumnsCount.asStateFlow()

    fun setCardColumnsCount(count: Int) {
        _cardColumnsCount.value = count
        prefs.edit().putInt("saved_card_columns", count).apply()
    }

    // Admin Panel Info
    private val _isAdminAuthenticated = MutableStateFlow(false)
    val isAdminAuthenticated: StateFlow<Boolean> = _isAdminAuthenticated.asStateFlow()

    private val _adminCodesList = MutableStateFlow<List<AccessCode>>(emptyList())
    val adminCodesList: StateFlow<List<AccessCode>> = _adminCodesList.asStateFlow()

    private val _adminActionStatus = MutableStateFlow<String?>(null)
    val adminActionStatus: StateFlow<String?> = _adminActionStatus.asStateFlow()

    init {
        // Automatically seed data if needed and recover previous active code
        viewModelScope.launch {
            _isLoading.value = true
            try {
                FirebaseService.seedDatabaseIfEmpty()
            } catch (t: Throwable) {
                Log.e("MainViewModel", "Error seeding database on startup", t)
            }
            try {
                val savedCode = prefs.getString("saved_access_code", null)
                if (savedCode != null) {
                    loginWithCode(savedCode)
                } else {
                    _isLoading.value = false
                }
            } catch (t: Throwable) {
                Log.e("MainViewModel", "Error restoring saved code", t)
                _isLoading.value = false
            }
        }
    }

    /**
     * Logic for logging in with an IPTV Access code (e.g., A1).
     */
    fun loginWithCode(code: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                // 1. Try dynamic activation_codes first
                val activationResult = FirebaseService.verifyActivationCode(code)
                if (activationResult != null) {
                    val accountResult = IPTVAccount(
                        id = activationResult.code,
                        name = "حساب Xtream المفعّل",
                        allowedCategories = emptyList(),
                        expiryDate = "مفتوح تلقائياً",
                        host = activationResult.host,
                        username = activationResult.username,
                        password = activationResult.password
                    )
                    _accessCode.value = activationResult.code
                    _activeAccount.value = accountResult
                    // Save to Shared Preferences
                    prefs.edit().putString("saved_access_code", activationResult.code).apply()

                    // Load content dynamically via Xtream API
                    loadIPTVContent(emptyList())
                } else {
                    // 2. Fall back to old access_codes (mock data / seed data)
                    val codeResult = FirebaseService.verifyAccessCode(code)
                    if (codeResult != null && codeResult.isActive) {
                        val accountResult = FirebaseService.getAccount(codeResult.accountId)
                        if (accountResult != null) {
                            _accessCode.value = codeResult.code
                            _activeAccount.value = accountResult
                            prefs.edit().putString("saved_access_code", codeResult.code).apply()
                            loadIPTVContent(accountResult.allowedCategories)
                        } else {
                            _errorMessage.value = "الكود صحيح ولكن الحساب المرتبط به غير موجود!"
                        }
                    } else {
                        _errorMessage.value = "كود التفعيل غير صحيح أو تم إلغاء تنشيطه!"
                    }
                }
            } catch (e: Throwable) {
                _errorMessage.value = "حدث خطأ أثناء فحص الكود: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Logout and delete local cache.
     */
    fun logout() {
        prefs.edit().remove("saved_access_code").apply()
        _accessCode.value = null
        _activeAccount.value = null
        _channels.value = emptyList()
        _movies.value = emptyList()
        _series.value = emptyList()
        _categories.value = emptyList()
        _selectedMovie.value = null
        _selectedSeries.value = null
        _playingStreamUrl.value = null
        _isAdminAuthenticated.value = false
    }

    /**
     * Set selected video category.
     */
    fun selectCategory(categoryId: String) {
        _selectedCategory.value = categoryId
    }

    /**
     * Toggle item in favorites.
     */
    fun toggleFavorite(itemId: String) {
        val current = _favorites.value.toMutableSet()
        if (current.contains(itemId)) {
            current.remove(itemId)
        } else {
            current.add(itemId)
        }
        _favorites.value = current
    }

    /**
     * Set movie to continue watching queue.
     */
    fun addToContinueWatching(movie: Movie) {
        val currentList = _continueWatching.value.toMutableList()
        if (currentList.none { it.id == movie.id }) {
            currentList.add(0, movie)
            if (currentList.size > 5) currentList.removeAt(5)
            _continueWatching.value = currentList
        }
    }

    /**
     * Update search query.
     */
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    /**
     * Load authenticated IPTV Account's assigned contents.
     */
    private suspend fun loadIPTVContent(allowedCategories: List<String>) {
        _isLoading.value = true
        try {
            val account = _activeAccount.value
            if (account != null && account.host.isNotEmpty()) {
                val host = account.host
                val username = account.username
                val password = account.password
                
                withContext(Dispatchers.IO) {
                    val channelsDeferred = async { FirebaseService.fetchXtreamChannels(host, username, password) }
                    val moviesDeferred = async { FirebaseService.fetchXtreamMovies(host, username, password) }
                    val seriesDeferred = async { FirebaseService.fetchXtreamSeries(host, username, password) }
                    val categoriesDeferred = async { FirebaseService.fetchXtreamCategories(host, username, password) }

                    _channels.value = channelsDeferred.await()
                    _movies.value = moviesDeferred.await()
                    _series.value = seriesDeferred.await()
                    _categories.value = categoriesDeferred.await()
                }
            } else {
                // Parallel loaders
                val channelsJob = FirebaseService.getChannels(allowedCategories)
                val moviesJob = FirebaseService.getMovies(allowedCategories)
                val seriesJob = FirebaseService.getSeries(allowedCategories)
                val categoriesJob = FirebaseService.getCategories()

                _channels.value = channelsJob
                _movies.value = moviesJob
                _series.value = seriesJob
                // Filter categories based on whether they are in allowedCategories lists
                _categories.value = categoriesJob.filter { cat ->
                    allowedCategories.isEmpty() || allowedCategories.contains(cat.id)
                }
            }
        } catch (e: Throwable) {
            Log.e("MainViewModel", "Error loading IPTV content", e)
        } finally {
            _isLoading.value = false
        }
    }

    /**
     * Select a movie to show details.
     */
    fun selectMovie(movie: Movie?) {
        _selectedMovie.value = movie
        if (movie != null) {
            _selectedSeries.value = null // clear other detail open state
        }
    }

    /**
     * Select a series to expand seasons and episodes.
     */
    fun selectSeries(series: Series?) {
        _selectedSeries.value = series
        if (series != null) {
            _selectedMovie.value = null
            // Fetch seasons
            viewModelScope.launch {
                _isLoading.value = true
                val account = _activeAccount.value
                val listSeasons = if (account != null && account.host.isNotEmpty()) {
                    FirebaseService.fetchXtreamSeasons(account.host, account.username, account.password, series.id)
                } else {
                    FirebaseService.getSeasons(series.id)
                }
                _seasons.value = listSeasons
                if (listSeasons.isNotEmpty()) {
                    loadEpisodes(series.id, listSeasons.first().id)
                } else {
                    _episodes.value = emptyList()
                }
                _isLoading.value = false
            }
        }
    }

    /**
     * Load specific season episodes.
     */
    fun loadEpisodes(seriesId: String, seasonId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val account = _activeAccount.value
            val listEpisodes = if (account != null && account.host.isNotEmpty()) {
                FirebaseService.fetchXtreamEpisodes(account.host, account.username, account.password, seriesId, seasonId)
            } else {
                FirebaseService.getEpisodes(seriesId, seasonId)
            }
            _episodes.value = listEpisodes
            _isLoading.value = false
        }
    }

    /**
     * Route Stream Url to Media Player screen.
     */
    fun startPlaying(url: String, title: String, isLive: Boolean) {
        var processedUrl = url
        val currentMode = _playerMode.value

        try {
            if (isLive && url.contains("/live/")) {
                val lastSlash = url.lastIndexOf('/')
                val dotIndex = url.lastIndexOf('.')
                if (dotIndex > lastSlash) {
                    val base = url.substring(0, dotIndex)
                    processedUrl = when (currentMode) {
                        "ts" -> "$base.ts"
                        "m3u8" -> "$base.m3u8"
                        else -> url
                    }
                }
            } else if (url.contains("/movie/")) {
                val lastSlash = url.lastIndexOf('/')
                val dotIndex = url.lastIndexOf('.')
                if (dotIndex > lastSlash) {
                    val base = url.substring(0, dotIndex)
                    processedUrl = when (currentMode) {
                        "ts" -> "$base.ts"
                        "m3u8" -> "$base.m3u8"
                        "normal" -> "$base.mp4"
                        else -> url
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error processing stream URL extension formatting for mode $currentMode", e)
        }

        Log.d("MainViewModel", "Setting playing stream: $processedUrl (Original: $url) - Mode: $currentMode")
        _playingStreamUrl.value = processedUrl
        _playingTitle.value = title
        _playingIsLive.value = isLive
    }

    fun stopPlaying() {
        _playingStreamUrl.value = null
    }

    /**
     * ADMIN PANEL: Verify admin secret code.
     */
    fun authenticateAdmin(password: String): Boolean {
        if (password == "ali2008#$1") {
            _isAdminAuthenticated.value = true
            loadAdminData()
            return true
        }
        return false
    }

    fun exitAdmin() {
        _isAdminAuthenticated.value = false
    }

    /**
     * Load admin panel reference content.
     */
    fun loadAdminData() {
        viewModelScope.launch {
            try {
                val snapshot = FirebaseFirestore.getInstance().collection("access_codes").get().await()
                _adminCodesList.value = snapshot.documents.map { doc ->
                    AccessCode(
                        code = doc.id,
                        isActive = doc.getBoolean("isActive") ?: true,
                        accountId = doc.getString("accountId") ?: ""
                    )
                }
            } catch (e: Throwable) {
                Log.e("MainViewModel", "Failed to load admin code list", e)
            }
        }
    }

    /**
     * ADMIN CODE OPERATIONS: Create/Activate IPTV activations.
     */
    fun adminSaveAccessCode(code: String, isActive: Boolean, accountId: String) {
        viewModelScope.launch {
            _adminActionStatus.value = "جاري الحفظ..."
            val model = AccessCode(code.trim().uppercase(), isActive, accountId.ifEmpty { "premium_account_a1" })
            val success = FirebaseService.adminSaveAccessCode(model)
            if (success) {
                _adminActionStatus.value = "تم حفظ كود التفعيل بنجاح!"
                loadAdminData()
            } else {
                _adminActionStatus.value = "فشلت العملية!"
            }
        }
    }

    /**
     * ADMIN CODE OPERATIONS: Delete activation codes.
     */
    fun adminDeleteAccessCode(code: String) {
        viewModelScope.launch {
            _adminActionStatus.value = "جاري الحذف..."
            val success = FirebaseService.adminDeleteAccessCode(code)
            if (success) {
                _adminActionStatus.value = "تم الحذف بنجاح!"
                loadAdminData()
            } else {
                _adminActionStatus.value = "فصلت عملية الحذف!"
            }
        }
    }

    /**
     * ADMIN CONTENT OPERATIONS: Upload rapid channels.
     */
    fun adminAddChannel(name: String, cat: String, playUrl: String, logoUrl: String) {
        viewModelScope.launch {
            _adminActionStatus.value = "جاري إضافة القناة بث مباشر..."
            val ch = Channel(
                id = "chan_" + System.currentTimeMillis(),
                name = name,
                category = cat,
                streamUrl = playUrl,
                logoUrl = logoUrl.ifEmpty { "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=150&q=80" }
            )
            val success = FirebaseService.adminSaveChannel(ch)
            if (success) {
                _adminActionStatus.value = "تمت إضافة القناة البث المباشر بنجاح!"
                // Refresh client data if already authenticated
                _activeAccount.value?.let { loadIPTVContent(it.allowedCategories) }
            } else {
                _adminActionStatus.value = "فشلت إضافة القناة!"
            }
        }
    }

    /**
     * ADMIN CONTENT OPERATIONS: Upload rapid movies.
     */
    fun adminAddMovie(title: String, desc: String, playUrl: String, posterUrl: String, duration: String, cat: String, rating: Double, year: Int) {
        viewModelScope.launch {
            _adminActionStatus.value = "جاري إضافة الفيلم..."
            val movie = Movie(
                id = "movie_" + System.currentTimeMillis(),
                title = title,
                description = desc,
                posterUrl = posterUrl.ifEmpty { "https://images.unsplash.com/photo-1485846234645-a62644f84728?w=400&q=80" },
                streamUrl = playUrl,
                category = cat,
                duration = duration.ifEmpty { "02:00:00" },
                rating = rating,
                year = year
            )
            val success = FirebaseService.adminSaveMovie(movie)
            if (success) {
                _adminActionStatus.value = "تمت إضافة الفيلم بنجاح!"
                _activeAccount.value?.let { loadIPTVContent(it.allowedCategories) }
            } else {
                _adminActionStatus.value = "فشلت إضافة الفيلم!"
            }
        }
    }

    fun clearAdminStatus() {
        _adminActionStatus.value = null
    }
}
