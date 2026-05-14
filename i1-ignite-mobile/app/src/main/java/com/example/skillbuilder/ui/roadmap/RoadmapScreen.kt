package com.example.skillbuilder.ui.roadmap

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skillbuilder.data.remote.dto.Skill
import com.example.skillbuilder.data.remote.dto.UnitInfo


@Composable
fun RoadmapScreen(
    skills: List<Skill>,
    onUnitClick: (unitName: String, courseName: String) -> Unit,
) {
    val drawLineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)

    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Central vertical line
            Canvas(modifier = Modifier.fillMaxSize()) {
                val x = size.width / 2
                drawLine(
                    color = drawLineColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 3f
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                itemsIndexed(skills) { idx, skill ->
                    RoadmapSkillRow(
                        skill = skill,
                        isLeft = idx % 2 == 0,
                        onUnitClick = onUnitClick
                    )
                }
            }
        }
    }
}

@Composable
fun RoadmapSkillRow(
    skill: Skill,
    isLeft: Boolean,
    onUnitClick: (unitName: String, courseName: String) -> Unit
) {
    val isSkillCompleted = skill.units.all { it.status == "completed" }

    var expanded by rememberSaveable { mutableStateOf(true) }
    val drawLineColor = MaterialTheme.colorScheme.primary
    val (containerColor, textColor) = if (isSkillCompleted) {
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLeft) {
            // Left side: Skill card
            SkillItem(
                skill = skill,
                expanded = expanded,
                onExpandToggle = { expanded = !expanded },
                modifier = Modifier
                    .weight(1f)
                    .animateContentSize(),
                containerColor = containerColor,
                textColor = textColor,
                isLeft = isLeft
            )

            // Center connector
            Connector(
                isLeft = true,
                color = drawLineColor
            )

            // Right side: Units
            if (expanded) {
                Column(
                    modifier = Modifier
                        .weight(1f),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    skill.units.forEach { unit ->
                        UnitItem(
                            unit = unit,
                            isLeft = false,
                            onClick = { onUnitClick(unit.id, unit.name) }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        } else {
            // Right side: Units
            if (expanded) {
                Column(
                    modifier = Modifier
                        .weight(1f),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    skill.units.forEach { unit ->
                        UnitItem(
                            unit = unit,
                            isLeft = true,
                            onClick = { onUnitClick(unit.id, unit.name) }
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            // Center connector
            Connector(
                isLeft = false,
                color = drawLineColor
            )

            // Right side: Skill card
            SkillItem(
                skill = skill,
                expanded = expanded,
                onExpandToggle = { expanded = !expanded },
                modifier = Modifier.weight(1f),
                containerColor = containerColor,
                textColor = textColor,
                isLeft = isLeft
            )
        }
    }
}

@Composable
private fun Connector(isLeft: Boolean, color: Color) {
    Box(
        Modifier
            .width(32.dp)
            .fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width / 2
            val cy = size.height / 2
            if (isLeft) {
                drawLine(color, Offset(0f, cy), Offset(cx, cy), strokeWidth = 2f)
            } else {
                drawLine(color, Offset(size.width, cy), Offset(cx, cy), strokeWidth = 2f)
            }
            drawCircle(color, radius = 6f, center = Offset(cx, cy))
        }
    }
}

@Composable
fun SkillItem(
    skill: Skill,
    expanded: Boolean,
    onExpandToggle: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color,
    textColor: Color,
    isLeft: Boolean
) {
    Card(
        modifier = modifier
            .padding(vertical = 8.dp)
            .clickable { onExpandToggle() },
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = skill.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = textColor,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (expanded) "Hide units" else "Show units",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Collapse" else "Expand",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

//                Box(
//                    modifier = Modifier
//                        .clip(RoundedCornerShape(8.dp))
//                        .background(
//                            if (skill.status == "completed") MaterialTheme.colorScheme.primary.copy(
//                                alpha = 0.2f
//                            )
//                            else MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
//                        )
//                        .padding(horizontal = 8.dp, vertical = 4.dp)
//                ) {
//                    Text(
//                        if (skill.status == "completed") "Completed" else "In Progress",
//                        color = if (skill.status == "completed") MaterialTheme.colorScheme.primary
//                        else MaterialTheme.colorScheme.secondary,
//                        fontSize = 10.sp,
//                        fontWeight = FontWeight.Medium
//                    )
//                }
            }
        }
    }
}

@Composable
fun UnitItem(
    unit: UnitInfo,
    isLeft: Boolean,
    onClick: () -> Unit
) {
    val isCompleted = unit.status == "completed"
    val unitColor = if (isCompleted) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val cardColor = if (isCompleted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(if (isLeft) Alignment.CenterEnd else Alignment.CenterStart)
                .width(240.dp)
                .clickable { onClick() }
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = unit.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = unitColor,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (isCompleted) FontWeight.Medium else FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCompleted) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = "Unit Icon",
                            tint = if (isCompleted) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = if (isCompleted) "Completed" else "Not Started",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCompleted) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        fontWeight = if (isCompleted) FontWeight.Medium else FontWeight.Normal
                    )
                }
            }
        }
    }
}