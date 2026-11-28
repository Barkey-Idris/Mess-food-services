package com.messq.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFFE8590C),
                    secondary = Color(0xFF2B8A3E),
                    tertiary = Color(0xFF1C7ED6)
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MessQApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessQApp(vm: MessViewModel = viewModel()) {
    var tab by remember { mutableIntStateOf(0) }
    var showCart by remember { mutableStateOf(false) }
    val tabs = remember {
        listOf(
            "Home" to Icons.Default.Home,
            "Menu" to Icons.Default.Restaurant,
            "Slots" to Icons.Default.Schedule,
            "Orders" to Icons.Default.ConfirmationNumber
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MessQ", fontWeight = FontWeight.Bold) },
                actions = {
                    BadgedBox(
                        badge = {
                            if (vm.cartCount > 0) {
                                Badge { Text("${vm.cartCount}") }
                            }
                        }
                    ) {
                        IconButton(onClick = { showCart = true }) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { i, (label, icon) ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { pad ->
        val modifier = Modifier.padding(pad)
        when (tab) {
            0 -> HomeScreen(vm, modifier = modifier, goTo = { tab = it })
            1 -> MenuScreen(vm, modifier = modifier)
            2 -> SlotScreen(vm, modifier = modifier)
            else -> OrdersScreen(vm, modifier = modifier)
        }
    }

    if (showCart) {
        CartSheet(
            vm = vm,
            onDismiss = { showCart = false },
            onPlaced = {
                showCart = false
                tab = 3
            }
        )
    }
}
