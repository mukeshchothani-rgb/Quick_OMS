package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.OrderEntity
import com.example.ui.theme.AjioSlate
import com.example.ui.theme.AmazonOrange
import com.example.ui.theme.BorderLight
import com.example.ui.theme.FlipkartBlue
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MeeshoMagenta
import com.example.ui.theme.MyntraRose
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.ShopifyGreen
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WisdomIndigo

@Composable
fun WisdomBrandMark(modifier: Modifier = Modifier, size: Dp = 28.dp) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .background(WisdomIndigo),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.68f)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = Stroke(width = w * 0.14f, cap = StrokeCap.Round)
            drawCircle(
                color = Color.White,
                radius = w * 0.34f,
                center = Offset(w * 0.48f, h * 0.46f),
                style = stroke
            )
            drawLine(
                color = Color.White,
                start = Offset(w * 0.56f, h * 0.56f),
                end = Offset(w * 0.88f, h * 0.88f),
                strokeWidth = w * 0.15f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun MarketplaceBadge(
    marketplace: String,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    val (bg, fg, code) = when (marketplace.lowercase()) {
        "flipkart" -> Triple(Color(0xFFFEF08A), FlipkartBlue, "FK")
        "meesho" -> Triple(Color(0xFFFCE7F3), MeeshoMagenta, "M")
        "amazon" -> Triple(Color(0xFFFFEDD5), AmazonOrange, "a")
        "myntra" -> Triple(Color(0xFFFFE4E6), MyntraRose, "M")
        "shopify" -> Triple(Color(0xFFDCFCE7), ShopifyGreen, "S")
        "ajio" -> Triple(Color(0xFFE2E8F0), AjioSlate, "A")
        "shopdeck" -> Triple(Color(0xFFE0E7FF), WisdomIndigo, "SD")
        "snapdeal" -> Triple(Color(0xFFFFE4E6), Color(0xFFE11D48), "SD")
        "nykaa" -> Triple(Color(0xFFFCE7F3), Color(0xFFDB2777), "N")
        "firstcry" -> Triple(Color(0xFFE0F2FE), Color(0xFF0284C7), "FC")
        "tatacliq" -> Triple(Color(0xFFF3E8FF), Color(0xFF7E22CE), "TC")
        "citymall" -> Triple(Color(0xFFCCFBF1), Color(0xFF0F766E), "CM")
        else -> Triple(Color(0xFFEDE9FE), WisdomIndigo, marketplace.take(2).uppercase())
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.25f), RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = code,
            color = fg,
            fontSize = (size.value * 0.42f).sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun ProductThumbnail(
    imageKey: String,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    val drawableId = when (imageKey) {
        "green_suit" -> R.drawable.img_prod_green_suit_1797605211263
        "lavender_palazzo" -> R.drawable.img_prod_lavender_palazzo_1797605211125
        "mustard_kurti" -> R.drawable.img_prod_mustard_kurti_1797605210832
        "black_kurta" -> R.drawable.img_prod_black_kurta_1797605212624
        else -> null
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceSubtle)
            .border(1.dp, BorderLight, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (drawableId != null) {
            Image(
                painter = painterResource(id = drawableId),
                contentDescription = imageKey,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            val (tint, label) = when (imageKey) {
                "red_dupatta" -> Color(0xFFB91C1C) to "DUP"
                "navy_anarkali" -> Color(0xFF1E3A8A) to "ANK"
                else -> Color(0xFF0F766E) to "SAR"
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(color = tint.copy(alpha = 0.14f))
                val path = Path().apply {
                    moveTo(this@Canvas.size.width * 0.3f, this@Canvas.size.height * 0.22f)
                    lineTo(this@Canvas.size.width * 0.7f, this@Canvas.size.height * 0.22f)
                    lineTo(this@Canvas.size.width * 0.82f, this@Canvas.size.height * 0.82f)
                    lineTo(this@Canvas.size.width * 0.18f, this@Canvas.size.height * 0.82f)
                    close()
                }
                drawPath(path, color = tint)
            }
            Text(
                text = label,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun BarcodeStrip(
    code: String,
    modifier: Modifier = Modifier,
    height: Dp = 36.dp
) {
    Canvas(modifier = modifier.height(height)) {
        val bars = code.ifBlank { "1234567890" }.toCharArray()
        val step = size.width / (bars.size * 2.4f).coerceAtLeast(24f)
        var x = 0f
        bars.forEachIndexed { idx, c ->
            val w = if ((c.code + idx) % 2 == 0) step * 1.4f else step * 0.75f
            if (x + w <= size.width) {
                drawLine(
                    color = Color(0xFF0F172A),
                    start = Offset(x + w / 2, 0f),
                    end = Offset(x + w / 2, size.height),
                    strokeWidth = w
                )
            }
            x += w + step * 0.9f
        }
    }
}

@Composable
fun OrderRowCard(
    order: OrderEntity,
    showCheckbox: Boolean = false,
    isChecked: Boolean = false,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    showCourier: Boolean = false,
    actionButtonLabel: String? = null,
    actionButtonColor: Color = Color(0xFFE11D48),
    onActionClick: (() -> Unit)? = null,
    statusChipText: String? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White,
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 1.dp,
        shadowElevation = 0.5.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (showCheckbox) {
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = onCheckedChange
                    )
                }
                ProductThumbnail(imageKey = order.imageKey, size = 66.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Order: ${order.orderId}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = order.orderDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    Text(
                        text = "Sub: ${order.subOrderId}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "SKU: ${order.sku}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${order.productName} - ${order.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = "Size: ${order.size}  |  Qty: ${order.qty}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Margin: ~₹${"%.2f".format(order.marginEstimate)} (estimate)",
                                style = MaterialTheme.typography.bodySmall,
                                color = ProfitGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (showCourier) {
                                Text(
                                    text = "AWB: ${order.awb} • ${order.courier}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FlipkartBlue,
                                    fontFamily = JetBrainsMonoFamily
                                )
                            }
                        }
                        if (actionButtonLabel != null && onActionClick != null) {
                            Surface(
                                onClick = onActionClick,
                                color = actionButtonColor,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = actionButtonLabel,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MarketplaceBadge(marketplace = order.marketplace, size = 20.dp)
                        Text(
                            text = order.storeName,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (!statusChipText.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(WisdomIndigo.copy(alpha = 0.08f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = statusChipText,
                                style = MaterialTheme.typography.labelSmall,
                                color = WisdomIndigo,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OnlineStatusDot(color: Color = Color(0xFF16A34A)) {
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color)
    )
}
