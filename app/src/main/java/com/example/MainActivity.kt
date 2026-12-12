package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppRole
import com.example.ui.screens.CustomerScreen
import com.example.ui.screens.OperatorScreen
import com.example.ui.screens.VendorScreen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SaffronAccent
import com.example.ui.theme.SaffronSoft
import com.example.ui.theme.SheharMartTheme
import com.example.viewmodel.MarketplaceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MarketplaceViewModel = viewModel()
            SheharMartApp(viewModel = viewModel)
        }
    }
}

@Composable
fun SheharMartApp(viewModel: MarketplaceViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Support system back navigation from secondary roles back to Customer storefront
    if (uiState.role != AppRole.CUSTOMER) {
        BackHandler {
            viewModel.setRole(AppRole.CUSTOMER)
        }
    }

    SheharMartTheme(
        darkTheme = uiState.isLateNight && uiState.role == AppRole.CUSTOMER,
        primaryBrandColor = uiState.activeTheme.primaryColor,
        secondaryBrandColor = uiState.activeTheme.secondaryColor,
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    shadowElevation = 2.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                uiState.activeTheme.headerStart,
                                                uiState.activeTheme.headerEnd,
                                            ),
                                        ),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = uiState.brandConfig.appName.take(1).uppercase(),
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = uiState.brandConfig.appName,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(99.dp),
                                        color = SaffronSoft,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Bolt,
                                                contentDescription = null,
                                                tint = SaffronAccent,
                                                modifier = Modifier.size(11.dp),
                                            )
                                            Text(
                                                text = "₹0 Stock",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SaffronAccent,
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${uiState.brandConfig.cityName} · Ek App, Poora Shehar",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldSoft,
                            modifier = Modifier
                                .testTag("header_revenue_pill")
                                .clickable { viewModel.setRole(AppRole.OPERATOR) },
                        ) {
                            Text(
                                text = "₹${uiState.revenueSummary.todayOperatorRevenue}",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = EmeraldSuccess,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    NavigationBarItem(
                        selected = uiState.role == AppRole.CUSTOMER,
                        onClick = { viewModel.setRole(AppRole.CUSTOMER) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (uiState.cartItemCount > 0) {
                                        Badge { Text("${uiState.cartItemCount}") }
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingBag,
                                    contentDescription = stringResource(R.string.nav_customer),
                                )
                            }
                        },
                        label = { Text(stringResource(R.string.nav_customer)) },
                        modifier = Modifier.testTag("nav_customer_tab"),
                    )

                    NavigationBarItem(
                        selected = uiState.role == AppRole.VENDOR,
                        onClick = { viewModel.setRole(AppRole.VENDOR) },
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Store,
                                contentDescription = stringResource(R.string.nav_vendor),
                            )
                        },
                        label = { Text(stringResource(R.string.nav_vendor)) },
                        modifier = Modifier.testTag("nav_vendor_tab"),
                    )

                    NavigationBarItem(
                        selected = uiState.role == AppRole.OPERATOR,
                        onClick = { viewModel.setRole(AppRole.OPERATOR) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (uiState.pendingOperatorActions > 0) {
                                        Badge { Text("${uiState.pendingOperatorActions}") }
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Analytics,
                                    contentDescription = stringResource(R.string.nav_operator),
                                )
                            }
                        },
                        label = { Text(stringResource(R.string.nav_operator)) },
                        modifier = Modifier.testTag("nav_operator_tab"),
                    )
                }
            },
        ) { innerPadding ->
            val contentModifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)

            when (uiState.role) {
                AppRole.CUSTOMER -> CustomerScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                    modifier = contentModifier,
                )
                AppRole.VENDOR -> VendorScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                    modifier = contentModifier,
                )
                AppRole.OPERATOR -> OperatorScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                    modifier = contentModifier,
                )
            }
        }
    }
}
