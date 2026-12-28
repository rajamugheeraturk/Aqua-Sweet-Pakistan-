package com.example.ui.customer

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Banner
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.PublicSettings
import com.example.data.model.ServiceRequestType
import com.example.ui.components.AquaRemoteBitmapImage
import com.example.ui.components.SectionTitleBlock
import com.example.ui.components.StatusPill
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyTint
import com.example.util.ContactIntents

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomerHomeScreen(
    settings: PublicSettings,
    banners: List<Banner>,
    products: List<Product>,
    loadBitmap: suspend (String) -> Bitmap?,
    onOpenCatalog: (ProductCategory?) -> Unit,
    onOpenService: (ServiceRequestType) -> Unit,
    onOpenQuote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var expandedFaq by remember { mutableIntStateOf(-1) }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // --- HERO SECTION ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(NavyDeep, NavyElevated)))
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AquaRemoteBitmapImage(
                            mediaId = settings.logoMediaId,
                            fallbackDrawable = R.drawable.img_aqua_logo_icon,
                            contentDescription = "Aqua Sweet Pakistan logo",
                            loadBitmap = loadBitmap,
                            modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                settings.companyName,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                            Text(
                                settings.tagline,
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyBright,
                                letterSpacing = 1.1.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Pure Water, Engineered for Homes, Businesses and Industry.",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Aqua Sweet Pakistan supplies and installs domestic, commercial and industrial RO plants — with membranes, filters, pumps, vessels and valves backed by professional maintenance support.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.86f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    AquaRemoteBitmapImage(
                        mediaId = "",
                        fallbackDrawable = R.drawable.img_hero_ro_plant,
                        contentDescription = "Industrial reverse osmosis purification plant",
                        loadBitmap = loadBitmap,
                        showIllustrativeTag = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onOpenCatalog(null) },
                            colors = ButtonDefaults.buttonColors(containerColor = SkyBlue, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("hero_shop_now_button")
                        ) {
                            Icon(Icons.Rounded.ShoppingBag, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Shop Now", style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = { onOpenService(ServiceRequestType.INSTALLATION) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = NavyDeep),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("hero_book_service_button")
                        ) {
                            Icon(Icons.Rounded.Build, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Book Service", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onOpenQuote,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SkyBright.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("hero_request_quote_button")
                        ) {
                            Icon(Icons.Rounded.RequestQuote, null, modifier = Modifier.size(18.dp), tint = SkyBright)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Request Quote", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { ContactIntents.dialPhone(context, settings.phonePrimary) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("hero_contact_button")
                        ) {
                            Icon(Icons.Rounded.Call, null, modifier = Modifier.size(18.dp), tint = SkyBright)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Contact Us", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(settings.phonePrimary, color = SkyBright, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        Text("•", color = Color.White.copy(alpha = 0.4f))
                        Text(settings.phoneSecondary, color = SkyBright, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // --- DYNAMIC ADMIN BANNERS ---
        if (banners.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(top = 18.dp)) {
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        banners.forEach { banner ->
                            Surface(
                                onClick = {
                                    when (banner.destinationRoute) {
                                        "service" -> onOpenService(ServiceRequestType.MAINTENANCE)
                                        "quote" -> onOpenQuote()
                                        else -> onOpenCatalog(null)
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.width(300.dp)
                            ) {
                                Column {
                                    AquaRemoteBitmapImage(
                                        mediaId = banner.mediaId,
                                        fallbackDrawable = R.drawable.img_commercial_ro,
                                        contentDescription = banner.title,
                                        loadBitmap = loadBitmap,
                                        showIllustrativeTag = banner.mediaId.isBlank(),
                                        modifier = Modifier.fillMaxWidth().height(126.dp)
                                    )
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(banner.title, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                                        if (banner.description.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(banner.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- SECTION 1: DOMESTIC RO SYSTEMS ---
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                SectionTitleBlock(
                    eyebrow = "Section 1 • Residential",
                    title = "Pure Drinking Water for Every Home.",
                    subtitle = "Domestic RO systems engineered for Pakistani household tap and boring water conditions.",
                    actionLabel = "View All",
                    onAction = { onOpenCatalog(ProductCategory.DOMESTIC_RO) }
                )
                Spacer(modifier = Modifier.height(14.dp))
                AquaRemoteBitmapImage(
                    mediaId = "",
                    fallbackDrawable = R.drawable.img_domestic_ro,
                    contentDescription = "Domestic reverse osmosis water purifier",
                    loadBitmap = loadBitmap,
                    showIllustrativeTag = true,
                    modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(16.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "5 Stage RO", "6 Stage RO", "7 Stage RO", "8 Stage RO", "9 Stage RO",
                        "Alkaline RO", "Mineral RO", "UV RO", "UF Purifiers",
                        "Wall Mounted", "Stand & Gauge", "Tankless RO", "Complete Kits"
                    ).forEach { label ->
                        CategoryTagChip(label) { onOpenCatalog(ProductCategory.DOMESTIC_RO) }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                InfoProcessCard(
                    title = "How Domestic RO Filtration Works",
                    bullets = listOf(
                        "Sediment Filters (PP): Remove sand, rust, clay, and suspended silt.",
                        "Carbon Filters (GAC / CTO): Reduce chlorine, odor, and organic impurities.",
                        "RO Membrane: Rejects dissolved salts (TDS) and microscopic contaminants.",
                        "Post-Carbon & Mineral Stages: Polish taste and restore balanced minerals.",
                        "Storage Tank & Periodic Maintenance: Pressurized clean water reserve; filter service keeps output safe."
                    )
                )
            }
        }

        // --- SECTION 2: COMMERCIAL RO PLANTS ---
        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                SectionTitleBlock(
                    eyebrow = "Section 2 • Commercial",
                    title = "Reliable Water Solutions for Your Business.",
                    subtitle = "Skid-mounted commercial RO plants built for consistent daily output.",
                    actionLabel = "Explore",
                    onAction = { onOpenCatalog(ProductCategory.COMMERCIAL_RO) }
                )
                Spacer(modifier = Modifier.height(14.dp))
                AquaRemoteBitmapImage(
                    mediaId = "",
                    fallbackDrawable = R.drawable.img_commercial_ro,
                    contentDescription = "Commercial skid-mounted reverse osmosis plant",
                    loadBitmap = loadBitmap,
                    showIllustrativeTag = true,
                    modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(16.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("100 LPH", "250 LPH", "500 LPH", "750 LPH", "1000 LPH", "1500 LPH", "2000 LPH", "3000 LPH", "5000 LPH", "Customized Plants").forEach {
                        CategoryTagChip(it) { onOpenCatalog(ProductCategory.COMMERCIAL_RO) }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                InfoProcessCard(
                    title = "Commercial Applications",
                    bullets = listOf(
                        "Hospitals & Clinics • Hotels & Resorts • Restaurants & Cafes",
                        "Schools, Colleges & Offices • Commercial Kitchens",
                        "Drinking Water Bottling & Refill Businesses"
                    )
                )
            }
        }

        // --- SECTION 3: INDUSTRIAL RO PLANTS ---
        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                SectionTitleBlock(
                    eyebrow = "Section 3 • Industrial",
                    title = "Advanced Industrial Water Treatment Solutions.",
                    subtitle = "Heavy-duty high-capacity RO plants engineered around feed-water analysis.",
                    actionLabel = "Quote",
                    onAction = onOpenQuote
                )
                Spacer(modifier = Modifier.height(14.dp))
                AquaRemoteBitmapImage(
                    mediaId = "",
                    fallbackDrawable = R.drawable.img_hero_ro_plant,
                    contentDescription = "Industrial RO plant engineering",
                    loadBitmap = loadBitmap,
                    showIllustrativeTag = true,
                    modifier = Modifier.fillMaxWidth().height(175.dp).clip(RoundedCornerShape(16.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("1 Ton/Hr", "2 Ton/Hr", "3 Ton/Hr", "5 Ton/Hr", "10 Ton/Hr", "20 Ton/Hr", "Customized Industrial", "Containerized RO").forEach {
                        CategoryTagChip(it) { onOpenCatalog(ProductCategory.INDUSTRIAL_RO) }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                InfoProcessCard(
                    title = "Core Industrial Sub-Systems",
                    bullets = listOf(
                        "Pretreatment: Multimedia sand filters, activated carbon vessels & water softeners.",
                        "Pumping & Membrane Arrays: High-pressure vertical multistage pumps with 4040 & 8040 membranes.",
                        "Instrumentation & Controls: Pressure vessels, flow meters, gauges, panels & storage tanks.",
                        "Scheduled industrial servicing & membrane maintenance support."
                    )
                )
            }
        }

        // --- SECTION 4: MEMBRANES & FILTERS ---
        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                SectionTitleBlock(
                    eyebrow = "Section 4 • Consumables",
                    title = "Membranes and Filter Cartridges.",
                    subtitle = "Genuine replacement membranes and cartridges for domestic, commercial, and industrial plants."
                )
                Spacer(modifier = Modifier.height(14.dp))
                AquaRemoteBitmapImage(
                    mediaId = "",
                    fallbackDrawable = R.drawable.img_filters_membranes,
                    contentDescription = "RO membranes, filters, pumps and gauges",
                    loadBitmap = loadBitmap,
                    showIllustrativeTag = true,
                    modifier = Modifier.fillMaxWidth().height(175.dp).clip(RoundedCornerShape(16.dp))
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text("RO Membranes", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("50 GPD", "75 GPD", "100 GPD", "150 GPD", "200 GPD", "300 GPD", "4040", "8040").forEach {
                        CategoryTagChip(it) { onOpenCatalog(ProductCategory.MEMBRANES) }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text("Filters & Cartridges", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("PP Sediment", "GAC Carbon", "CTO Block", "UDF", "Inline", "Post Carbon", "Mineral", "Alkaline", "UV", "UF", "Big Blue", "String Wound", "Pleated", "Industrial").forEach {
                        CategoryTagChip(it) { onOpenCatalog(ProductCategory.FILTERS) }
                    }
                }
            }
        }

        // --- SECTION 5: PUMPS, TANKS & ACCESSORIES ---
        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                SectionTitleBlock(
                    eyebrow = "Section 5 • Hardware",
                    title = "Pumps, Tanks and Accessories.",
                    subtitle = "Essential mechanical, storage, plumbing, and electrical components."
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CompactCategoryCard("Pumps & Motors", "Booster, Commercial, Vertical Multistage & Motors", Icons.Rounded.Factory, Modifier.weight(1f)) {
                        onOpenCatalog(ProductCategory.PUMPS)
                    }
                    CompactCategoryCard("Tanks & Vessels", "3.2G–11G, FRP, 4040/8040 Vessels, 500L–10000L", Icons.Rounded.WaterDrop, Modifier.weight(1f)) {
                        onOpenCatalog(ProductCategory.TANKS_VESSELS)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                CompactCategoryCard("Fittings, Valves & Meters", "Unions, Elbows, Tees, Ball/Check/Solenoid Valves, Flow & TDS Meters, Pressure Gauges, Tubing & Control Panels", Icons.Rounded.Build, Modifier.fillMaxWidth()) {
                    onOpenCatalog(ProductCategory.FITTINGS)
                }
            }
        }

        // --- SECTION 6: WATER TREATMENT EQUIPMENT ---
        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                SectionTitleBlock(
                    eyebrow = "Section 6 • Pretreatment & Media",
                    title = "Water Treatment Equipment.",
                    actionLabel = "View",
                    onAction = { onOpenCatalog(ProductCategory.WATER_TREATMENT) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Water Softeners", "Multimedia Filters", "Sand & Carbon Filters", "Iron Removal", "Activated Carbon", "Quartz & Silica Sand", "Filter Gravel", "Ion Exchange Resin", "Antiscalant", "Dosing Pumps", "UV Sterilizers", "Ozone Systems").forEach {
                        CategoryTagChip(it) { onOpenCatalog(ProductCategory.WATER_TREATMENT) }
                    }
                }
            }
        }

        // --- SECTION 7: INSTALLATION & MAINTENANCE ---
        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                SectionTitleBlock(
                    eyebrow = "Section 7 • Field Support",
                    title = "Professional Installation and Maintenance Support.",
                    subtitle = "Book technicians directly from the app for domestic, commercial, or industrial service."
                )
                Spacer(modifier = Modifier.height(12.dp))
                InfoProcessCard(
                    title = "Available Technical Services",
                    bullets = listOf(
                        "Domestic, Commercial & Industrial RO Installation",
                        "Filter & RO Membrane Replacement",
                        "Pump Repair, Leakage Inspection & Routine Servicing",
                        "Water Quality TDS Testing & Plant Commissioning"
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onOpenService(ServiceRequestType.INSTALLATION) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("section7_book_service_button")
                ) {
                    Icon(Icons.Rounded.Build, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Book a Service", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // --- SECTION 8: WHY CHOOSE US (NO FAKE CLAIMS) ---
        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                SectionTitleBlock(eyebrow = "Section 8", title = "Why Choose Aqua Sweet Pakistan?")
                Spacer(modifier = Modifier.height(12.dp))
                val reasons = listOf(
                    Triple("Domestic to Industrial RO", "Full range from 5-stage home purifiers to 20 TPH industrial plants.", Icons.Rounded.Home),
                    Triple("Complete Spare Parts", "Membranes, filters, booster pumps, vessels, fittings, media & panels.", Icons.Rounded.Storefront),
                    Triple("Installation & Maintenance", "Dedicated technical booking for installation, repairs, and servicing.", Icons.Rounded.Build),
                    Triple("Customized Water Treatment", "Plant sizing guided by your site capacity and raw water source.", Icons.Rounded.VerifiedUser),
                    Triple("Direct Customer Support", "Accessible phone, WhatsApp, email, and ticket tracking in one app.", Icons.Rounded.SupportAgent)
                )
                reasons.forEach { (title, desc, icon) ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(SkyTint),
                                contentAlignment = Alignment.Center
                            ) { Icon(icon, null, tint = NavyDeep, modifier = Modifier.size(20.dp)) }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(title, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // --- SECTION 9: HOW IT WORKS ---
        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                SectionTitleBlock(eyebrow = "Section 9", title = "How It Works")
                Spacer(modifier = Modifier.height(12.dp))
                val steps = listOf(
                    "1" to "Tell Us Your Requirements",
                    "2" to "Choose a Suitable Water Purification Solution",
                    "3" to "Receive Your Quotation",
                    "4" to "Confirm Your Order or Installation"
                )
                steps.forEach { (num, text) ->
                    Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = NavyDeep,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(num, color = SkyBright, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text, style = MaterialTheme.typography.bodyLarge, color = NavyDeep, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        // --- SECTION 10: FAQ ACCORDIONS ---
        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                SectionTitleBlock(eyebrow = "Section 10", title = "Frequently Asked Questions")
                Spacer(modifier = Modifier.height(12.dp))
                val faqs = listOf(
                    "What does LPH capacity mean on Commercial RO plants?" to "LPH stands for Liters Per Hour of purified drinking water output under rated feed-water and pressure conditions. For example, a 500 LPH plant produces up to 500 liters per hour.",
                    "How do I choose between domestic, commercial, and industrial RO?" to "Household kitchens typically use 5–9 stage domestic RO systems (50–100 GPD). Offices, restaurants, schools, and water shops use 100–5000 LPH commercial plants. Factories and bulk operations use 1–20 Ton/Hour industrial plants.",
                    "How often should filters and membranes be replaced?" to "Pre-filters (PP sediment and carbon) typically require periodic replacement depending on incoming silt and chlorine levels, while RO membranes last longer when pretreatment is maintained properly.",
                    "Why do some items show 'Request a Quote'?" to "Customized plants, industrial equipment, and items awaiting verified local purchase pricing are quoted directly so you always receive an accurate, up-to-date PKR quotation.",
                    "How do I book installation or submit a complaint?" to "Tap 'Book a Service' anywhere in the app to choose Installation, Maintenance, or Complaint, enter your address and preferred date, and track ticket updates."
                )
                faqs.forEachIndexed { idx, (q, a) ->
                    val open = expandedFaq == idx
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable { expandedFaq = if (open) -1 else idx }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(q, style = MaterialTheme.typography.titleSmall, color = NavyDeep, modifier = Modifier.weight(1f))
                                Icon(if (open) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = SkyBlue)
                            }
                            AnimatedVisibility(visible = open) {
                                Text(a, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                            }
                        }
                    }
                }
            }
        }

        // --- SECTION 11: CONTACT ---
        item {
            Surface(
                color = NavyDeep,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    StatusPill("Ready for Better Water?", tone = "info")
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "Talk to Aqua Sweet Pakistan",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("${settings.phonePrimary}  •  ${settings.phoneSecondary}", color = SkyBright, style = MaterialTheme.typography.titleMedium)
                    Text(settings.email, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                    if (settings.websiteUrl.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { ContactIntents.openWebsite(context, settings.websiteUrl) }) {
                            Icon(Icons.Rounded.Language, null, tint = SkyBright, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(settings.websiteUrl, color = SkyBright, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { ContactIntents.openWhatsApp(context, settings.phonePrimary) },
                            colors = ButtonDefaults.buttonColors(containerColor = SkyBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("WhatsApp") }
                        Button(
                            onClick = { ContactIntents.dialPhone(context, settings.phonePrimary) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = NavyDeep),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Call Now") }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onOpenQuote,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Request Quote") }
                        OutlinedButton(
                            onClick = { ContactIntents.sendEmail(context, settings.email) },
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Email, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Email")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryTagChip(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = NavyDeep,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun CompactCategoryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Icon(icon, null, tint = SkyBlue, modifier = Modifier.size(22.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun InfoProcessCard(title: String, bullets: List<String>) {
    Surface(
        color = SkyTint.copy(alpha = 0.55f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SkyBlue.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = NavyDeep)
            Spacer(modifier = Modifier.height(8.dp))
            bullets.forEach { line ->
                Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.CheckCircle, null, tint = SkyBlue, modifier = Modifier.size(15.dp).padding(top = 2.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground)
                }
            }
        }
    }
}
