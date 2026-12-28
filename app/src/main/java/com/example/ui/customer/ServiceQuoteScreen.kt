package com.example.ui.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.Quotation
import com.example.data.model.ServiceRequest
import com.example.data.model.ServiceRequestType
import com.example.data.model.UserProfile
import com.example.data.model.formatPkr
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceQuoteScreen(
    initialTab: Int, // 0 = Service Booking, 1 = Request Quote, 2 = My Requests
    initialServiceType: ServiceRequestType,
    prefillQuoteTitle: String,
    profile: UserProfile?,
    myServiceRequests: List<ServiceRequest>,
    myQuotes: List<Quotation>,
    onSubmitService: (ServiceRequestType, String, String, String, String, String, String) -> Unit,
    onSubmitQuote: (String, String, String, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var tab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Surface(color = Color.White, tonalElevation = 1.dp) {
            Column {
                Text(
                    "Services & Quotations",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NavyDeep,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                )
                PrimaryTabRow(selectedTabIndex = tab, containerColor = Color.White) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Book Service") })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Get Quote") })
                    Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("History") })
                }
            }
        }

        when (tab) {
            0 -> ServiceBookingForm(initialServiceType, profile) { type, cat, name, phone, addr, date, desc ->
                onSubmitService(type, cat, name, phone, addr, date, desc)
                tab = 2
            }
            1 -> QuoteRequestForm(prefillQuoteTitle, profile) { name, phone, title, source, cap, reqs ->
                onSubmitQuote(name, phone, title, source, cap, reqs)
                tab = 2
            }
            else -> HistoryList(myServiceRequests, myQuotes)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceBookingForm(
    initialType: ServiceRequestType,
    profile: UserProfile?,
    onSubmit: (ServiceRequestType, String, String, String, String, String, String) -> Unit
) {
    var type by remember(initialType) { mutableStateOf(initialType) }
    var category by remember { mutableStateOf("Domestic RO Installation") }
    var expanded by remember { mutableStateOf(false) }
    var name by remember(profile) { mutableStateOf(profile?.displayName.orEmpty()) }
    var phone by remember(profile) { mutableStateOf(profile?.phone.orEmpty()) }
    var address by remember(profile) { mutableStateOf(profile?.address.orEmpty()) }
    var date by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val serviceCategories = listOf(
        "Domestic RO Installation", "Commercial RO Installation", "Industrial RO Installation",
        "Filter Replacement", "Membrane Replacement", "Pump Repair",
        "RO Maintenance", "Leakage Inspection", "Water Quality Testing", "Industrial Plant Servicing"
    )

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ServiceRequestType.entries.forEach { t ->
                    val selected = type == t
                    Surface(
                        onClick = { type = t },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) NavyDeep else Color.White,
                        border = BorderStroke(1.dp, if (selected) NavyDeep else MaterialTheme.colorScheme.outline),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Text(t.label, style = MaterialTheme.typography.labelLarge, color = if (selected) Color.White else NavyDeep)
                        }
                    }
                }
            }
        }
        item {
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Service Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    serviceCategories.forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = { category = option; expanded = false })
                    }
                }
            }
        }
        item { OutlinedTextField(name, { name = it }, label = { Text("Customer Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(phone, { phone = it }, label = { Text("Phone Number *") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(address, { address = it }, label = { Text("Site Address") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(date, { date = it }, label = { Text("Preferred Date (e.g. 2027-01-05)") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item {
            OutlinedTextField(
                description,
                { description = it },
                label = { Text("Details / Issue Description *") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Button(
                onClick = { onSubmit(type, category, name, phone, address, date, description) },
                enabled = name.isNotBlank() && phone.length >= 5 && description.trim().length >= 3,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_service_button")
            ) {
                Text("Submit ${type.label} Request")
            }
        }
    }
}

@Composable
private fun QuoteRequestForm(
    prefillTitle: String,
    profile: UserProfile?,
    onSubmit: (String, String, String, String, String, String) -> Unit
) {
    var name by remember(profile) { mutableStateOf(profile?.displayName.orEmpty()) }
    var phone by remember(profile) { mutableStateOf(profile?.phone.orEmpty()) }
    var title by remember(prefillTitle) { mutableStateOf(prefillTitle) }
    var waterSource by remember { mutableStateOf("") }
    var capacity by remember { mutableStateOf("") }
    var reqs by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { OutlinedTextField(name, { name = it }, label = { Text("Your Name / Company *") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(phone, { phone = it }, label = { Text("Phone / WhatsApp *") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(title, { title = it }, label = { Text("Product or Plant Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(capacity, { capacity = it }, label = { Text("Required Capacity (e.g. 500 LPH, 2 Ton/Hr)") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(waterSource, { waterSource = it }, label = { Text("Raw Water Source / TDS (if known)") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(reqs, { reqs = it }, label = { Text("Additional Requirements & City") }, minLines = 3, modifier = Modifier.fillMaxWidth()) }
        item {
            Button(
                onClick = { onSubmit(name, phone, title, waterSource, capacity, reqs) },
                enabled = name.isNotBlank() && phone.length >= 5 && title.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyBlue),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_quote_button")
            ) {
                Text("Submit Quotation Request")
            }
        }
    }
}

@Composable
private fun HistoryList(
    requests: List<ServiceRequest>,
    quotes: List<Quotation>
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Service & Complaint Tickets (${requests.size})", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
        }
        if (requests.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.Build, "No service tickets yet", "Booked installations, maintenance, and complaints appear here.") }
        } else {
            items(requests, key = { it.id }) { req ->
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(req.ticketNumber, style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                            StatusPill(req.status, tone = if (req.status == "RESOLVED") "success" else "info")
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${req.requestType} • ${req.serviceCategory}", style = MaterialTheme.typography.titleSmall, color = SkyBlue)
                        Text(req.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (req.adminNotes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Support Note: ${req.adminNotes}", style = MaterialTheme.typography.bodySmall, color = NavyDeep)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text("My Quotations (${quotes.size})", style = MaterialTheme.typography.titleMedium, color = NavyDeep)
        }
        if (quotes.isEmpty()) {
            item { EmptyStateCard(Icons.Rounded.RequestQuote, "No quotation requests", "Request a custom plant or bulk quote anytime.") }
        } else {
            items(quotes, key = { it.id }) { q ->
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(q.quoteNumber, style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                            StatusPill(q.status, tone = if (q.status == "ISSUED" || q.status == "ACCEPTED") "success" else "info")
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(q.projectTitle, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                        if (q.totalAmount > 0.0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Quoted Total: ${formatPkr(q.totalAmount)}", style = MaterialTheme.typography.titleSmall, color = SkyBlue)
                        }
                        if (q.requirements.isNotBlank()) {
                            Text(q.requirements, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
