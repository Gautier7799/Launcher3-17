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

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val GlassFill = Color.White.copy(alpha = 0.14f)
private val GlassStroke = Color.White.copy(alpha = 0.22f)
private val LabelColor = Color.White

@Composable
fun AppLibraryScreen(
    onLaunch: (AppInfo) -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        apps = AppRepository.load(context)
    }

    val grouped = remember(apps) {
        AppCategory.entries
            .map { it to apps.filter { app -> app.category == it } }
            .filter { it.second.isNotEmpty() }
    }
    val results = remember(apps, query) {
        if (query.isBlank()) emptyList()
        else apps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close App Library",
                        tint = Color.White,
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "App Library",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(10.dp))
            SearchField(query) { query = it }
            Spacer(Modifier.height(16.dp))

            if (query.isBlank()) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    items(grouped) { (category, list) ->
                        CategoryCard(category.title, list, onLaunch)
                    }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
                    items(results) { app ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIcon(app, 44.dp, onClick = { onLaunch(app) })
                            Spacer(Modifier.width(14.dp))
                            Text(app.label, style = TextStyle(color = LabelColor, fontSize = 17.sp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit) {
    BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
        cursorBrush = SolidColor(Color.White),
        modifier = Modifier.fillMaxWidth(),
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GlassFill)
                    .border(0.5.dp, GlassStroke, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (value.isEmpty()) {
                    Text(
                        "Search apps",
                        style = TextStyle(color = Color.White.copy(alpha = 0.7f), fontSize = 16.sp)
                    )
                }
                inner()
            }
        }
    )
}

@Composable
private fun CategoryCard(
    title: String,
    apps: List<AppInfo>,
    onLaunch: (AppInfo) -> Unit,
) {
    Column {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(28.dp))
                .background(GlassFill)
                .border(0.5.dp, GlassStroke, RoundedCornerShape(28.dp))
        ) {
            val pad = 14.dp
            val gap = 10.dp
            val icon = (maxWidth - pad * 2 - gap) / 2
            Column(
                modifier = Modifier.padding(pad),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    Slot(apps.getOrNull(0), icon, onLaunch)
                    Slot(apps.getOrNull(1), icon, onLaunch)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    Slot(apps.getOrNull(2), icon, onLaunch)
                    if (apps.size > 4) {
                        MiniCluster(apps.drop(3).take(4), icon, onLaunch)
                    } else {
                        Slot(apps.getOrNull(3), icon, onLaunch)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            style = TextStyle(color = LabelColor, fontSize = 13.sp),
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}

@Composable
private fun Slot(app: AppInfo?, size: Dp, onLaunch: (AppInfo) -> Unit) {
    if (app != null) {
        AppIcon(app, size, onClick = { onLaunch(app) })
    } else {
        Spacer(Modifier.size(size))
    }
}

@Composable
private fun MiniCluster(apps: List<AppInfo>, size: Dp, onLaunch: (AppInfo) -> Unit) {
    val gap = 4.dp
    val mini = (size - gap) / 2
    Column(
        modifier = Modifier.size(size),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            Slot(apps.getOrNull(0), mini, onLaunch)
            Slot(apps.getOrNull(1), mini, onLaunch)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            Slot(apps.getOrNull(2), mini, onLaunch)
            Slot(apps.getOrNull(3), mini, onLaunch)
        }
    }
}

@Composable
private fun AppIcon(app: AppInfo, size: Dp, onClick: () -> Unit) {
    Image(
        bitmap = app.icon,
        contentDescription = app.label,
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.225f))
            .clickable(onClick = onClick)
    )
}
