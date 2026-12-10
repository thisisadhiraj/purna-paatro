package com.purnapatro.app.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.purnapatro.app.R
import com.purnapatro.app.ui.theme.PatroColors

/**
 * Persistent Top App Bar across all screens:
 * - Left: Circular App Icon (R.drawable.app_icon) with gold border
 * - Center/Left: Bold "पूर्ण पात्रो" title + "The Complete Hindu Calendar" subtitle
 * - Right: "अन्य सेवा" floating menu card button revealing ज्योतिष, बजार, समाचार, हाम्रो बारेमा
 */
@Composable
fun TopHeader(
    activeTab: BottomNavTab,
    onSelectTab: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.app_icon),
            contentDescription = "Purna Paatro Icon",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(PatroColors.CrimsonTop)
                .border(1.5.dp, PatroColors.SacredGold, CircleShape)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "पूर्ण पात्रो",
                color = PatroColors.WarmCream,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = "The Complete Hindu Calendar",
                color = PatroColors.SacredGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }

        Box {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PatroColors.SacredGold)
                    .clickable { menuExpanded = true }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "अन्य सेवा ▾",
                    color = PatroColors.AgedBronzeBottom,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier
                    .background(PatroColors.CardBronzeSolid)
                    .border(1.dp, PatroColors.SacredGold, RoundedCornerShape(12.dp))
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "✦ ज्योतिष (कुण्डली)",
                            color = if (activeTab == BottomNavTab.JYOTISH) PatroColors.SacredGold else PatroColors.WarmCream,
                            fontSize = 13.sp,
                            fontWeight = if (activeTab == BottomNavTab.JYOTISH) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onSelectTab(BottomNavTab.JYOTISH)
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "📈 बजार (विनिमय र सुनचाँदी)",
                            color = if (activeTab == BottomNavTab.BAJAR) PatroColors.SacredGold else PatroColors.WarmCream,
                            fontSize = 13.sp,
                            fontWeight = if (activeTab == BottomNavTab.BAJAR) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onSelectTab(BottomNavTab.BAJAR)
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "📰 समाचार (ताजा खबर)",
                            color = if (activeTab == BottomNavTab.SAMACHAR) PatroColors.SacredGold else PatroColors.WarmCream,
                            fontSize = 13.sp,
                            fontWeight = if (activeTab == BottomNavTab.SAMACHAR) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onSelectTab(BottomNavTab.SAMACHAR)
                    }
                )
                HorizontalDivider(color = PatroColors.GoldBorder, thickness = 0.6.dp)
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "ℹ हाम्रो बारेमा (About Us)",
                            color = PatroColors.SacredGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        showAboutDialog = true
                    }
                )
            }
        }
    }

    if (showAboutDialog) {
        Dialog(onDismissRequest = { showAboutDialog = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xEB241705))
                    .border(1.5.dp, PatroColors.SacredGold, RoundedCornerShape(24.dp))
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.owner_avatar),
                    contentDescription = "Dhiraj Adhikari - Infogiant Pvt. Ltd",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(160.dp)
                        .clip(CircleShape)
                        .background(PatroColors.CardBronzeSolid)
                        .border(2.5.dp, PatroColors.SacredGold, CircleShape)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Made with ❤️ by Dhiraj Adhikari for Infogiant Pvt. Ltd",
                    color = PatroColors.WarmCream,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x33E5B869))
                        .border(1.dp, PatroColors.SacredGold, CircleShape)
                        .clickable {
                            runCatching {
                                val mailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:airtellinfogiant@gmail.com"))
                                context.startActivity(mailIntent)
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = "email: airtellinfogiant@gmail.com",
                        color = PatroColors.SacredGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(onClick = { showAboutDialog = false }) {
                    Text(
                        text = "बन्द गर्नुहोस् (Close)",
                        color = Color(0xCCE5B869),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
