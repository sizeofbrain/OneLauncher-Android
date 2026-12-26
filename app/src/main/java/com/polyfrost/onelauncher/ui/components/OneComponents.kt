package com.polyfrost.onelauncher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.polyfrost.onelauncher.R
import com.polyfrost.onelauncher.data.ModLoader
import com.polyfrost.onelauncher.data.ToastMessage
import com.polyfrost.onelauncher.ui.theme.LocalOneColors
import com.polyfrost.onelauncher.ui.theme.LocalOneMonoFont
import com.polyfrost.onelauncher.ui.theme.oneShape

@Composable
fun OneCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val c = LocalOneColors.current
    val shape = oneShape(12.dp)
    val bg = if (elevated) c.pageElevated else c.card
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = bg,
        border = BorderStroke(1.dp, c.border)
    ) {
        content()
    }
}

@Composable
fun OnePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    danger: Boolean = false
) {
    val c = LocalOneColors.current
    val bg = if (danger) c.danger else c.brand
    val fg = if (danger) Color.White else c.onBrandStrong
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(44.dp),
        shape = oneShape(10.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = fg,
            disabledContainerColor = c.brandDisabled,
            disabledContentColor = fg.copy(alpha = 0.6f)
        )
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun OneSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val c = LocalOneColors.current
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(42.dp),
        shape = oneShape(10.dp),
        border = BorderStroke(1.dp, c.border),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = c.component,
            contentColor = c.fgPrimary
        )
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun OneSectionHeader(text: String, modifier: Modifier = Modifier) {
    val c = LocalOneColors.current
    Text(
        text = text,
        color = c.fgSecondary,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier.padding(top = 16.dp, bottom = 8.dp, start = 2.dp)
    )
}

@Composable
fun OneSettingsRow(
    icon: ImageVector,
    title: String,
    description: String,
    danger: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit
) {
    val c = LocalOneColors.current
    val shape = oneShape(12.dp)
    val bg = if (danger) c.danger.copy(alpha = 26f / 255f) else c.pageElevated
    val borderColor = if (danger) c.danger.copy(alpha = 128f / 255f) else c.border
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (danger) c.danger else c.fgPrimary,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                color = c.fgPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = description,
                color = c.fgSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
        trailing()
    }
}

@Composable
fun OneToggle(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val c = LocalOneColors.current
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = c.onBrandStrong,
            checkedTrackColor = c.brand,
            uncheckedThumbColor = c.fgSecondary,
            uncheckedTrackColor = c.component,
            uncheckedBorderColor = c.border
        )
    )
}

@Composable
fun OneBadge(
    text: String,
    color: Color? = null,
    textColor: Color? = null
) {
    val c = LocalOneColors.current
    val bg = color ?: c.ghostOverlayHover
    val fg = textColor ?: c.fgPrimary
    Box(
        modifier = Modifier
            .clip(oneShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun LoaderIconBadge(loader: ModLoader, size: Dp = 20.dp) {
    val resId = when (loader) {
        ModLoader.FABRIC, ModLoader.QUILT, ModLoader.ORNITHE -> R.drawable.ic_fabric
        ModLoader.FORGE -> R.drawable.ic_forge
        ModLoader.NEOFORGE -> R.drawable.ic_neoforge
        ModLoader.VANILLA -> R.drawable.ic_oneclient_logo
    }
    Image(
        painter = painterResource(resId),
        contentDescription = loader.displayName,
        modifier = Modifier.size(size)
    )
}

@Composable
fun OneLogLine(line: String) {
    val c = LocalOneColors.current
    val mono = LocalOneMonoFont.current
    val tint = when {
        line.contains("/ERROR") || line.contains("Exception") || line.contains("FATAL") -> c.codeError
        line.contains("/WARN") -> c.codeWarn
        line.contains("/DEBUG") -> c.codeDebug
        line.contains("[CHAT]") -> c.codeChat
        line.contains("/INFO") || line.contains("[OneLauncher]") -> c.codeInfo
        else -> c.codeMuted
    }
    Text(
        text = line,
        color = tint,
        fontFamily = mono,
        fontSize = 11.sp,
        lineHeight = 15.sp
    )
}

@Composable
fun OneToastOverlay(toasts: List<ToastMessage>, modifier: Modifier = Modifier) {
    val c = LocalOneColors.current
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        toasts.forEach { toast ->
            val shape = oneShape(10.dp)
            Row(
                modifier = Modifier
                    .clip(shape)
                    .background(if (toast.isError) c.danger else c.pageElevated)
                    .border(1.dp, if (toast.isError) c.danger else c.borderHover, shape)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = toast.title,
                    color = if (toast.isError) Color.White else c.fgPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun OnePillTabRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val c = LocalOneColors.current
    Row(
        modifier = modifier
            .clip(oneShape(10.dp))
            .background(c.pageElevated)
            .border(1.dp, c.border, oneShape(10.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        content = content
    )
}
