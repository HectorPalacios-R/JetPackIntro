package com.example.jetpackintro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.jetpackintro.ui.theme.JetPackIntroTheme
import kotlinx.coroutines.delay

data class MenuItem(val name: String, val price: Double)

val BURGER_MENU = listOf(
    MenuItem("Classic Beef", 8.99),
    MenuItem("Crispy Chicken", 7.99),
    MenuItem("Veggie Cardboard", 5.00)
)

val TOPPING_MENU = listOf(
    MenuItem("Bacon", 1.50),
    MenuItem("Cheese", 1.00),
    MenuItem("Lettuce", 0.50),
    MenuItem("Tomato", 0.50),
    MenuItem("Onion", 0.50)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JetPackIntroTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BurgerOrderApp()
                }
            }
        }
    }
}

@Composable
fun BurgerOrderApp() {
    // Nav controller between the screens
    val navController = rememberNavController()

    // "remember" keeps the data while moving between the screens
    var customerName by remember { mutableStateOf("") }
    var selectedBurger by remember { mutableStateOf("") }

    // A Set is used here because a user can pick multiple toppings
    // but can't pick the same topping twice
    var selectedToppings by remember { mutableStateOf(setOf<String>()) }

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashScreen(navController)
        }
        composable("welcome") {
            Welcome(navController)
        }
        composable("order") {
            // Calls the OrderScreen
            OrderScreen(
                // Passes the data and functions it will need
                customerName = customerName,
                onNameChange = { customerName = it },
                selectedBurger = selectedBurger,
                onBurgerSelect = { selectedBurger = it },
                selectedToppings = selectedToppings,
                onToppingToggle = { topping ->
                    selectedToppings = if (selectedToppings.contains(topping)) {
                        selectedToppings - topping
                    } else {
                        selectedToppings + topping
                    }
                },
                onNavigateNext = { navController.navigate("view_order") }
            )
        }
        composable("view_order") {
            // Calls the ViewOrderScreen
            ViewOrderScreen(
                customerName = customerName,
                selectedBurger = selectedBurger,
                selectedToppings = selectedToppings,
                onStartOver = {
                    // Clears the data to start over
                    customerName = ""
                    selectedBurger = ""
                    selectedToppings = emptySet()
                    navController.navigate("welcome") {
                        // Clears the navigation history so the user can't
                        // press "back" to see the old order
                        popUpTo(0)
                    }
                }
            )
        }
    }
}

// Splash Screen
@Composable
fun SplashScreen(navController: NavController) {
    // Runs once when the screen appears
    LaunchedEffect(key1 = true) {
        delay(2000L)
        navController.navigate("welcome") {
            popUpTo("splash") {
                inclusive = true
            }
        }
    }
    // The UI of the splash screen
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Burger Up",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// Welcome Screen
@Composable
fun Welcome(navController: NavController) {
    // Column arranges items vertically (top to bottom)
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome to Burger Up",
            fontSize = 24.sp
        )
        // Spacer adds empty space here
        Spacer(modifier = Modifier.height(32.dp))
        // Button that takes the user to the order screen
        Button(onClick = { navController.navigate("order") }) {
            Text(text = "Start Your Order")
        }
    }
}

// Order Screen
@Composable
fun OrderScreen(
    customerName: String,
    onNameChange: (String) -> Unit,
    selectedBurger: String,
    onBurgerSelect: (String) -> Unit,
    selectedToppings: Set<String>,
    onToppingToggle: (String) -> Unit,
    onNavigateNext: () -> Unit
) {
    Column(
        // Padding around edges so text doesn't touch the sides,
        // and scrolling in case the content is taller than the screen
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // The title of the screen
        Text(
            text = "Build your Burger",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(24.dp))
        // A text input field with an outline
        OutlinedTextField(
            value = customerName,
            onValueChange = onNameChange,
            label = { Text("Enter your Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Choose your burger:", fontSize = 18.sp)
        Spacer(modifier = Modifier.height(16.dp))
        // A loop that creates a button for each burger in the list
        BURGER_MENU.forEach { burgerItem ->
            Button(
                onClick = { onBurgerSelect(burgerItem.name) },
                colors = ButtonDefaults.buttonColors(
                    // Checks if this specific button is the one the user selected
                    containerColor = if (selectedBurger == burgerItem.name)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.secondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text(text = "${burgerItem.name} - R ${burgerItem.price}")
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Choose your toppings:", fontSize = 18.sp)
        Spacer(modifier = Modifier.height(8.dp))
        TOPPING_MENU.forEach { toppingItem ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    // Checks if this topping's name is currently in selectedToppings
                    checked = selectedToppings.contains(toppingItem.name),
                    onCheckedChange = { onToppingToggle(toppingItem.name) }
                )
                Text(text = "${toppingItem.name} + R${toppingItem.price}")
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onNavigateNext,
            enabled = customerName.isNotBlank() && selectedBurger.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "View Order Summary")
        }
    }
}

@Composable
fun ViewOrderScreen(
    customerName: String,
    selectedBurger: String,
    selectedToppings: Set<String>,
    onStartOver: () -> Unit
) {
    // Calculate the price
    val basePrice = BURGER_MENU.find { it.name == selectedBurger }?.price ?: 0.0
    val toppingPrice = selectedToppings.sumOf { toppingName ->
        TOPPING_MENU.find { it.name == toppingName }?.price ?: 0.0
    }
    // The final total
    val totalPrice = basePrice + toppingPrice

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Order Confirmed!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(text = "Order for: $customerName", fontSize = 20.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Item: $selectedBurger R$basePrice", fontSize = 20.sp)
        Spacer(modifier = Modifier.height(8.dp))
        // Prepares the toppings text by checking if the set is empty
        val toppingsDisplay = if (selectedToppings.isEmpty()) {
            "None"
        } else {
            selectedToppings.joinToString(", ")
        }
        // Displays the final toppings string
        Text(text = "Toppings: $toppingsDisplay", fontSize = 20.sp)
        Spacer(modifier = Modifier.height(32.dp))
        // Displays the calculated total price
        Text(
            text = "Total: R ${"%.2f".format(totalPrice)}",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(48.dp))
        // A button to clear everything and start over
        Button(onClick = onStartOver) {
            Text(text = "Start a New Order")
        }
    }
}