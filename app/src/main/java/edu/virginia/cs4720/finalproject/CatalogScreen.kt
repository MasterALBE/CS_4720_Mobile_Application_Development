package edu.virginia.cs4720.finalproject

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Looper
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val price: Double,
    val rating: Double,
    val badgeColor: Color,
    val barcode: String
)

data class ProductReview(
    val productId: Int,
    val userId: String,
    val username: String,
    val rating: Int,
    val comment: String,
    val date: String
)

val sampleProducts = listOf(
    Product(1, "Cosmic Hoodie", "Apparel", 49.99, 4.8, Color(0xFF673AB7), "COSMIC-001"),
    Product(2, "Quantum Telescope", "Electronics", 299.99, 4.9, Color(0xFF3F51B5), "COSMIC-002"),
    Product(3, "Starlight Watch", "Electronics", 149.99, 4.7, Color(0xFF009688), "COSMIC-003"),
    Product(4, "Orbital Backpack", "Gear", 79.99, 4.6, Color(0xFFFF9800), "COSMIC-004"),
    Product(5, "Nebula Earbuds", "Electronics", 89.99, 4.5, Color(0xFFE91E63), "COSMIC-005"),
    Product(6, "Lunar Desk Lamp", "Home", 39.99, 4.4, Color(0xFF00BCD4), "COSMIC-006"),
    Product(7, "Whole Milk", "Groceries", 3.49, 4.7, Color(0xFF5C6BC0), "COSMIC-007"),
    Product(8, "Large Eggs", "Groceries", 4.29, 4.8, Color(0xFFFFB300), "COSMIC-008"),
    Product(9, "Bananas", "Groceries", 1.29, 4.6, Color(0xFFFFC107), "COSMIC-009"),
    Product(10, "Strawberries", "Groceries", 4.99, 4.7, Color(0xFFE53935), "COSMIC-010"),
    Product(11, "Chicken Breast", "Groceries", 8.99, 4.5, Color(0xFF8D6E63), "COSMIC-011"),
    Product(12, "Sourdough Bread", "Groceries", 4.49, 4.6, Color(0xFF795548), "COSMIC-012"),
    Product(13, "Pasta", "Pantry", 1.79, 4.5, Color(0xFFFF9800), "COSMIC-013"),
    Product(14, "Rice", "Pantry", 6.49, 4.6, Color(0xFF9CCC65), "COSMIC-014"),
    Product(15, "Olive Oil", "Pantry", 10.99, 4.8, Color(0xFF7CB342), "COSMIC-015"),
    Product(16, "Coffee", "Pantry", 9.49, 4.7, Color(0xFF6D4C41), "COSMIC-016"),
    Product(17, "Paper Towels", "Household", 7.99, 4.6, Color(0xFF29B6F6), "COSMIC-017"),
    Product(18, "Laundry Detergent", "Household", 12.99, 4.7, Color(0xFF42A5F5), "COSMIC-018"),
    Product(19, "Dish Soap", "Household", 3.29, 4.5, Color(0xFF26A69A), "COSMIC-019"),
    Product(20, "Toothpaste", "Personal Care", 3.99, 4.6, Color(0xFF26C6DA), "COSMIC-020"),
    Product(21, "Shampoo", "Personal Care", 7.49, 4.4, Color(0xFFAB47BC), "COSMIC-021"),
    Product(22, "Hand Soap", "Personal Care", 2.99, 4.5, Color(0xFFEC407A), "COSMIC-022"),
    Product(23, "Dog Food", "Pet Supplies", 18.99, 4.8, Color(0xFF8D6E63), "COSMIC-023"),
    Product(24, "Cat Litter", "Pet Supplies", 14.49, 4.6, Color(0xFF78909C), "COSMIC-024"),
    Product(25, "Baby Wipes", "Baby", 5.49, 4.7, Color(0xFF64B5F6), "COSMIC-025"),
    Product(26, "Diapers", "Baby", 24.99, 4.8, Color(0xFF9575CD), "COSMIC-026")
)

class CartManager(context: Context, username: String) {
    private val normalizedUsername = username.trim().lowercase()
    private val prefs: SharedPreferences =
        context.getSharedPreferences("cosmic_emporium_cart", Context.MODE_PRIVATE)

    fun getCartItems(): Map<Int, Int> {
        val json = prefs.getString("cart_$normalizedUsername", "") ?: ""
        if (json.isBlank()) return emptyMap()
        return try {
            json.split(",")
                .filter { it.contains(":") }
                .associate {
                    val parts = it.split(":")
                    parts[0].toInt() to parts[1].toInt()
                }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun saveCartItems(cartMap: Map<Int, Int>) {
        val serialized = cartMap.entries.joinToString(",") { "${it.key}:${it.value}" }
        prefs.edit().putString("cart_$normalizedUsername", serialized).apply()
    }

    fun addItem(productId: Int): Map<Int, Int> {
        val current = getCartItems().toMutableMap()
        current[productId] = (current[productId] ?: 0) + 1
        saveCartItems(current)
        return current
    }

    fun removeItem(productId: Int): Map<Int, Int> {
        val current = getCartItems().toMutableMap()
        val existing = current[productId] ?: 0
        if (existing > 1) {
            current[productId] = existing - 1
        } else {
            current.remove(productId)
        }
        saveCartItems(current)
        return current
    }

    fun clearCart(): Map<Int, Int> {
        prefs.edit().remove("cart_$normalizedUsername").apply()
        return emptyMap()
    }

    fun getRecentlyViewed(): List<Int> = prefs.getString("recent_$normalizedUsername", "")
        ?.split(",")?.mapNotNull { it.toIntOrNull() } ?: emptyList()

    fun recordRecentlyViewed(productId: Int): List<Int> {
        val updated = (listOf(productId) + getRecentlyViewed().filterNot { it == productId }).take(8)
        prefs.edit().putString("recent_$normalizedUsername", updated.joinToString(",")).apply()
        return updated
    }

    fun getRecentOrders(): List<String> = prefs.getString("orders_$normalizedUsername", "")
        ?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()

    fun recordOrder(itemCount: Int, total: Double): List<String> {
        val date = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date())
        val order = "$date|$itemCount|${String.format(Locale.US, "%.2f", total)}"
        val updated = (listOf(order) + getRecentOrders()).take(20)
        prefs.edit().putString("orders_$normalizedUsername", updated.joinToString("\n")).apply()
        return updated
    }

    fun getShoppingLists(): List<String> = prefs.getString("lists_$normalizedUsername", "")
        ?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()

    fun addShoppingList(name: String): List<String> {
        val updated = (getShoppingLists() + name.trim()).distinctBy { it.lowercase() }
        prefs.edit().putString("lists_$normalizedUsername", updated.joinToString("\n")).apply()
        return updated
    }

    fun getAboutYouCategories(): Set<String> = prefs.getString("about_you_$normalizedUsername", "")
        ?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet()

    fun saveAboutYouCategories(categories: Set<String>) {
        prefs.edit().putString("about_you_$normalizedUsername", categories.joinToString(",")).apply()
    }

    fun getPreferredCategory(): String = prefs.getString("preferred_department_$normalizedUsername", "All") ?: "All"
    fun savePreferredCategory(category: String) = prefs.edit().putString("preferred_department_$normalizedUsername", category).apply()
    fun getAutoContrast(): Boolean = prefs.getBoolean("auto_contrast_$normalizedUsername", true)
    fun saveAutoContrast(enabled: Boolean) = prefs.edit().putBoolean("auto_contrast_$normalizedUsername", enabled).apply()
    fun getMotionSafety(): Boolean = prefs.getBoolean("motion_safety_$normalizedUsername", false)
    fun saveMotionSafety(enabled: Boolean) = prefs.edit().putBoolean("motion_safety_$normalizedUsername", enabled).apply()
    fun getSpeakResults(): Boolean = prefs.getBoolean("speak_results_$normalizedUsername", true)
    fun saveSpeakResults(enabled: Boolean) = prefs.edit().putBoolean("speak_results_$normalizedUsername", enabled).apply()

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    username: String,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    val context = LocalContext.current
    val cartManager = remember(username) { CartManager(context, username) }

    // Persistent cart state loaded per-account
    var cartItems by remember(username) { mutableStateOf(cartManager.getCartItems()) }
    var showCartDialog by remember { mutableStateOf(false) }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showMenuSheet by remember { mutableStateOf(false) }
    var showCreateListDialog by remember { mutableStateOf(false) }
    var showPreferredDepartmentMenu by remember { mutableStateOf(false) }
    var profileDialog by remember { mutableStateOf<String?>(null) }
    var newListName by remember { mutableStateOf("") }
    var selectedDestination by remember { mutableStateOf("Home") }
    var preferredDepartment by remember(username) { mutableStateOf(cartManager.getPreferredCategory()) }
    var recentlyViewed by remember(username) { mutableStateOf(cartManager.getRecentlyViewed()) }
    var recentOrders by remember(username) { mutableStateOf(cartManager.getRecentOrders()) }
    var shoppingLists by remember(username) { mutableStateOf(cartManager.getShoppingLists()) }
    var aboutYouCategories by remember(username) { mutableStateOf(cartManager.getAboutYouCategories()) }
    var selectedCategory by remember(username) { mutableStateOf(cartManager.getPreferredCategory()) }
    var autoContrastEnabled by remember(username) { mutableStateOf(cartManager.getAutoContrast()) }
    var motionSafetyEnabled by remember(username) { mutableStateOf(cartManager.getMotionSafety()) }
    var speakResultsEnabled by remember(username) { mutableStateOf(cartManager.getSpeakResults()) }
    var isDimRoom by remember { mutableStateOf(false) }
    var fastMovementDetected by remember { mutableStateOf(false) }
    var locationPermissionGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
    }
    var pendingLocationAction by remember { mutableStateOf<String?>(null) }
    var barcodeResult by remember { mutableStateOf<String?>(null) }
    var searchText by remember { mutableStateOf("") }
    var showSuggestions by remember { mutableStateOf(false) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var productReviews by remember { mutableStateOf(emptyList<ProductReview>()) }
    var isLoadingReviews by remember { mutableStateOf(false) }
    var reviewLoadError by remember { mutableStateOf<String?>(null) }
    var cardNumber by remember { mutableStateOf("") }
    var billingAddress by remember { mutableStateOf("") }
    var cardCcv by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var checkoutError by remember { mutableStateOf<String?>(null) }
    val searchFocusRequester = remember { FocusRequester() }
    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()
    BackHandler(enabled = selectedProduct != null) { selectedProduct = null }
    val ttsReady = remember { mutableStateOf(false) }
    val textToSpeech = remember(context) {
        TextToSpeech(context) { status -> ttsReady.value = status == TextToSpeech.SUCCESS }
    }
    val scannerOptions = remember {
        GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E
            )
            .allowManualInput()
            .enableAutoZoom()
            .build()
    }
    val barcodeScanner = remember(context) { GmsBarcodeScanning.getClient(context, scannerOptions) }
    val sensorManager = remember(context) { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val lightSensor = remember(sensorManager) { sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) }

    fun speak(text: String) {
        if (speakResultsEnabled && ttsReady.value) {
            textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "shopping-result")
        }
    }

    fun launchNearbyStores() {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        fun openMap(location: Location?) {
            val uri = if (location != null) {
                Uri.parse("geo:${location.latitude},${location.longitude}?q=supermarkets")
            } else {
                Uri.parse("geo:0,0?q=supermarkets")
            }
            try {
                val googleMapsIntent = Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.apps.maps")
                if (googleMapsIntent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(googleMapsIntent)
                } else {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                }
            } catch (_: Exception) {
                Toast.makeText(context, "No maps app is available.", Toast.LENGTH_SHORT).show()
            }
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val provider = if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    LocationManager.GPS_PROVIDER
                } else {
                    LocationManager.NETWORK_PROVIDER
                }
                locationManager.getCurrentLocation(provider, null, context.mainExecutor) { location -> openMap(location) }
            } else {
                val location = locationManager.getProviders(true)
                    .mapNotNull { provider -> locationManager.getLastKnownLocation(provider) }
                    .maxByOrNull { it.time }
                openMap(location)
            }
        } catch (_: Exception) {
            openMap(null)
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        locationPermissionGranted = granted
        when (pendingLocationAction) {
            "maps" -> if (granted) launchNearbyStores() else {
                Toast.makeText(context, "Location is needed to center Maps on you.", Toast.LENGTH_SHORT).show()
            }
            "safety" -> if (granted) {
                motionSafetyEnabled = true
                cartManager.saveMotionSafety(true)
            } else {
                Toast.makeText(context, "Location permission is needed for movement safety.", Toast.LENGTH_SHORT).show()
            }
        }
        pendingLocationAction = null
    }

    fun requestLocation(action: String) {
        if (locationPermissionGranted) {
            if (action == "maps") launchNearbyStores()
            if (action == "safety") {
                motionSafetyEnabled = true
                cartManager.saveMotionSafety(true)
            }
        } else {
            pendingLocationAction = action
            locationPermissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spokenText.isNullOrBlank()) {
            selectedDestination = "Home"
            searchText = spokenText
            showSuggestions = true
            speak("Searching the catalog for $spokenText")
        }
    }

    fun startVoiceSearch() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Say an item to search for")
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Voice search is not available on this device.", Toast.LENGTH_SHORT).show()
        }
    }

    fun scanBarcode() {
        barcodeScanner.startScan()
            .addOnSuccessListener { barcode ->
                val code = barcode.rawValue.orEmpty()
                val product = sampleProducts.firstOrNull { it.barcode.equals(code, ignoreCase = true) }
                barcodeResult = if (product != null) {
                    speak("${product.name}. Catalog price ${product.price} dollars.")
                    "${product.name}\nCatalog price: $${String.format(Locale.US, "%.2f", product.price)}"
                } else {
                    "No matching item was found in this store catalog for barcode $code."
                }
            }
            .addOnFailureListener {
                Toast.makeText(context, "Barcode scanner could not start. Check Google Play services.", Toast.LENGTH_LONG).show()
            }
    }

    DisposableEffect(textToSpeech) {
        onDispose {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
    }

    DisposableEffect(autoContrastEnabled, lightSensor) {
        if (!autoContrastEnabled || lightSensor == null) {
            isDimRoom = false
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    isDimRoom = (event?.values?.firstOrNull() ?: Float.MAX_VALUE) < 10f
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(listener, lightSensor, SensorManager.SENSOR_DELAY_NORMAL)
            onDispose { sensorManager.unregisterListener(listener) }
        }
    }

    DisposableEffect(motionSafetyEnabled, locationPermissionGranted) {
        if (!motionSafetyEnabled || !locationPermissionGranted) {
            fastMovementDetected = false
            onDispose { }
        } else {
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    fastMovementDetected = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                        location.hasSpeed() && location.speed >= 10f
                }
            }
            try {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    4_000L,
                    0f,
                    listener,
                    Looper.getMainLooper()
                )
            } catch (_: Exception) {
                fastMovementDetected = false
            }
            onDispose { runCatching { locationManager.removeUpdates(listener) } }
        }
    }

    // Always keep cart synchronized to the current logged in account
    LaunchedEffect(username) {
        cartItems = cartManager.getCartItems()
    }

    DisposableEffect(selectedProduct?.id) {
        val product = selectedProduct
        if (product == null) {
            productReviews = emptyList()
            isLoadingReviews = false
            reviewLoadError = null
            onDispose { }
        } else {
            isLoadingReviews = true
            reviewLoadError = null
            val registration = ProductReviewsRepository.observe(context, product.id) { reviews ->
                productReviews = reviews
                reviewLoadError = null
                isLoadingReviews = false
            }
            onDispose { registration.close() }
        }
    }

    val categories = listOf("All", "Groceries", "Pantry", "Household", "Personal Care", "Electronics", "Apparel", "Home", "Pet Supplies", "Baby", "Gear")

    val totalCartCount = cartItems.values.sum()
    val totalPrice = cartItems.entries.sumOf { (id, qty) ->
        val product = sampleProducts.find { it.id == id }
        (product?.price ?: 0.0) * qty
    }

    val matchingSuggestions = sampleProducts.filter { product ->
        searchText.isNotBlank() &&
            (product.name.contains(searchText, ignoreCase = true) ||
                product.category.contains(searchText, ignoreCase = true))
    }.take(5)
    val filteredProducts = sampleProducts.filter { product ->
        (selectedCategory == "All" || product.category == selectedCategory) &&
            (searchText.isBlank() || product.name.contains(searchText, ignoreCase = true) ||
                product.category.contains(searchText, ignoreCase = true))
    }

    val baseColorScheme = MaterialTheme.colorScheme
    val screenColorScheme = if (isDimRoom) {
        darkColorScheme(
            primary = Color(0xFFFFFF00),
            onPrimary = Color.Black,
            secondary = Color(0xFF80DEEA),
            onSecondary = Color.Black,
            background = Color.Black,
            onBackground = Color.White,
            surface = Color(0xFF050505),
            onSurface = Color.White,
            surfaceVariant = Color(0xFF202020),
            onSurfaceVariant = Color.White,
            primaryContainer = Color(0xFF2A2A00),
            onPrimaryContainer = Color.White
        )
    } else baseColorScheme
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(fastMovementDetected) {
        if (fastMovementDetected) keyboardController?.hide()
    }

    MaterialTheme(colorScheme = screenColorScheme) {
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                if (selectedDestination == "Home") "Cosmic Emporium" else "My profile",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (selectedDestination == "Home") "Hello, $username" else "Shopping hub for $username",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    actions = {
                        if (selectedProduct != null) {
                            TextButton(onClick = { selectedProduct = null }) { Text("Back") }
                        }
                    }
                )
                if (selectedDestination == "Home" && selectedProduct == null) Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = {
                            searchText = it
                            showSuggestions = it.isNotBlank()
                        },
                        modifier = Modifier.fillMaxWidth().focusRequester(searchFocusRequester),
                        placeholder = { Text("Search items") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { startVoiceSearch() }, contentPadding = PaddingValues(horizontal = 4.dp)) {
                                    Text("Mic", fontSize = 12.sp)
                                }
                                TextButton(onClick = { scanBarcode() }, contentPadding = PaddingValues(horizontal = 4.dp)) {
                                    Text("Scan", fontSize = 12.sp)
                                }
                                if (searchText.isNotEmpty()) {
                                    TextButton(onClick = {
                                        searchText = ""
                                        showSuggestions = false
                                    }) { Text("Clear") }
                                }
                            }
                        },
                        singleLine = true
                    )
                    DropdownMenu(
                        expanded = showSuggestions && matchingSuggestions.isNotEmpty(),
                        onDismissRequest = { showSuggestions = false },
                        modifier = Modifier.fillMaxWidth(0.92f)
                    ) {
                        matchingSuggestions.forEach { product ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(product.name, fontWeight = FontWeight.Medium)
                                        Text(
                                            product.category,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = {
                                    searchText = product.name
                                    selectedCategory = "All"
                                    recentlyViewed = cartManager.recordRecentlyViewed(product.id)
                                    selectedProduct = product
                                    showSuggestions = false
                                }
                            )
                        }
                    }
                }
                if (selectedDestination == "Home" && selectedProduct == null) Spacer(Modifier.height(8.dp))
            }
        },
        bottomBar = {
            if (selectedProduct == null) {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedDestination == "Home",
                    onClick = {
                        selectedDestination = "Home"
                        selectedCategory = preferredDepartment
                        searchText = ""
                        showSuggestions = false
                        coroutineScope.launch { gridState.animateScrollToItem(0) }
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedDestination == "Me",
                    onClick = { selectedDestination = "Me" },
                    icon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                    label = { Text("Me") }
                )
                NavigationBarItem(
                    selected = showCartDialog,
                    onClick = { showCartDialog = true },
                    icon = {
                        BadgedBox(badge = {
                            if (totalCartCount > 0) Badge { Text("$totalCartCount") }
                        }) { Icon(Icons.Default.ShoppingCart, contentDescription = null) }
                    },
                    label = { Text("Cart") }
                )
                NavigationBarItem(
                    selected = showMenuSheet,
                    onClick = { showMenuSheet = true },
                    icon = { Icon(Icons.Default.Menu, contentDescription = null) },
                    label = { Text("Menu") }
                )
            }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (selectedProduct != null) {
                val product = selectedProduct!!
                ProductDetailContent(
                    product = product,
                    reviews = productReviews,
                    isLoadingReviews = isLoadingReviews,
                    reviewLoadError = reviewLoadError,
                    onAddToCart = {
                        cartItems = cartManager.addItem(product.id)
                        Toast.makeText(context, "Saved ${product.name} to cart!", Toast.LENGTH_SHORT).show()
                    },
                    onSubmitReview = { rating, comment, onComplete ->
                        ProductReviewsRepository.add(
                            context,
                            product.id,
                            username.lowercase(),
                            username,
                            rating,
                            comment,
                            onComplete
                        )
                    }
                )
            } else if (selectedDestination == "Home") {
                ScrollableTabRow(
                    selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0),
                    edgePadding = 16.dp,
                    divider = {}
                ) {
                    categories.forEach { category ->
                        Tab(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = category
                                cartManager.savePreferredCategory(category)
                                preferredDepartment = category
                            },
                            text = { Text(category) }
                        )
                    }
                }

                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize().weight(1f)
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(18.dp)) {
                                Text("Today's deals", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("Cosmic finds picked for you. Explore gadgets and save on your next favorite.")
                                TextButton(onClick = { selectedCategory = "Electronics" }) {
                                    Text("Shop electronics deals")
                                }
                            }
                        }
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text("Recommended for you", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(filteredProducts) { product ->
                        ProductCard(
                            product = product,
                            onView = {
                                selectedProduct = product
                                recentlyViewed = cartManager.recordRecentlyViewed(product.id)
                            },
                            onAddToCart = {
                                recentlyViewed = cartManager.recordRecentlyViewed(product.id)
                                cartItems = cartManager.addItem(product.id)
                                Toast.makeText(context, "Saved ${product.name} to cart!", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Recently viewed", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (recentlyViewed.isEmpty()) {
                                Text("Items you add to your cart will appear here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                recentlyViewed.mapNotNull { id -> sampleProducts.find { it.id == id } }.forEach { product ->
                                    Text("${product.name}  ·  ${product.category}")
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Profile", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Signed in as $username")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = onLogout) { Text("Sign out") }
                                TextButton(onClick = { showDeleteAccountDialog = true }) {
                                    Text("Delete account", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Recent orders", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (recentOrders.isEmpty()) Text("Your orders will appear here.")
                            recentOrders.take(3).forEach { order ->
                                val parts = order.split("|")
                                if (parts.size == 3) Text("${parts[0]} · ${parts[1]} items · $${parts[2]}")
                            }
                            TextButton(onClick = { profileDialog = "Orders" }) { Text("View all orders") }
                        }
                    }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Your lists", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (shoppingLists.isEmpty()) Text("Create a list to keep shopping ideas together.")
                            shoppingLists.forEach { Text(it) }
                            TextButton(onClick = { newListName = ""; showCreateListDialog = true }) { Text("Create a list") }
                        }
                    }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Shopping settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Box {
                                TextButton(onClick = { showPreferredDepartmentMenu = true }) {
                                    Text("Default department: $preferredDepartment")
                                }
                                DropdownMenu(
                                    expanded = showPreferredDepartmentMenu,
                                    onDismissRequest = { showPreferredDepartmentMenu = false }
                                ) {
                                    categories.forEach { category ->
                                        DropdownMenuItem(
                                            text = { Text(category) },
                                            onClick = {
                                                preferredDepartment = category
                                                selectedCategory = category
                                                cartManager.savePreferredCategory(category)
                                                showPreferredDepartmentMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                            SettingSwitchRow(
                                title = "Auto contrast in dark rooms",
                                subtitle = if (lightSensor == null) "Light sensor unavailable" else if (isDimRoom) "Dim room detected" else "Adapts to room lighting",
                                checked = autoContrastEnabled,
                                onCheckedChange = {
                                    autoContrastEnabled = it
                                    cartManager.saveAutoContrast(it)
                                }
                            )
                            SettingSwitchRow(
                                title = "Movement safety",
                                subtitle = if (motionSafetyEnabled && !locationPermissionGranted) "Location permission needed" else "Pause shopping above 36 km/h (22 mph)",
                                checked = motionSafetyEnabled,
                                onCheckedChange = {
                                    if (it) requestLocation("safety") else {
                                        motionSafetyEnabled = false
                                        fastMovementDetected = false
                                        cartManager.saveMotionSafety(false)
                                    }
                                }
                            )
                            SettingSwitchRow(
                                title = "Speak search and scan results",
                                subtitle = "Read item matches and catalog prices aloud",
                                checked = speakResultsEnabled,
                                onCheckedChange = {
                                    speakResultsEnabled = it
                                    cartManager.saveSpeakResults(it)
                                }
                            )
                        }
                    }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("About You", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Choose departments you would like to see more often.")
                            categories.drop(1).forEach { category ->
                                val selected = category in aboutYouCategories
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        aboutYouCategories = if (selected) aboutYouCategories - category else aboutYouCategories + category
                                        cartManager.saveAboutYouCategories(aboutYouCategories)
                                    },
                                    label = { Text(category) }
                                )
                            }
                            TextButton(onClick = { profileDialog = "Account settings" }) { Text("Account settings") }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text("Delete account?") },
            text = { Text("This removes your app account from this device. You will need to create it again to use it here.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteAccountDialog = false
                    onDeleteAccount()
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showCreateListDialog) {
        AlertDialog(
            onDismissRequest = { showCreateListDialog = false },
            title = { Text("Create a list") },
            text = {
                OutlinedTextField(
                    value = newListName,
                    onValueChange = { newListName = it },
                    label = { Text("List name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newListName.isNotBlank()) {
                        shoppingLists = cartManager.addShoppingList(newListName)
                        showCreateListDialog = false
                    }
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateListDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showMenuSheet) {
        ModalBottomSheet(onDismissRequest = { showMenuSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Menu", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                val menuItems = listOf("Orders", "Lists", "Departments  •  All") +
                    categories.drop(1) +
                    listOf("Find nearby stores", "Scan a barcode", "About You", "Account settings", "Recently viewed", "Help & extra features", "Sign out", "Delete account")
                menuItems.forEach { menuItem ->
                    TextButton(
                        onClick = {
                            showMenuSheet = false
                            when (menuItem) {
                                "Departments  •  All" -> {
                                    selectedDestination = "Home"
                                    selectedCategory = "All"
                                    searchText = ""
                                }
                                in categories -> {
                                    selectedDestination = "Home"
                                    selectedCategory = menuItem
                                    searchText = ""
                                    cartManager.savePreferredCategory(menuItem)
                                    preferredDepartment = menuItem
                                }
                                "Find nearby stores" -> requestLocation("maps")
                                "Scan a barcode" -> scanBarcode()
                                "Sign out" -> onLogout()
                                "Delete account" -> showDeleteAccountDialog = true
                                else -> {
                                    selectedDestination = "Me"
                                    profileDialog = menuItem
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(menuItem, modifier = Modifier.fillMaxWidth())
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (profileDialog != null) {
        val dialogContent = when (profileDialog) {
            "Orders" -> recentOrders.takeIf { it.isNotEmpty() }
                ?.joinToString("\n") { order ->
                    val parts = order.split("|")
                    if (parts.size == 3) "${parts[0]} · ${parts[1]} items · $${parts[2]}" else order
                } ?: "No orders yet."
            "Lists" -> shoppingLists.takeIf { it.isNotEmpty() }?.joinToString("\n") ?: "You have not created any lists yet."
            "Account settings" -> "Signed in as $username. Use the profile page to sign out or delete this device account."
            "About You" -> if (aboutYouCategories.isEmpty()) "Choose departments in your profile to tailor recommendations."
                else "Your interests: ${aboutYouCategories.joinToString()}."
            "Recently viewed" -> recentlyViewed.mapNotNull { id -> sampleProducts.find { it.id == id } }
                .joinToString("\n") { it.name }.ifBlank { "No recently viewed items yet." }
            else -> "Browse departments, manage your lists, and review your shopping activity here."
        }
        AlertDialog(
            onDismissRequest = { profileDialog = null },
            title = { Text(profileDialog ?: "") },
            text = { Text(dialogContent) },
            confirmButton = {
                TextButton(onClick = { profileDialog = null }) { Text("Close") }
            }
        )
    }

    // Interactive Shopping Cart Modal Dialog
    if (showCartDialog) {
        AlertDialog(
            onDismissRequest = { showCartDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Your Cart", fontWeight = FontWeight.Bold)
                    if (cartItems.isNotEmpty()) {
                        TextButton(onClick = {
                            cartItems = cartManager.clearCart()
                            Toast.makeText(context, "Cart cleared", Toast.LENGTH_SHORT).show()
                        }, modifier = Modifier.rainbowHoverOutline()) {
                            Text("Clear All", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            text = {
                if (cartItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Your shopping cart is empty.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    Column {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 280.dp)
                        ) {
                            items(cartItems.entries.toList()) { (id, qty) ->
                                val product = sampleProducts.find { it.id == id }
                                if (product != null) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(product.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                            Text("$${product.price} x $qty", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { cartItems = cartManager.removeItem(product.id) },
                                                modifier = Modifier.size(32.dp).rainbowHoverOutline()
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = "Remove", modifier = Modifier.size(18.dp))
                                            }
                                            Text("$qty", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                                            IconButton(
                                                onClick = { cartItems = cartManager.addItem(product.id) },
                                                modifier = Modifier.size(32.dp).rainbowHoverOutline()
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                    HorizontalDivider()
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Amount:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("$${String.format("%.2f", totalPrice)}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            },
            confirmButton = {
                if (cartItems.isNotEmpty()) {
                    Button(
                        modifier = Modifier.rainbowHoverOutline(),
                        onClick = {
                            checkoutError = null
                            showCartDialog = false
                            showCheckoutDialog = true
                        }
                    ) {
                        Text("Checkout ($totalCartCount)")
                    }
                } else {
                    Button(onClick = { showCartDialog = false }, modifier = Modifier.rainbowHoverOutline()) {
                        Text("Close")
                    }
                }
            },
            dismissButton = {
                if (cartItems.isNotEmpty()) {
                    TextButton(onClick = { showCartDialog = false }, modifier = Modifier.rainbowHoverOutline()) {
                        Text("Close")
                    }
                }
            }
        )
    }

    if (showCheckoutDialog) {
        AlertDialog(
            onDismissRequest = { showCheckoutDialog = false },
            title = { Text("Checkout") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (checkoutError != null) {
                        Text(checkoutError!!, color = MaterialTheme.colorScheme.error)
                    }
                    OutlinedTextField(
                        value = cardNumber,
                        onValueChange = { value ->
                            cardNumber = value.filter { it.isDigit() }.take(19)
                            checkoutError = null
                        },
                        label = { Text("Credit card number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = billingAddress,
                        onValueChange = {
                            billingAddress = it
                            checkoutError = null
                        },
                        label = { Text("Address") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = cardCcv,
                            onValueChange = { value ->
                                cardCcv = value.filter { it.isDigit() }.take(4)
                                checkoutError = null
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("CCV") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = cardExpiry,
                            onValueChange = { value ->
                                val digits = value.filter { it.isDigit() }.take(4)
                                cardExpiry = if (digits.length > 2) {
                                    "${digits.take(2)}/${digits.drop(2)}"
                                } else {
                                    digits
                                }
                                checkoutError = null
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("Date (MM/YY)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val digits = cardNumber.filter { it.isDigit() }
                    val validExpiry = cardExpiry.matches(Regex("(0[1-9]|1[0-2])/[0-9]{2}"))
                    if (digits.length !in 13..19) {
                        checkoutError = "Enter a valid credit card number."
                    } else if (billingAddress.isBlank()) {
                        checkoutError = "Enter your address."
                    } else if (cardCcv.length !in 3..4) {
                        checkoutError = "Enter a valid CCV."
                    } else if (!validExpiry) {
                        checkoutError = "Enter the date as MM/YY."
                    } else {
                        recentOrders = cartManager.recordOrder(cartItems.values.sum(), totalPrice)
                        cartItems = cartManager.clearCart()
                        showCheckoutDialog = false
                        cardNumber = ""
                        billingAddress = ""
                        cardCcv = ""
                        cardExpiry = ""
                        Toast.makeText(
                            context,
                            "Order placed successfully! Thank you for shopping with Cosmic Emporium!",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }) {
                    Text("Place order ($${String.format("%.2f", totalPrice)})")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCheckoutDialog = false
                    showCartDialog = true
                }) {
                    Text("Back to cart")
                }
            }
        )
    }
    if (barcodeResult != null) {
        AlertDialog(
            onDismissRequest = { barcodeResult = null },
            title = { Text("Barcode price lookup") },
            text = { Text(barcodeResult ?: "") },
            confirmButton = {
                TextButton(onClick = { barcodeResult = null }) { Text("Done") }
            }
        )
    }
    if (motionSafetyEnabled && fastMovementDetected) {
        Box(
            modifier = Modifier.fillMaxSize().zIndex(20f).background(Color(0xF5000000)),
            contentAlignment = Alignment.Center
        ) {
            Card(modifier = Modifier.fillMaxWidth().padding(28.dp)) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Shopping paused", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Movement safety detected vehicle-speed travel. Shopping controls will return when you stop.")
                }
            }
        }
    }
    }
}

@Composable
private fun ProductDetailContent(
    product: Product,
    reviews: List<ProductReview>,
    isLoadingReviews: Boolean,
    reviewLoadError: String?,
    onAddToCart: () -> Unit,
    onSubmitReview: (Int, String, (Boolean, String?) -> Unit) -> Unit
) {
    var selectedRating by remember(product.id) { mutableIntStateOf(0) }
    var reviewComment by remember(product.id) { mutableStateOf("") }
    var reviewError by remember(product.id) { mutableStateOf<String?>(null) }
    val averageRating = if (reviews.isEmpty()) product.rating else reviews.map { it.rating }.average()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .background(Brush.verticalGradient(listOf(product.badgeColor.copy(alpha = 0.34f), product.badgeColor.copy(alpha = 0.08f)))),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(product.imageEmoji(), fontSize = 92.sp)
                    Text(product.category.uppercase(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text(product.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("$${String.format(Locale.US, "%.2f", product.price)}", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text("★ ${String.format(Locale.US, "%.1f", averageRating)}  ·  ${reviews.size} reviews", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Button(onClick = onAddToCart, modifier = Modifier.fillMaxWidth().height(50.dp)) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Add to cart")
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("About this item", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(product.descriptionText())
                Text("Catalog code: ${product.barcode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text("Ratings & reviews", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            "Reviews are visible to every account on this device.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (isLoadingReviews) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Text("Loading reviews…")
            }
        }
        if (reviewLoadError != null) {
            Text(reviewLoadError, color = MaterialTheme.colorScheme.error)
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Rate this item", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { rating ->
                        TextButton(onClick = { selectedRating = rating }) {
                            Text(if (rating <= selectedRating) "★" else "☆", fontSize = 28.sp, color = Color(0xFFFFB300))
                        }
                    }
                }
                OutlinedTextField(
                    value = reviewComment,
                    onValueChange = { reviewComment = it; reviewError = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Write a review") },
                    placeholder = { Text("What should other shoppers know?") },
                    minLines = 3
                )
                if (reviewError != null) Text(reviewError!!, color = MaterialTheme.colorScheme.error)
                Button(
                    onClick = {
                        when {
                            selectedRating == 0 -> reviewError = "Choose a star rating first."
                            reviewComment.isBlank() -> reviewError = "Add a short comment to submit your review."
                            else -> {
                                onSubmitReview(selectedRating, reviewComment) { success, error ->
                                    if (success) {
                                        selectedRating = 0
                                        reviewComment = ""
                                        reviewError = null
                                    } else {
                                        reviewError = error ?: "Could not publish review."
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.End)
                ) { Text("Submit review") }
            }
        }
        if (reviews.isEmpty()) {
            Text("Be the first to review this item.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            reviews.forEach { review ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(review.username, fontWeight = FontWeight.SemiBold)
                            Text(review.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${"★".repeat(review.rating)}${"☆".repeat(5 - review.rating)}", color = Color(0xFFFFB300))
                        Text(review.comment)
                    }
                }
            }
        }
    }
}

private fun Product.descriptionText(): String = when (category) {
    "Groceries" -> "$name is a convenient everyday grocery pick, selected for freshness and dependable quality."
    "Pantry" -> "$name is a versatile pantry staple for quick meals, family recipes, and weekly restocking."
    "Household" -> "$name helps keep everyday household routines simple, tidy, and well supplied."
    "Personal Care" -> "$name is an everyday personal care essential made for a comfortable daily routine."
    "Pet Supplies" -> "$name supports your pet's daily care with a practical, reliable household essential."
    "Baby" -> "$name is a useful nursery staple for everyday care at home or on the go."
    "Electronics" -> "$name pairs dependable performance with a clean, practical design for everyday use."
    "Apparel" -> "$name is a comfortable, versatile wardrobe piece designed for regular wear."
    "Home" -> "$name adds useful function and a polished touch to your living space."
    else -> "$name is a versatile everyday essential, selected for quality, usefulness, and lasting value."
}

private fun Product.imageEmoji(): String = when (name) {
    "Cosmic Hoodie" -> "👕"
    "Quantum Telescope" -> "🔭"
    "Starlight Watch" -> "⌚"
    "Orbital Backpack" -> "🎒"
    "Nebula Earbuds" -> "🎧"
    "Lunar Desk Lamp" -> "💡"
    "Whole Milk" -> "🥛"
    "Large Eggs" -> "🥚"
    "Bananas" -> "🍌"
    "Strawberries" -> "🍓"
    "Chicken Breast" -> "🍗"
    "Sourdough Bread" -> "🍞"
    "Pasta" -> "🍝"
    "Rice" -> "🍚"
    "Olive Oil" -> "🫒"
    "Coffee" -> "☕"
    "Paper Towels" -> "🧻"
    "Laundry Detergent" -> "🧺"
    "Dish Soap", "Hand Soap" -> "🧼"
    "Toothpaste" -> "🦷"
    "Shampoo" -> "🧴"
    "Dog Food" -> "🐕"
    "Cat Litter" -> "🐈"
    "Baby Wipes" -> "🧻"
    "Diapers" -> "🍼"
    else -> "🛍️"
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ProductCard(
    product: Product,
    onView: () -> Unit,
    onAddToCart: () -> Unit
) {
    ElevatedCard(
        onClick = onView,
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Color Banner / Category
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(product.badgeColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = product.category,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = product.badgeColor
                )
            }

            Column {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${product.rating}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$${product.price}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Button(
                    onClick = onAddToCart,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                        .rainbowHoverOutline()
                ) {
                    Text("Add", fontSize = 12.sp)
                }
            }
        }
    }
}
