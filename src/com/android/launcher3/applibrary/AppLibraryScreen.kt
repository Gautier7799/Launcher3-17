/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.launcher3.applibrary

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.isSystemInDarkTheme

private data class LibraryCategory(
    val id: String,
    val title: String,
    val apps: List<AppInfo>,
)

@Composable
fun AppLibraryScreen(
    onLaunch: (AppInfo) -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val darkTheme = isSystemInDarkTheme()
    val colorScheme = remember(context, darkTheme) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (darkTheme) darkColorScheme() else lightColorScheme()
        }
    }

    MaterialTheme(colorScheme = colorScheme) {
        AppLibraryContent(onLaunch = onLaunch, onClose = onClose)
    }
}

@Composable
private fun AppLibraryContent(
    onLaunch: (AppInfo) -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var customCategories by remember { mutableStateOf<List<AppLibraryCustomCategory>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(false) }
    var createDialogOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        apps = AppRepository.load(context)
        customCategories = AppLibraryCategoryStore.load(context)
    }

    val categories = remember(apps, customCategories) {
        val custom = customCategories.mapNotNull { category ->
            val selected = apps.filter { it.packageName in category.packageNames }
            if (selected.isEmpty()) null else LibraryCategory(category.id, category.title, selected)
        }
        val assignedPackages = custom.flatMap { it.apps }.map { it.packageName }.toSet()
        val automatic = AppCategory.entries.mapNotNull { category ->
            val members = apps.filter {
                it.category == category && it.packageName !in assignedPackages
            }
            if (members.isEmpty()) null else LibraryCategory(
                id = "auto_${category.name}",
                title = category.title,
                apps = members,
            )
        }
        custom + automatic
    }

    val searchResults = remember(apps, query) {
        if (query.isBlank()) emptyList()
        else apps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            LibraryHeader(
                searchOpen = searchOpen,
                onSearchClick = {
                    searchOpen = !searchOpen
                    if (!searchOpen) query = ""
                },
                onAddClick = { createDialogOpen = true },
            )
            if (searchOpen) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Search apps") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                )
            }
            Spacer(Modifier.height(14.dp))

            if (searchOpen && query.isNotBlank()) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(searchResults, key = { it.packageName }) { app ->
                        SearchResultRow(app, onClick = { onLaunch(app) })
                    }
                }
            } else if (categories.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No apps available",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            } else {
                LazyVerticalGrid(
                    modifier = Modifier.weight(1f),
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(start = 2.dp, end = 2.dp, bottom = 28.dp),
                ) {
                    items(categories, key = { it.id }) { category ->
                        CategoryCard(category.title, category.apps, onLaunch)
                    }
                }
            }
        }
    }

    if (createDialogOpen) {
        CreateCategoryDialog(
            apps = apps,
            existingCategories = customCategories,
            onDismiss = { createDialogOpen = false },
            onSave = { title, packageNames ->
                val updated = customCategories + AppLibraryCustomCategory(
                    id = java.util.UUID.randomUUID().toString(),
                    title = title,
                    packageNames = packageNames,
                )
                if (AppLibraryCategoryStore.save(context, updated)) {
                    customCategories = updated
                    true
                } else {
                    false
                }
            },
        )
    }
}

@Composable
private fun LibraryHeader(
    searchOpen: Boolean,
    onSearchClick: () -> Unit,
    onAddClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.82f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
        ),
    ) {
        Row(
            modifier = Modifier.height(64.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onSearchClick) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = if (searchOpen) "Close search" else "Search apps",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    text = "App Library",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
            IconButton(onClick = onAddClick) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Create category",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun CategoryCard(
    title: String,
    apps: List<AppInfo>,
    onLaunch: (AppInfo) -> Unit,
) {
    Column {
        Surface(
            modifier = Modifier.fillMaxWidth().aspectRatio(0.92f),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
            ),
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AppSlot(apps.getOrNull(0), Modifier.weight(1f), onLaunch)
                    AppSlot(apps.getOrNull(1), Modifier.weight(1f), onLaunch)
                }
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AppSlot(apps.getOrNull(2), Modifier.weight(1f), onLaunch)
                    if (apps.size > 4) {
                        MiniCluster(apps.drop(3).take(4), Modifier.weight(1f), onLaunch)
                    } else {
                        AppSlot(apps.getOrNull(3), Modifier.weight(1f), onLaunch)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AppSlot(
    app: AppInfo?,
    modifier: Modifier,
    onLaunch: (AppInfo) -> Unit,
) {
    if (app == null) {
        Spacer(modifier.aspectRatio(1f))
    } else {
        Image(
            bitmap = app.icon,
            contentDescription = app.label,
            modifier = modifier
                .aspectRatio(1f)
                .clip(RoundedCornerShape(22.dp))
                .clickable { onLaunch(app) },
        )
    }
}

@Composable
private fun MiniCluster(
    apps: List<AppInfo>,
    modifier: Modifier,
    onLaunch: (AppInfo) -> Unit,
) {
    Column(modifier.aspectRatio(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            AppSlot(apps.getOrNull(0), Modifier.weight(1f), onLaunch)
            AppSlot(apps.getOrNull(1), Modifier.weight(1f), onLaunch)
        }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            AppSlot(apps.getOrNull(2), Modifier.weight(1f), onLaunch)
            AppSlot(apps.getOrNull(3), Modifier.weight(1f), onLaunch)
        }
    }
}

@Composable
private fun SearchResultRow(app: AppInfo, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            bitmap = app.icon,
            contentDescription = null,
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = app.label,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun CreateCategoryDialog(
    apps: List<AppInfo>,
    existingCategories: List<AppLibraryCustomCategory>,
    onDismiss: () -> Unit,
    onSave: (String, List<String>) -> Boolean,
) {
    var title by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val selected = remember { mutableStateListOf<String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Create category",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Category name") },
                    shape = RoundedCornerShape(16.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Choose apps",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${selected.size} selected",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(apps, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (app.packageName in selected) selected.remove(app.packageName)
                                    else selected.add(app.packageName)
                                }
                                .padding(horizontal = 2.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(
                                bitmap = app.icon,
                                contentDescription = null,
                                modifier = Modifier.size(36.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                app.label,
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Checkbox(
                                checked = app.packageName in selected,
                                onCheckedChange = { checked ->
                                    if (checked) selected.add(app.packageName)
                                    else selected.remove(app.packageName)
                                },
                            )
                        }
                    }
                }
                if (error != null) {
                    Text(
                        error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && selected.isNotEmpty(),
                onClick = {
                    val cleanTitle = title.trim()
                    if (existingCategories.any { it.title.equals(cleanTitle, ignoreCase = true) }) {
                        error = "A category with this name already exists"
                    } else if (onSave(cleanTitle, selected.toList())) {
                        onDismiss()
                    } else {
                        error = "Could not save category. Please try again."
                    }
                },
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
