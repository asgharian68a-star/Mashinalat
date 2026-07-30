package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.AppLanguage
import com.example.ui.components.MaterialLanguageHelper
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.AmberYellow

private enum class MaterialMarketTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    EXPLORE("Marketplace", Icons.Default.Storefront),
    RFQ_PORTAL("RFQ Portal", Icons.Default.Description),
    POST_MATERIAL("Sell / Post", Icons.Default.AddBusiness),
    MAP_SUPPLIERS("Nearby Suppliers", Icons.Default.Map),
    ORDERS_TRACKING("Orders & Tracking", Icons.Default.LocalShipping)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialsScreen(
    country: String,
    products: List<MaterialProduct>,
    cartItems: List<MaterialCartItem>,
    rfqRequests: List<RFQRequest>,
    orders: List<MaterialOrder>,
    wishlistIds: Set<String>,
    walletBalance: Double,
    onToggleWishlist: (String) -> Unit,
    onAddToCart: (MaterialProduct, Double, MaterialOfferType) -> Unit,
    onRemoveFromCart: (String) -> Unit,
    onSubmitRFQ: (RFQRequest) -> Unit,
    onPlaceOrder: (List<MaterialCartItem>, Double, Double, Double, String, String, String) -> Unit,
    onPostMaterial: (MaterialProduct) -> Unit
) {
    var selectedLanguage by remember { mutableStateOf(AppLanguage.ENGLISH) }
    var selectedTab by remember { mutableStateOf(MaterialMarketTab.EXPLORE) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf<MaterialCategory?>(null) }
    var selectedOfferTypeFilter by remember { mutableStateOf<MaterialOfferType?>(null) }

    // Dialog & Detail states
    var selectedProductForDetail by remember { mutableStateOf<MaterialProduct?>(null) }
    var selectedProductForCompare by remember { mutableStateOf<MaterialProduct?>(null) }
    var showCartModal by remember { mutableStateOf(false) }
    var showWishlistModal by remember { mutableStateOf(false) }
    var showVideoPlayerModal by remember { mutableStateOf<String?>(null) }
    var showInvoiceOrder by remember { mutableStateOf<MaterialOrder?>(null) }

    // Helper for multi-language string retrieval
    fun tr(key: String): String = MaterialLanguageHelper.getTranslation(key, selectedLanguage)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = tr("marketplace_title"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Country: $country | Wallet: \$${"%.2f".format(walletBalance)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    // Language switcher dropdown
                    var showLangMenu by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(
                            onClick = { showLangMenu = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Text("${selectedLanguage.flag} ${selectedLanguage.code.uppercase()}")
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Lang")
                        }
                        DropdownMenu(
                            expanded = showLangMenu,
                            onDismissRequest = { showLangMenu = false }
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                DropdownMenuItem(
                                    text = { Text("${lang.flag} ${lang.displayName} (${lang.nativeName})") },
                                    onClick = {
                                        selectedLanguage = lang
                                        showLangMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Wishlist Icon Button
                    IconButton(onClick = { showWishlistModal = true }) {
                        BadgedBox(badge = {
                            if (wishlistIds.isNotEmpty()) {
                                Badge { Text(wishlistIds.size.toString()) }
                            }
                        }) {
                            Icon(Icons.Default.FavoriteBorder, contentDescription = tr("wishlist"), tint = Color.Red)
                        }
                    }

                    // Cart Icon Button
                    IconButton(onClick = { showCartModal = true }) {
                        BadgedBox(badge = {
                            if (cartItems.isNotEmpty()) {
                                Badge { Text(cartItems.size.toString()) }
                            }
                        }) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = tr("cart"))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Main Tab Row
            TabRow(
                selectedTabIndex = selectedTab.ordinal,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                MaterialMarketTab.entries.forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        text = {
                            Text(
                                tab.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }

            // Tab Content
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    MaterialMarketTab.EXPLORE -> MaterialExploreView(
                        products = products,
                        wishlistIds = wishlistIds,
                        searchQuery = searchQuery,
                        onSearchChange = { searchQuery = it },
                        selectedCategory = selectedCategoryFilter,
                        onCategorySelect = { selectedCategoryFilter = it },
                        selectedOfferType = selectedOfferTypeFilter,
                        onOfferTypeSelect = { selectedOfferTypeFilter = it },
                        onProductClick = { selectedProductForDetail = it },
                        onCompareClick = { selectedProductForCompare = it },
                        onToggleWishlist = onToggleWishlist,
                        onAddToCart = { p, q, t -> onAddToCart(p, q, t) },
                        tr = ::tr
                    )

                    MaterialMarketTab.RFQ_PORTAL -> RFQPortalView(
                        rfqRequests = rfqRequests,
                        onSubmitRFQ = onSubmitRFQ,
                        tr = ::tr
                    )

                    MaterialMarketTab.POST_MATERIAL -> PostMaterialView(
                        onPost = { newProduct ->
                            onPostMaterial(newProduct)
                            selectedTab = MaterialMarketTab.EXPLORE
                        },
                        tr = ::tr
                    )

                    MaterialMarketTab.MAP_SUPPLIERS -> NearbySuppliersMapView(
                        products = products,
                        onSupplierClick = { selectedProductForDetail = it },
                        tr = ::tr
                    )

                    MaterialMarketTab.ORDERS_TRACKING -> MaterialOrdersTrackingView(
                        orders = orders,
                        onViewInvoice = { showInvoiceOrder = it },
                        tr = ::tr
                    )
                }
            }
        }
    }

    // Detail Modal
    selectedProductForDetail?.let { product ->
        MaterialDetailDialog(
            product = product,
            isWishlisted = wishlistIds.contains(product.id),
            onDismiss = { selectedProductForDetail = null },
            onToggleWishlist = { onToggleWishlist(product.id) },
            onAddToCart = { qty, offerType ->
                onAddToCart(product, qty, offerType)
                selectedProductForDetail = null
            },
            onPlayVideo = { videoUrl -> showVideoPlayerModal = videoUrl },
            tr = ::tr
        )
    }

    // Compare Prices Dialog
    selectedProductForCompare?.let { product ->
        PriceComparisonDialog(
            targetProduct = product,
            allProducts = products,
            onDismiss = { selectedProductForCompare = null },
            onSelectSupplierProduct = { p ->
                selectedProductForCompare = null
                selectedProductForDetail = p
            },
            tr = ::tr
        )
    }

    // Cart Modal
    if (showCartModal) {
        MaterialCartModal(
            cartItems = cartItems,
            walletBalance = walletBalance,
            language = selectedLanguage.displayName,
            onDismiss = { showCartModal = false },
            onRemoveItem = onRemoveFromCart,
            onPlaceOrder = { items, sub, disc, net, payMethod, address ->
                onPlaceOrder(items, sub, disc, net, payMethod, address, selectedLanguage.displayName)
                showCartModal = false
                selectedTab = MaterialMarketTab.ORDERS_TRACKING
            },
            tr = ::tr
        )
    }

    // Wishlist Modal
    if (showWishlistModal) {
        MaterialWishlistModal(
            wishlistedProducts = products.filter { wishlistIds.contains(it.id) },
            onDismiss = { showWishlistModal = false },
            onRemoveFromWishlist = onToggleWishlist,
            onProductClick = { p ->
                showWishlistModal = false
                selectedProductForDetail = p
            },
            tr = ::tr
        )
    }

    // Video Player Modal Simulation
    showVideoPlayerModal?.let { videoUrl ->
        AlertDialog(
            onDismissRequest = { showVideoPlayerModal = null },
            icon = { Icon(Icons.Default.Videocam, contentDescription = "Video", tint = IndustrialOrange) },
            title = { Text("Quality & Testing Video Inspection") },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.PlayCircleFilled,
                                contentDescription = "Playing",
                                modifier = Modifier.size(64.dp),
                                tint = AmberYellow
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Simulated HD Video Stream: Batch Testing & Lab Rheology",
                                color = Color.White,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Source: $videoUrl",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showVideoPlayerModal = null }) {
                    Text("Close Video")
                }
            }
        )
    }

    // Official Invoice PDF Viewer Dialog
    showInvoiceOrder?.let { order ->
        InvoicePdfDialog(
            order = order,
            onDismiss = { showInvoiceOrder = null },
            tr = ::tr
        )
    }
}

// ==================== SUB-VIEWS ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaterialExploreView(
    products: List<MaterialProduct>,
    wishlistIds: Set<String>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedCategory: MaterialCategory?,
    onCategorySelect: (MaterialCategory?) -> Unit,
    selectedOfferType: MaterialOfferType?,
    onOfferTypeSelect: (MaterialOfferType?) -> Unit,
    onProductClick: (MaterialProduct) -> Unit,
    onCompareClick: (MaterialProduct) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onAddToCart: (MaterialProduct, Double, MaterialOfferType) -> Unit,
    tr: (String) -> String
) {
    val filteredProducts = remember(products, searchQuery, selectedCategory, selectedOfferType) {
        products.filter { p ->
            val matchesSearch = searchQuery.isBlank() || p.title.contains(searchQuery, ignoreCase = true) || p.sellerName.contains(searchQuery, ignoreCase = true) || p.description.contains(searchQuery, ignoreCase = true)
            val matchesCat = selectedCategory == null || p.category == selectedCategory
            val matchesOffer = selectedOfferType == null || p.offerTypes.contains(selectedOfferType)
            matchesSearch && matchesCat && matchesOffer
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("material_search_input"),
            placeholder = { Text(tr("search_placeholder")) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp)
        )

        // Transaction offer type filter chips (Buy, Rent, Bulk, RFQ)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedOfferType == null,
                    onClick = { onOfferTypeSelect(null) },
                    label = { Text("All Deals") }
                )
            }
            items(MaterialOfferType.entries) { offerType ->
                FilterChip(
                    selected = selectedOfferType == offerType,
                    onClick = { onOfferTypeSelect(if (selectedOfferType == offerType) null else offerType) },
                    label = { Text(tr(when(offerType) {
                        MaterialOfferType.BUY -> "buy"
                        MaterialOfferType.RENT -> "rent"
                        MaterialOfferType.BULK -> "bulk_orders"
                        MaterialOfferType.RFQ -> "rfq"
                    })) },
                    leadingIcon = {
                        val icon = when(offerType) {
                            MaterialOfferType.BUY -> Icons.Default.ShoppingCart
                            MaterialOfferType.RENT -> Icons.Default.Agriculture
                            MaterialOfferType.BULK -> Icons.Default.Inventory2
                            MaterialOfferType.RFQ -> Icons.Default.Description
                        }
                        Icon(icon, contentDescription = offerType.label, modifier = Modifier.size(16.dp))
                    }
                )
            }
        }

        // 22 Categories horizontally scrollable filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onCategorySelect(null) },
                    label = { Text("All 22 Categories") }
                )
            }
            items(MaterialCategory.entries) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { onCategorySelect(if (selectedCategory == category) null else category) },
                    label = { Text(category.displayName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (filteredProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.SearchOff,
                        contentDescription = "No items",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "No construction materials found for your search.",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredProducts, key = { it.id }) { product ->
                    MaterialProductCard(
                        product = product,
                        isWishlisted = wishlistIds.contains(product.id),
                        onClick = { onProductClick(product) },
                        onCompareClick = { onCompareClick(product) },
                        onToggleWishlist = { onToggleWishlist(product.id) },
                        onQuickAdd = { onAddToCart(product, 1.0, MaterialOfferType.BUY) },
                        tr = tr
                    )
                }
            }
        }
    }
}

@Composable
private fun MaterialProductCard(
    product: MaterialProduct,
    isWishlisted: Boolean,
    onClick: () -> Unit,
    onCompareClick: () -> Unit,
    onToggleWishlist: () -> Unit,
    onQuickAdd: () -> Unit,
    tr: (String) -> String
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("material_card_${product.id}"),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Category Badge & Wishlist Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = product.category.displayName,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleWishlist) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isWishlisted) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Title
            Text(
                text = product.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Description short snippet
            Text(
                text = product.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Specifications Pill tags
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(product.specifications.entries.toList()) { entry ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "${entry.key}: ${entry.value}",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Available Quantity, Delivery Time & Seller Rating
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Inventory2, contentDescription = "Stock", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Stock: ${product.availableQuantity} ${product.unit}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalShipping, contentDescription = "Delivery", modifier = Modifier.size(16.dp), tint = IndustrialOrange)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${product.deliveryTimeDays} Day Delivery",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = "Rating", modifier = Modifier.size(16.dp), tint = AmberYellow)
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        "${product.sellerRating} (${product.sellerReviewCount})",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            // Pricing & Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "\$${"%.2f".format(product.unitPrice)} / ${product.unit}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (product.bulkUnitPrice > 0) {
                        Text(
                            text = "Bulk (>${product.bulkDiscountThreshold.toInt()} ${product.unit}): \$${"%.2f".format(product.bulkUnitPrice)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onCompareClick,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.CompareArrows, contentDescription = "Compare", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("price_compare"), style = MaterialTheme.typography.labelSmall)
                    }

                    Button(
                        onClick = onQuickAdd,
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = "Add", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("add_to_cart"), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

// ==================== RFQ PORTAL VIEW ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RFQPortalView(
    rfqRequests: List<RFQRequest>,
    onSubmitRFQ: (RFQRequest) -> Unit,
    tr: (String) -> String
) {
    var buyerName by remember { mutableStateOf("") }
    var buyerPhone by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(MaterialCategory.BITUMEN) }
    var requiredQty by remember { mutableStateOf("100") }
    var unit by remember { mutableStateOf("Tons") }
    var targetPrice by remember { mutableStateOf("400") }
    var jobsiteCity by remember { mutableStateOf("Tehran") }
    var notes by remember { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Gavel, contentDescription = "RFQ", tint = IndustrialOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Request for Quotation (RFQ) Portal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Need high-volume aggregates, bitumen, or rebar for major highway infrastructure? Submit your custom specifications and get competitive quotes directly from verified refineries and quarries.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showForm = !showForm },
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                    ) {
                        Icon(if (showForm) Icons.Default.Close else Icons.Default.Add, contentDescription = "Toggle")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (showForm) "Close RFQ Form" else "+ Create New RFQ Request")
                    }
                }
            }
        }

        if (showForm) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Submit Bulk Quotation Request",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = buyerName,
                            onValueChange = { buyerName = it },
                            label = { Text("Contact Name / Organization") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = buyerPhone,
                            onValueChange = { buyerPhone = it },
                            label = { Text("Phone Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Select Material Category", style = MaterialTheme.typography.labelSmall)
                        var expandCat by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(
                                onClick = { expandCat = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(selectedCategory.displayName)
                            }
                            DropdownMenu(expanded = expandCat, onDismissRequest = { expandCat = false }) {
                                MaterialCategory.entries.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat.displayName) },
                                        onClick = {
                                            selectedCategory = cat
                                            expandCat = false
                                        }
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = requiredQty,
                                onValueChange = { requiredQty = it },
                                label = { Text("Required Qty") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = targetPrice,
                                onValueChange = { targetPrice = it },
                                label = { Text("Target Price ($)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = jobsiteCity,
                            onValueChange = { jobsiteCity = it },
                            label = { Text("Delivery Jobsite City") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Specific Standard / Technical Requirements") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )

                        Button(
                            onClick = {
                                if (buyerName.isNotBlank()) {
                                    val newRfq = RFQRequest(
                                        id = "rfq_${System.currentTimeMillis()}",
                                        buyerName = buyerName,
                                        buyerPhone = buyerPhone,
                                        materialCategory = selectedCategory,
                                        requiredQuantity = requiredQty.toDoubleOrNull() ?: 100.0,
                                        unit = unit,
                                        targetUnitPrice = targetPrice.toDoubleOrNull() ?: 400.0,
                                        jobsiteCity = jobsiteCity,
                                        notes = notes,
                                        createdAt = "Just now"
                                    )
                                    onSubmitRFQ(newRfq)
                                    showForm = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Send")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(tr("submit_rfq"))
                        }
                    }
                }
            }
        }

        item {
            Text(
                "My Active RFQs & Supplier Quotes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(rfqRequests) { rfq ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            rfq.materialCategory.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (rfq.status == "QUOTED") Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                        ) {
                            Text(
                                text = rfq.status,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (rfq.status == "QUOTED") Color(0xFF2E7D32) else IndustrialOrange
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Requested Qty: ${rfq.requiredQuantity} ${rfq.unit} | Target: \$${rfq.targetUnitPrice}/unit")
                    Text("City: ${rfq.jobsiteCity} | Date: ${rfq.createdAt}")
                    if (rfq.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Notes: ${rfq.notes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

// ==================== POST MATERIAL VIEW ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PostMaterialView(
    onPost: (MaterialProduct) -> Unit,
    tr: (String) -> String
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(MaterialCategory.BITUMEN) }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("100") }
    var quantity by remember { mutableStateOf("500") }
    var unit by remember { mutableStateOf("Tons") }
    var deliveryDays by remember { mutableStateOf("2") }
    var sellerName by remember { mutableStateOf("Pars Supply Co.") }
    var sellerPhone by remember { mutableStateOf("+98 912 999 0000") }
    var city by remember { mutableStateOf("Tehran") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Post Construction Material / Aggregate for Sale or Rent",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Product / Material Title") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text("Select Category", style = MaterialTheme.typography.labelSmall)
            var expandCat by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(
                    onClick = { expandCat = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(category.displayName)
                }
                DropdownMenu(expanded = expandCat, onDismissRequest = { expandCat = false }) {
                    MaterialCategory.entries.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.displayName) },
                            onClick = {
                                category = cat
                                expandCat = false
                            }
                        )
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Unit Price ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Stock Quantity") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Unit (Tons, Bags, Pieces)") },
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = deliveryDays,
                    onValueChange = { deliveryDays = it },
                    label = { Text("Delivery (Days)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            OutlinedTextField(
                value = sellerName,
                onValueChange = { sellerName = it },
                label = { Text("Company / Quarry Name") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("Quarry / Facility City") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Full Description & Technical Specs") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
        }

        item {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val newProduct = MaterialProduct(
                            id = "mat_${System.currentTimeMillis()}",
                            title = title,
                            category = category,
                            description = description.ifBlank { "High grade material supplier." },
                            specifications = mapOf("Standard" to "National Highway Spec", "Origin" to city),
                            availableQuantity = quantity.toDoubleOrNull() ?: 100.0,
                            unit = unit,
                            unitPrice = price.toDoubleOrNull() ?: 50.0,
                            deliveryTimeDays = deliveryDays.toIntOrNull() ?: 2,
                            sellerName = sellerName,
                            sellerCity = city,
                            sellerPhone = sellerPhone,
                            sellerLat = 35.7000,
                            sellerLng = 51.4000
                        )
                        onPost(newProduct)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
            ) {
                Icon(Icons.Default.Publish, contentDescription = "Post")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Publish Material Listing")
            }
        }
    }
}

// ==================== MAP VIEW ====================

@Composable
private fun NearbySuppliersMapView(
    products: List<MaterialProduct>,
    onSupplierClick: (MaterialProduct) -> Unit,
    tr: (String) -> String
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Map Background Simulation Canvas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE8ECEF))
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Place, contentDescription = "GPS", tint = IndustrialOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Interactive Supplier GPS Radar", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Text("Showing 8 refineries, quarries & asphalt plants within 50km radius", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Pins overlay list
            LazyColumn(
                contentPadding = PaddingValues(top = 80.dp, start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(products) { p ->
                    Card(
                        onClick = { onSupplierClick(p) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.LocationOn, contentDescription = "Pin", tint = Color.Red, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(p.sellerName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    Text("${p.category.displayName} • ${p.sellerCity} (${"%.1f".format(3.2 + p.id.hashCode() % 15)} km)", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            Text(
                                "\$${p.unitPrice}/${p.unit}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== ORDERS & TRACKING VIEW ====================

@Composable
private fun MaterialOrdersTrackingView(
    orders: List<MaterialOrder>,
    onViewInvoice: (MaterialOrder) -> Unit,
    tr: (String) -> String
) {
    if (orders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No material orders placed yet.")
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Order History & Live GPS Dispatch", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            items(orders) { order ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(order.orderNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    order.status,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        order.items.forEach { item ->
                            Text("• ${item.product.title} (x${item.quantity} ${item.product.unit})")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Total Paid: \$${"%.2f".format(order.totalAmount)} (${order.paymentMethod})", fontWeight = FontWeight.Bold)
                        Text("Delivery Driver: ${order.deliveryDriverName}", style = MaterialTheme.typography.bodySmall)
                        Text("ETA: ${order.estimatedArrival} | Address: ${order.jobsiteAddress}", style = MaterialTheme.typography.bodySmall)

                        Spacer(modifier = Modifier.height(12.dp))

                        // Live Tracking Tracker Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LocalShipping, contentDescription = "Truck", tint = IndustrialOrange)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("GPS Dispatch Active • Truck latitude: ${order.trackingLat}", style = MaterialTheme.typography.labelSmall)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = { onViewInvoice(order) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.ReceiptLong, contentDescription = "Invoice")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(tr("invoice_pdf"))
                        }
                    }
                }
            }
        }
    }
}

// ==================== MODALS & DIALOGS ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaterialDetailDialog(
    product: MaterialProduct,
    isWishlisted: Boolean,
    onDismiss: () -> Unit,
    onToggleWishlist: () -> Unit,
    onAddToCart: (Double, MaterialOfferType) -> Unit,
    onPlayVideo: (String) -> Unit,
    tr: (String) -> String
) {
    var quantity by remember { mutableStateOf(10.0) }
    var selectedOfferType by remember { mutableStateOf(MaterialOfferType.BUY) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {},
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        product.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onToggleWishlist) {
                        Icon(
                            if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isWishlisted) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Media & Video Preview Button
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clickable { onPlayVideo(product.videoUrl.ifBlank { "https://roadrent.io/videos/lab_test_sample.mp4" }) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlayCircle, contentDescription = "Play", modifier = Modifier.size(36.dp), tint = IndustrialOrange)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Watch Quarry Quality & Lab Testing Video", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                // Specs Table
                Text(tr("specs"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                product.specifications.forEach { (k, v) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(k, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(v, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider()

                // Seller Information
                Text(tr("seller_info"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("${product.sellerName} • ${product.sellerCity}")
                Text("Phone: ${product.sellerPhone} | Rating: ★ ${product.sellerRating}")

                HorizontalDivider()

                // Offer Type Selector
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    product.offerTypes.forEach { offer ->
                        FilterChip(
                            selected = selectedOfferType == offer,
                            onClick = { selectedOfferType = offer },
                            label = { Text(offer.label) }
                        )
                    }
                }

                // Quantity selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${tr("quantity")}: ${quantity.toInt()} ${product.unit}")
                    Row {
                        IconButton(onClick = { if (quantity > 1) quantity -= 5 }) {
                            Icon(Icons.Default.Remove, contentDescription = "Minus")
                        }
                        IconButton(onClick = { quantity += 5 }) {
                            Icon(Icons.Default.Add, contentDescription = "Plus")
                        }
                    }
                }

                val effectivePrice = if (quantity >= product.bulkDiscountThreshold && product.bulkUnitPrice > 0) product.bulkUnitPrice else product.unitPrice
                val totalCost = effectivePrice * quantity

                Text(
                    "Total Price: \$${"%.2f".format(totalCost)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Button(
                    onClick = { onAddToCart(quantity, selectedOfferType) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr("add_to_cart"))
                }

                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Close")
                }
            }
        }
    )
}

@Composable
private fun PriceComparisonDialog(
    targetProduct: MaterialProduct,
    allProducts: List<MaterialProduct>,
    onDismiss: () -> Unit,
    onSelectSupplierProduct: (MaterialProduct) -> Unit,
    tr: (String) -> String
) {
    val categoryProducts = remember(targetProduct, allProducts) {
        allProducts.filter { it.category == targetProduct.category }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${tr("price_compare")}: ${targetProduct.category.displayName}") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Comparing regional suppliers for ${targetProduct.category.displayName} in your area:",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(12.dp))

                categoryProducts.forEach { p ->
                    Card(
                        onClick = { onSelectSupplierProduct(p) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (p.id == targetProduct.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(p.sellerName, fontWeight = FontWeight.Bold)
                                Text("City: ${p.sellerCity} | Delivery: ${p.deliveryTimeDays} days", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                "\$${p.unitPrice}/${p.unit}",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun MaterialCartModal(
    cartItems: List<MaterialCartItem>,
    walletBalance: Double,
    language: String,
    onDismiss: () -> Unit,
    onRemoveItem: (String) -> Unit,
    onPlaceOrder: (List<MaterialCartItem>, Double, Double, Double, String, String) -> Unit,
    tr: (String) -> String
) {
    var couponCode by remember { mutableStateOf("") }
    var discountPercent by remember { mutableStateOf(0.0) }
    var couponAppliedMessage by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("Tehran Highway Site #4") }
    var paymentMethod by remember { mutableStateOf("RoadRent Wallet") }

    val subtotal = cartItems.sumOf { (if (it.quantity >= it.product.bulkDiscountThreshold && it.product.bulkUnitPrice > 0) it.product.bulkUnitPrice else it.product.unitPrice) * it.quantity }
    val discountAmount = subtotal * discountPercent
    val netTotal = subtotal - discountAmount

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${tr("cart")} (${cartItems.size} items)") },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(cartItems) { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.product.title, fontWeight = FontWeight.Bold)
                            Text("${item.quantity} ${item.product.unit} @ \$${item.product.unitPrice}")
                        }
                        IconButton(onClick = { onRemoveItem(item.product.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Red)
                        }
                    }
                }

                item {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                }

                // Coupon code input
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = couponCode,
                            onValueChange = { couponCode = it },
                            label = { Text(tr("discount_coupon")) },
                            placeholder = { Text("Use ROAD10 for 10% off") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {
                            if (couponCode.uppercase() == "ROAD10") {
                                discountPercent = 0.10
                                couponAppliedMessage = "10% Coupon Applied!"
                            } else {
                                couponAppliedMessage = "Invalid coupon code"
                            }
                        }) {
                            Text(tr("apply"))
                        }
                    }
                    if (couponAppliedMessage.isNotBlank()) {
                        Text(
                            couponAppliedMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (discountPercent > 0) Color(0xFF2E7D32) else Color.Red
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Delivery Jobsite Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Text("Payment Method:", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = paymentMethod == "RoadRent Wallet",
                            onClick = { paymentMethod = "RoadRent Wallet" },
                            label = { Text("Wallet (\$${"%.2f".format(walletBalance)})") }
                        )
                        FilterChip(
                            selected = paymentMethod == "Online Gateway",
                            onClick = { paymentMethod = "Online Gateway" },
                            label = { Text("Credit Card / Gateway") }
                        )
                    }
                }

                item {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text("Subtotal: \$${"%.2f".format(subtotal)}")
                    if (discountAmount > 0) {
                        Text("Discount: -\$${"%.2f".format(discountAmount)}", color = Color(0xFF2E7D32))
                    }
                    Text(
                        "Net Payable: \$${"%.2f".format(netTotal)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (cartItems.isNotEmpty()) {
                        onPlaceOrder(cartItems, subtotal, discountAmount, netTotal, paymentMethod, address)
                    }
                },
                enabled = cartItems.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
            ) {
                Text(tr("checkout"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun MaterialWishlistModal(
    wishlistedProducts: List<MaterialProduct>,
    onDismiss: () -> Unit,
    onRemoveFromWishlist: (String) -> Unit,
    onProductClick: (MaterialProduct) -> Unit,
    tr: (String) -> String
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("wishlist")) },
        text = {
            if (wishlistedProducts.isEmpty()) {
                Text("Your wishlist is empty.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(wishlistedProducts) { p ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onProductClick(p) }
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.title, fontWeight = FontWeight.Bold)
                                Text("\$${p.unitPrice} / ${p.unit}", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { onRemoveFromWishlist(p.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Red)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun InvoicePdfDialog(
    order: MaterialOrder,
    onDismiss: () -> Unit,
    tr: (String) -> String
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("invoice_pdf")) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("ROADDRENT INFRASTRUCTURE INC.", fontWeight = FontWeight.Bold, color = IndustrialOrange)
                Text("OFFICIAL DIGITAL TAX INVOICE", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("Invoice No: ${order.orderNumber} | Date: ${order.createdAt}")
                Text("Language Context: ${order.languageUsed}")
                HorizontalDivider()
                Text("Deliver To: ${order.jobsiteAddress}")
                Text("Payment Method: ${order.paymentMethod}")
                HorizontalDivider()

                order.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${item.product.title} (x${item.quantity})")
                        Text("\$${"%.2f".format(item.product.unitPrice * item.quantity)}")
                    }
                }

                HorizontalDivider()
                Text("Subtotal: \$${"%.2f".format(order.subtotal)}")
                Text("Discount: -\$${"%.2f".format(order.discountAmount)}")
                Text("TOTAL PAID: \$${"%.2f".format(order.totalAmount)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                HorizontalDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.QrCode, contentDescription = "QR", modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Verified Digital Signature\nTax ID: TX-991823-IR", style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Download / Print PDF") }
        }
    )
}
