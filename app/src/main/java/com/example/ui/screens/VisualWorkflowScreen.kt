package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.model.WorkflowEdgeEntity
import com.example.data.model.WorkflowNodeEntity
import com.example.data.model.WorkflowNodeType
import com.example.ui.components.GlassSaasCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.BorderHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanDim
import com.example.ui.theme.CyanSignal
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.EmeraldLoot
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAgent
import kotlin.math.roundToInt

@Composable
fun VisualWorkflowScreen(
    nodes: List<WorkflowNodeEntity>,
    edges: List<WorkflowEdgeEntity>,
    activeNodeId: String?,
    selectedNodeId: String?,
    isWorkflowRunning: Boolean,
    onSelectNode: (String?) -> Unit,
    onMoveNode: (String, Float, Float) -> Unit,
    onToggleNode: (WorkflowNodeEntity) -> Unit,
    onAddNode: (WorkflowNodeType) -> Unit,
    onConnectNodes: (String, String) -> Unit,
    onDeleteNode: (String) -> Unit,
    onSimulateRun: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isConnectMode by remember { mutableStateOf(false) }
    var connectSourceId by remember { mutableStateOf<String?>(null) }
    val selectedNode = nodes.firstOrNull { it.id == selectedNodeId }

    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()
    val density = LocalDensity.current
    val nodeWidthDp = 220.dp
    val nodeHeightDp = 122.dp
    val nodeWidthPx = with(density) { nodeWidthDp.toPx() }
    val nodeHeightPx = with(density) { nodeHeightDp.toPx() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            title = "Visual Workflow Builder",
            subtitle = "Drag nodes on canvas, connect steps & simulate pipeline (DEMO mode)",
            trailing = {
                Button(
                    onClick = onSimulateRun,
                    enabled = !isWorkflowRunning,
                    modifier = Modifier.testTag("simulate_workflow_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldLoot,
                        contentColor = ObsidianBg
                    )
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isWorkflowRunning) "Running..." else "Dry-Run")
                }
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = isConnectMode,
                onClick = {
                    isConnectMode = !isConnectMode
                    connectSourceId = null
                },
                leadingIcon = {
                    Icon(Icons.Outlined.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                label = {
                    Text(
                        when {
                            !isConnectMode -> "Connect Nodes"
                            connectSourceId == null -> "Tap Source Node"
                            else -> "Tap Target Node"
                        }
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CyanDim,
                    selectedLabelColor = CyanSignal
                )
            )

            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(WorkflowNodeType.entries) { type ->
                    OutlinedButton(
                        onClick = { onAddNode(type) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(type.label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = ObsidianBg,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(hScroll)
                    .verticalScroll(vScroll)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 1050.dp, height = 760.dp)
                        .background(CharcoalSurface.copy(alpha = 0.65f))
                ) {
                    // Grid + Bezier Connections Layer
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val gridStep = 28.dp.toPx()
                        var gx = gridStep
                        while (gx < size.width) {
                            var gy = gridStep
                            while (gy < size.height) {
                                drawCircle(
                                    color = BorderSubtle.copy(alpha = 0.5f),
                                    radius = 1.6f,
                                    center = Offset(gx, gy)
                                )
                                gy += gridStep
                            }
                            gx += gridStep
                        }

                        val nodeMap = nodes.associateBy { it.id }
                        edges.forEach { edge ->
                            val from = nodeMap[edge.fromNodeId]
                            val to = nodeMap[edge.toNodeId]
                            if (from != null && to != null) {
                                val start = Offset(
                                    x = from.posX.dp.toPx() + nodeWidthPx / 2f,
                                    y = from.posY.dp.toPx() + nodeHeightPx / 2f
                                )
                                val end = Offset(
                                    x = to.posX.dp.toPx() + nodeWidthPx / 2f,
                                    y = to.posY.dp.toPx() + nodeHeightPx / 2f
                                )
                                val isPulsing = activeNodeId == from.id || activeNodeId == to.id
                                val lineColor = when {
                                    isPulsing -> EmeraldLoot
                                    from.isEnabled && to.isEnabled -> CyanSignal.copy(alpha = 0.7f)
                                    else -> TextMuted.copy(alpha = 0.35f)
                                }
                                val ctrlOffset = ((end.x - start.x) * 0.45f).coerceAtLeast(60f)
                                val path = Path().apply {
                                    moveTo(start.x, start.y)
                                    cubicTo(
                                        start.x + ctrlOffset,
                                        start.y,
                                        end.x - ctrlOffset,
                                        end.y,
                                        end.x,
                                        end.y
                                    )
                                }
                                drawPath(
                                    path = path,
                                    color = lineColor,
                                    style = Stroke(width = if (isPulsing) 5f else 3f, cap = StrokeCap.Round)
                                )
                                drawCircle(color = lineColor, radius = 6f, center = end)
                            }
                        }
                    }

                    // Draggable Node Cards
                    nodes.forEach { node ->
                        DraggableWorkflowNode(
                            node = node,
                            nodeWidthDp = nodeWidthDp,
                            nodeHeightDp = nodeHeightDp,
                            isSelected = node.id == selectedNodeId || node.id == connectSourceId,
                            isActivePulse = node.id == activeNodeId,
                            onTap = {
                                if (isConnectMode) {
                                    val src = connectSourceId
                                    if (src == null) {
                                        connectSourceId = node.id
                                    } else {
                                        onConnectNodes(src, node.id)
                                        connectSourceId = null
                                        isConnectMode = false
                                    }
                                } else {
                                    onSelectNode(node.id)
                                }
                            },
                            onDragEnd = { newX, newY ->
                                onMoveNode(node.id, newX, newY)
                            }
                        )
                    }
                }
            }
        }

        if (selectedNode != null) {
            GlassSaasCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = BorderHighlight
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedNode.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = selectedNode.configSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = selectedNode.isEnabled,
                            onCheckedChange = { onToggleNode(selectedNode) }
                        )
                        IconButton(onClick = { onDeleteNode(selectedNode.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete node",
                                tint = CrimsonAlert
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DraggableWorkflowNode(
    node: WorkflowNodeEntity,
    nodeWidthDp: androidx.compose.ui.unit.Dp,
    nodeHeightDp: androidx.compose.ui.unit.Dp,
    isSelected: Boolean,
    isActivePulse: Boolean,
    onTap: () -> Unit,
    onDragEnd: (Float, Float) -> Unit
) {
    val density = LocalDensity.current
    var dragX by remember(node.id) { mutableFloatStateOf(node.posX) }
    var dragY by remember(node.id) { mutableFloatStateOf(node.posY) }

    LaunchedEffect(node.posX, node.posY) {
        dragX = node.posX
        dragY = node.posY
    }

    val nodeType = enumValues<WorkflowNodeType>().firstOrNull { it.name == node.nodeType }
        ?: WorkflowNodeType.RESEARCH

    val accent = when (nodeType) {
        WorkflowNodeType.RESEARCH -> CyanSignal
        WorkflowNodeType.VERIFY -> EmeraldLoot
        WorkflowNodeType.FILTER -> VioletAgent
        WorkflowNodeType.DUPLICATE_CHECK -> Color(0xFF38BDF8)
        WorkflowNodeType.GENERATE_CONTENT -> GoldAmber
        WorkflowNodeType.APPROVAL -> EmeraldLoot
        WorkflowNodeType.PUBLISH -> CrimsonAlert
    }

    val icon = when (nodeType) {
        WorkflowNodeType.RESEARCH -> Icons.Outlined.AutoAwesome
        WorkflowNodeType.VERIFY -> Icons.Outlined.VerifiedUser
        WorkflowNodeType.FILTER -> Icons.Outlined.FilterAlt
        WorkflowNodeType.DUPLICATE_CHECK -> Icons.Outlined.ContentCopy
        WorkflowNodeType.GENERATE_CONTENT -> Icons.Outlined.EditNote
        WorkflowNodeType.APPROVAL -> Icons.Outlined.Gavel
        WorkflowNodeType.PUBLISH -> Icons.Outlined.Send
    }

    val borderColor by animateColorAsState(
        targetValue = when {
            isActivePulse -> EmeraldLoot
            isSelected -> CyanSignal
            node.isEnabled -> accent.copy(alpha = 0.5f)
            else -> BorderSubtle
        },
        label = "nodeBorder"
    )

    Surface(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = with(density) { dragX.dp.toPx() }.roundToInt(),
                    y = with(density) { dragY.dp.toPx() }.roundToInt()
                )
            }
            .size(width = nodeWidthDp, height = nodeHeightDp)
            .pointerInput(node.id) {
                detectDragGestures(
                    onDragEnd = { onDragEnd(dragX, dragY) },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragX = (dragX + with(density) { dragAmount.x.toDp().value }).coerceIn(8f, 810f)
                        dragY = (dragY + with(density) { dragAmount.y.toDp().value }).coerceIn(8f, 620f)
                    }
                )
            }
            .clickable(onClick = onTap),
        shape = RoundedCornerShape(14.dp),
        color = if (node.isEnabled) CardSurface else CharcoalSurface,
        border = BorderStroke(if (isActivePulse || isSelected) 2.dp else 1.dp, borderColor),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPillBadge(
                    text = nodeType.badge,
                    textColor = accent,
                    backgroundColor = accent.copy(alpha = 0.14f),
                    icon = icon
                )
                StatusPillBadge(
                    text = if (node.isEnabled) "ON" else "PAUSED",
                    textColor = if (node.isEnabled) EmeraldLoot else TextMuted,
                    backgroundColor = if (node.isEnabled) EmeraldDim.copy(alpha = 0.6f) else CharcoalSurface
                )
            }

            Column {
                Text(
                    text = node.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = node.configSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
