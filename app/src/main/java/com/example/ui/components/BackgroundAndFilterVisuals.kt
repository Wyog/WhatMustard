package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.BackgroundCatalog
import com.example.data.catalog.BgPattern
import com.example.data.catalog.BridgeNetworkCatalog
import com.example.data.catalog.FilterCatalog
import com.example.ui.theme.SignalMint
import kotlin.math.sin

@Composable
fun ProceduralBackgroundBox(
    backgroundId: Int,
    filterId: Int? = null,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val bg = remember(backgroundId) { BackgroundCatalog.get(backgroundId) }
    val filter = remember(filterId) { filterId?.let { FilterCatalog.get(it) } }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(bg.color1, bg.color2),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )
            )
            val patternAlpha = 0.22f
            val acc = bg.accent.copy(alpha = patternAlpha)
            when (bg.pattern) {
                BgPattern.DOTS -> {
                    val step = 48f
                    var x = 16f
                    while (x < size.width) {
                        var y = 16f
                        while (y < size.height) {
                            drawCircle(acc, radius = 5f, center = Offset(x, y))
                            y += step
                        }
                        x += step
                    }
                }
                BgPattern.GRID, BgPattern.CHALK -> {
                    val step = 54f
                    var x = 0f
                    while (x < size.width) {
                        drawLine(acc, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5f)
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(acc, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
                        y += step
                    }
                }
                BgPattern.STARS -> {
                    for (i in 0..28) {
                        val px = ((i * 97 + bg.id * 31) % 100) / 100f * size.width
                        val py = ((i * 53 + bg.id * 17) % 100) / 100f * size.height
                        drawCircle(acc.copy(alpha = 0.45f), radius = (i % 3 + 2).toFloat(), center = Offset(px, py))
                    }
                }
                BgPattern.WAVES -> {
                    for (row in 1..6) {
                        val baseY = size.height * row / 7f
                        val path = Path().apply {
                            moveTo(0f, baseY)
                            var x = 0f
                            while (x <= size.width) {
                                lineTo(x, baseY + sin(x * 0.02f + row) * 18f)
                                x += 16f
                            }
                        }
                        drawPath(path, acc, style = Stroke(width = 3f))
                    }
                }
                BgPattern.STRIPES -> {
                    val step = 52f
                    var x = -size.height
                    while (x < size.width) {
                        drawLine(acc, Offset(x, 0f), Offset(x + size.height, size.height), strokeWidth = 10f)
                        x += step
                    }
                }
                BgPattern.RINGS -> {
                    for (r in 1..5) {
                        drawCircle(
                            color = acc,
                            radius = size.minDimension * 0.16f * r,
                            center = Offset(size.width * 0.8f, size.height * 0.25f),
                            style = Stroke(width = 3f)
                        )
                    }
                }
                else -> {
                    for (i in 0..16) {
                        val px = ((i * 71 + bg.id * 19) % 100) / 100f * size.width
                        val py = ((i * 43 + bg.id * 29) % 100) / 100f * size.height
                        drawCircle(acc, radius = 14f + (i % 4) * 8f, center = Offset(px, py))
                    }
                }
            }
            if (filter != null) {
                drawRect(color = filter.tintColor.copy(alpha = filter.tintAlpha))
            }
        }
        content()
    }
}

@Composable
fun CheckmarkStatusIcon(
    checkmark: String,
    modifier: Modifier = Modifier
) {
    when (checkmark) {
        "read" -> Icon(
            imageVector = Icons.Default.DoneAll,
            contentDescription = "Read",
            tint = SignalMint,
            modifier = modifier.size(16.dp)
        )
        "delivered" -> Icon(
            imageVector = Icons.Default.DoneAll,
            contentDescription = "Delivered",
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = modifier.size(16.dp)
        )
        else -> Icon(
            imageVector = Icons.Default.Check,
            contentDescription = "Sent",
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = modifier.size(15.dp)
        )
    }
}

@Composable
fun UserCheckmarkBadge(badgeType: String) {
    when (badgeType) {
        "verified", "mustard_pro" -> Icon(
            imageVector = Icons.Default.Verified,
            contentDescription = "Verified checkmark",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        "school_verified" -> Icon(
            imageVector = Icons.Default.School,
            contentDescription = "School verified",
            tint = SignalMint,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun NetworkBridgeChip(networkId: String) {
    val net = remember(networkId) { BridgeNetworkCatalog.get(networkId) }
    Surface(
        color = net.color.copy(alpha = 0.16f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = net.name,
            color = if (networkId == "snapchat") Color(0xFF7A6A00) else net.color,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun BackgroundPickerDialog(
    selectedId: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }
    val filtered = remember(selectedCategory, search) {
        BackgroundCatalog.all.filter { bg ->
            (selectedCategory == "All" || bg.category == selectedCategory) &&
                (search.isBlank() || bg.name.contains(search, ignoreCase = true))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("450 Backgrounds Studio") },
        text = {
            Column(modifier = Modifier.fillMaxWidth().height(420.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search 450 backgrounds...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == "All",
                            onClick = { selectedCategory = "All" },
                            label = { Text("All (450)") }
                        )
                    }
                    items(BackgroundCatalog.categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filtered, key = { it.id }) { bg ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (bg.id == selectedId) 3.dp else 1.dp,
                                    color = if (bg.id == selectedId) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(0.4f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    onSelect(bg.id)
                                    onDismiss()
                                }
                        ) {
                            ProceduralBackgroundBox(
                                backgroundId = bg.id,
                                modifier = Modifier.fillMaxWidth().height(56.dp)
                            ) {
                                Text(
                                    text = "#${bg.id + 1}",
                                    color = if (bg.darkSurface) Color.White else Color.Black,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp)
                                )
                            }
                            Text(
                                text = bg.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(4.dp)
                            )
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
fun FilterPickerStrip(
    selectedFilterId: Int,
    onSelect: (Int) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }
    val filters = remember(selectedCategory, search) {
        FilterCatalog.all.filter { f ->
            (selectedCategory == "All" || f.category == selectedCategory) &&
                (search.isBlank() || f.name.contains(search, ignoreCase = true))
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("300 Filters (${filters.size} shown)", style = MaterialTheme.typography.labelLarge)
            Text(
                text = FilterCatalog.get(selectedFilterId).name,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search 300 filters...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChip(
                    selected = selectedCategory == "All",
                    onClick = { selectedCategory = "All" },
                    label = { Text("All 300") }
                )
            }
            items(FilterCatalog.categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(filters, key = { it.id }) { filter ->
                val isSel = filter.id == selectedFilterId
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(74.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSel) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .border(
                            width = if (isSel) 2.dp else 0.dp,
                            color = if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelect(filter.id) }
                        .padding(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(filter.tintColor.copy(alpha = 0.25f + filter.tintAlpha)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#${filter.id + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = filter.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
