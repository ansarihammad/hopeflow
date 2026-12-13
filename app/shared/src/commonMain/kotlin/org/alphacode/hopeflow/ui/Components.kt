package org.alphacode.hopeflow.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.alphacode.hopeflow.models.User

@Composable
fun HopeCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = HopeColors.Surface,
    borderColor: Color = HopeColors.Border,
    padding: Dp = 24.dp,
    shape: RoundedCornerShape = RoundedCornerShape(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .border(1.dp, borderColor, shape),
        shape = shape,
        color = backgroundColor,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(padding),
            content = content
        )
    }
}

@Composable
fun HopeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = true,
    isDanger: Boolean = false,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val bgColor = when {
        isDanger -> HopeColors.Danger
        isPrimary -> HopeColors.Primary
        else -> Color.White
    }
    val contentColor = when {
        isDanger || isPrimary -> Color.White
        else -> HopeColors.Primary
    }
    val borderModifier = if (!isPrimary && !isDanger) {
        Modifier.border(1.dp, HopeColors.Primary, RoundedCornerShape(12.dp))
    } else Modifier

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(48.dp)
            .then(borderModifier),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor,
            contentColor = contentColor,
            disabledContainerColor = HopeColors.BorderLight,
            disabledContentColor = HopeColors.TextMuted
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = if (isPrimary || isDanger) 2.dp else 0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun HopeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    isPassword: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    errorText: String? = null
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = HopeColors.TextPrimary,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(placeholder, color = HopeColors.TextMuted, fontSize = 14.sp)
            },
            leadingIcon = if (leadingIcon != null) {
                {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = HopeColors.TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else null,
            trailingIcon = if (isPassword) {
                {
                    Text(
                        text = if (passwordVisible) "Hide" else "Show",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HopeColors.Primary,
                        modifier = Modifier
                            .clickable { passwordVisible = !passwordVisible }
                            .padding(8.dp)
                    )
                }
            } else null,
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = HopeColors.Primary,
                unfocusedBorderColor = HopeColors.Border,
                errorBorderColor = HopeColors.Danger
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorText != null) {
            Text(
                text = errorText,
                color = HopeColors.Danger,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (bgColor, textColor) = when (status.lowercase()) {
        "accepted", "completed", "active" -> HopeColors.SuccessLight to HopeColors.Success
        "pending" -> HopeColors.WarningLight to HopeColors.Warning
        "declined" -> HopeColors.DangerLight to HopeColors.Danger
        else -> HopeColors.InfoLight to HopeColors.Info
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = status,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun MetricBox(
    count: String,
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    badgeColor: Color = HopeColors.PrimaryLight,
    iconColor: Color = HopeColors.Primary
) {
    HopeCard(
        modifier = modifier,
        padding = 20.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = count,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = HopeColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    fontSize = 13.sp,
                    color = HopeColors.TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(badgeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun HopeTopNav(
    onNavigate: (Screen) -> Unit,
    currentScreen: Screen
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 48.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Brand Logo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onNavigate(Screen.LANDING_LOGIN) }
            ) {
                Icon(
                    imageVector = HopeIcons.Logo,
                    contentDescription = "HopeFlow Logo",
                    tint = HopeColors.Primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "HOPE FLOW",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = HopeColors.Primary
                )
            }

            // Navigation Links
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                val links = listOf("Home", "About", "NGOs", "How It Works", "Contact")

                links.forEach { link ->
                    Text(
                        text = link,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (link == "Home") {
                            HopeColors.Primary
                        } else {
                            HopeColors.TextSecondary
                        },
                        modifier = Modifier.clickable {
                            when (link) {
                                "Home" -> onNavigate(Screen.LANDING_LOGIN)
                                "NGOs" -> onNavigate(Screen.LANDING_LOGIN)

                                // These pages do not have confirmed destinations yet.
                                "About", "How It Works", "Contact" -> Unit
                            }
                        }
                    )
                }
            }

            // Right Action Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onNavigate(Screen.LANDING_LOGIN) },
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HopeColors.Border)
                ) {
                    Text("Sign In", color = HopeColors.TextPrimary, fontWeight = FontWeight.Medium)
                }
                Button(
                    onClick = { onNavigate(Screen.DONOR_REGISTER) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = HopeColors.Primary)
                ) {
                    Text("Register", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun HopeSidebar(
    user: User?,
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(260.dp)
            .fillMaxHeight(),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // Brand Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    Icon(
                        imageVector = HopeIcons.Logo,
                        contentDescription = "Logo",
                        tint = HopeColors.Primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "HOPE FLOW",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = HopeColors.Primary
                    )
                }

                // User / Organization Profile Card
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(HopeColors.Background)
                        .padding(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(HopeColors.PrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (user?.name?.firstOrNull() ?: 'U').toString().uppercase(),
                            fontWeight = FontWeight.Bold,
                            color = HopeColors.Primary,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = user?.name ?: "User Account",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = HopeColors.TextPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = if (user?.userType == "NGO") "NGO Account" else (user?.email ?: "Donor"),
                            fontSize = 12.sp,
                            color = HopeColors.TextMuted,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Navigation Items
                if (user?.userType == "NGO") {
                    SidebarItem(
                        icon = HopeIcons.Home,
                        label = "Home",
                        selected = currentScreen == Screen.NGO_DASHBOARD,
                        onClick = { onNavigate(Screen.NGO_DASHBOARD) }
                    )
                    SidebarItem(
                        icon = HopeIcons.Plus,
                        label = "Add Post",
                        selected = currentScreen == Screen.NGO_ADD_POST,
                        onClick = { onNavigate(Screen.NGO_ADD_POST) }
                    )
                    SidebarItem(
                        icon = HopeIcons.Requests,
                        label = "Donation Requests",
                        selected = currentScreen == Screen.NGO_REQUESTS,
                        onClick = { onNavigate(Screen.NGO_REQUESTS) }
                    )
                    SidebarItem(
                        icon = HopeIcons.Donation,
                        label = "Donations Received",
                        selected = currentScreen == Screen.NGO_DONATIONS,
                        onClick = { onNavigate(Screen.NGO_DONATIONS) }
                    )
                    SidebarItem(
                        icon = HopeIcons.Profile,
                        label = "Profile",
                        selected = currentScreen == Screen.NGO_PROFILE,
                        onClick = { onNavigate(Screen.NGO_PROFILE) }
                    )
                } else {
                    SidebarItem(
                        icon = HopeIcons.Home,
                        label = "Home",
                        selected = currentScreen == Screen.DONOR_HOME,
                        onClick = { onNavigate(Screen.DONOR_HOME) }
                    )
                    SidebarItem(
                        icon = HopeIcons.Location,
                        label = "Nearby NGOs",
                        selected = currentScreen == Screen.NEARBY_NGOS,
                        onClick = { onNavigate(Screen.NEARBY_NGOS) }
                    )
                    SidebarItem(
                        icon = HopeIcons.Donation,
                        label = "My Donations",
                        selected = currentScreen == Screen.DONOR_DONATIONS,
                        onClick = { onNavigate(Screen.DONOR_DONATIONS) }
                    )
                    SidebarItem(
                        icon = HopeIcons.Requests,
                        label = "My Requests",
                        selected = currentScreen == Screen.DONOR_REQUESTS,
                        onClick = { onNavigate(Screen.DONOR_REQUESTS) }
                    )
                    SidebarItem(
                        icon = HopeIcons.Profile,
                        label = "Profile",
                        selected = currentScreen == Screen.DONOR_PROFILE,
                        onClick = { onNavigate(Screen.DONOR_PROFILE) }
                    )
                }
            }

            // Bottom Logout Button
            SidebarItem(
                icon = HopeIcons.Logout,
                label = "Logout",
                selected = false,
                textColor = HopeColors.Danger,
                iconColor = HopeColors.Danger,
                onClick = onLogout
            )
        }
    }
}

@Composable
fun SidebarItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    textColor: Color = HopeColors.TextPrimary,
    iconColor: Color = HopeColors.TextSecondary
) {
    val bg = if (selected) HopeColors.PrimaryLight else Color.Transparent
    val tColor = if (selected) HopeColors.Primary else textColor
    val iColor = if (selected) HopeColors.Primary else iconColor

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tColor
        )
    }
}
