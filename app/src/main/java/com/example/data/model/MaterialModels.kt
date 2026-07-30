package com.example.data.model

enum class MaterialCategory(val displayName: String, val categoryGroup: String) {
    BITUMEN("Bitumen 60/70 & Modified", "Asphalt & Binders"),
    ASPHALT("Hot Mix Asphalt (HMA)", "Asphalt & Binders"),
    SAND("Washed Concrete Sand", "Aggregates & Quarry"),
    GRAVEL("Screened River Gravel", "Aggregates & Quarry"),
    CRUSHED_STONE("Crushed Aggregate Base", "Aggregates & Quarry"),
    CEMENT("Portland Cement Type II/V", "Concrete & Binders"),
    CONCRETE("Ready-Mix Concrete C30/C35", "Concrete & Binders"),
    REBAR("Deformed Steel Rebar Grade 60", "Steel & Metals"),
    STEEL("Structural Steel I-Beams & Channels", "Steel & Metals"),
    PIPES("HDPE & Corrugated Drainage Pipes", "Piping & Precast"),
    CULVERTS("Precast Concrete Box Culverts", "Piping & Precast"),
    CURBSTONES("Granite & Precast Road Curbs", "Paving & Hardware"),
    JERSEY_BARRIERS("Concrete New Jersey Barriers", "Safety & Hardware"),
    GEOTEXTILE("Non-Woven Geotextile Fabric", "Geosynthetics"),
    GEOGRID("Biaxial Soil Stabilization Geogrid", "Geosynthetics"),
    ROAD_PAINT("Thermoplastic Reflective Road Paint", "Pavement Markings"),
    ROAD_SIGNS("Reflective Retro-traffic Signs", "Safety & Hardware"),
    TRAFFIC_CONES("Heavy Duty Rubber Traffic Cones", "Safety & Hardware"),
    GUARDRAILS("W-Beam Galvanized Steel Guardrails", "Safety & Hardware"),
    FUEL("Diesel Fuel Euro 5", "Fuels & Oils"),
    LUBRICANTS("Hydraulic Oil & Industrial Grease", "Fuels & Oils"),
    SPARE_PARTS("Paver Screed Plates & Cutter Teeth", "Wear Parts")
}

enum class MaterialOfferType(val label: String) {
    BUY("Buy Now"),
    RENT("Rent Equipment/Formwork"),
    BULK("Bulk Order"),
    RFQ("RFQ (Request Quote)")
}

data class MaterialReview(
    val reviewerName: String,
    val rating: Double,
    val comment: String,
    val date: String
)

data class MaterialProduct(
    val id: String,
    val title: String,
    val category: MaterialCategory,
    val offerTypes: List<MaterialOfferType> = listOf(MaterialOfferType.BUY, MaterialOfferType.BULK),
    val imageUrl: String = "",
    val videoUrl: String = "",
    val description: String,
    val specifications: Map<String, String>,
    val availableQuantity: Double,
    val unit: String,
    val unitPrice: Double,
    val bulkDiscountThreshold: Double = 100.0,
    val bulkUnitPrice: Double = 0.0,
    val deliveryTimeDays: Int,
    val sellerName: String,
    val sellerRating: Double = 4.8,
    val sellerReviewCount: Int = 18,
    val sellerCity: String,
    val sellerPhone: String,
    val sellerLat: Double,
    val sellerLng: Double,
    val reviews: List<MaterialReview> = emptyList()
)

data class MaterialCartItem(
    val product: MaterialProduct,
    val quantity: Double,
    val selectedOfferType: MaterialOfferType = MaterialOfferType.BUY
)

data class RFQRequest(
    val id: String,
    val buyerName: String,
    val buyerPhone: String,
    val materialCategory: MaterialCategory,
    val requiredQuantity: Double,
    val unit: String,
    val targetUnitPrice: Double,
    val jobsiteCity: String,
    val notes: String,
    val status: String = "PENDING_QUOTES", // "PENDING_QUOTES", "QUOTED", "ACCEPTED"
    val createdAt: String
)

data class MaterialOrder(
    val id: String,
    val orderNumber: String,
    val items: List<MaterialCartItem>,
    val subtotal: Double,
    val discountAmount: Double,
    val totalAmount: Double,
    val paymentMethod: String,
    val jobsiteAddress: String,
    val languageUsed: String = "English",
    val status: String = "SUPPLIER_DISPATCHED", // "ORDER_PLACED", "SUPPLIER_DISPATCHED", "IN_TRANSIT", "DELIVERED"
    val deliveryDriverName: String = "Javad Moradi (Scania Truck #88)",
    val trackingLat: Double = 35.7100,
    val trackingLng: Double = 51.4100,
    val estimatedArrival: String = "Today in 2.5 hours",
    val createdAt: String
)
