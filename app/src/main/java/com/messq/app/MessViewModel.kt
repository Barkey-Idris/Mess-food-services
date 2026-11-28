package com.messq.app

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

data class Dish(val id: Int, val name: String, val emoji: String, val price: Int, val veg: Boolean, val meal: String, val rating: Double)
data class Slot(val time: String, val capacity: Int, val booked: Int) { val left get() = capacity - booked }
enum class Status { PLACED, PREPARING, READY, COLLECTED }
data class Order(val token: Int, val lines: List<Pair<Dish, Int>>, val total: Int, val slot: String, val status: Status, val ahead: Int)

class MessViewModel : ViewModel() {
    val capacity = 120
    val meals = listOf("Breakfast", "Lunch", "Snacks", "Dinner")
    val dishes = listOf(
        Dish(1, "Poha & Chai", "🍲", 25, true, "Breakfast", 4.1), Dish(2, "Aloo Paratha", "🫓", 35, true, "Breakfast", 4.5),
        Dish(3, "Egg Omelette", "🍳", 30, false, "Breakfast", 4.0), Dish(4, "Rajma Chawal", "🍛", 60, true, "Lunch", 4.6),
        Dish(5, "Paneer Thali", "🥘", 80, true, "Lunch", 4.4), Dish(6, "Chicken Curry Meal", "🍗", 95, false, "Lunch", 4.3),
        Dish(7, "Samosa (2)", "🥟", 20, true, "Snacks", 4.7), Dish(8, "Veg Sandwich", "🥪", 40, true, "Snacks", 4.0),
        Dish(9, "Cold Coffee", "🥤", 35, true, "Snacks", 4.2), Dish(10, "Dal Tadka & Roti", "🍽️", 55, true, "Dinner", 4.3),
        Dish(11, "Egg Biryani", "🍚", 70, false, "Dinner", 4.5), Dish(12, "Kheer", "🍮", 25, true, "Dinner", 4.8)
    )
    var occupancy by mutableIntStateOf(62); private set
    var queue by mutableIntStateOf(8); private set
    var meal by mutableStateOf("Lunch")
    var vegOnly by mutableStateOf(false)
    var query by mutableStateOf("")
    val cart = mutableStateMapOf<Int, Int>()
    val slots = mutableStateListOf(
        Slot("12:30 PM", 30, 12), Slot("12:45 PM", 30, 28), Slot("1:00 PM", 30, 30),
        Slot("1:15 PM", 30, 9), Slot("1:30 PM", 30, 4), Slot("1:45 PM", 30, 0)
    )
    var mySlot by mutableStateOf<String?>(null)
    val orders = mutableStateListOf<Order>()
    val forecast = listOf("7" to 40, "8" to 85, "9" to 55, "12" to 70, "1" to 100, "2" to 60, "5" to 35, "8 " to 95, "9 " to 65)

    val waitMin get() = (queue * 1.5).toInt() + 1
    val crowdLevel get() = when { occupancy < capacity * 0.45 -> "Low" ; occupancy < capacity * 0.75 -> "Moderate"; else -> "Busy" }
    val cartCount get() = cart.values.sum()
    val cartTotal get() = cart.entries.sumOf { (id, q) -> (dishes.first { it.id == id }.price) * q }
    val visibleDishes get() = dishes.filter { it.meal == meal && (!vegOnly || it.veg) && it.name.contains(query, true) }
    private var nextToken = 101

    init {
        viewModelScope.launch {
            while (true) {
                delay(3000)
                occupancy = (occupancy + Random.nextInt(-8, 9)).coerceIn(10, capacity)
                queue = (queue + Random.nextInt(-3, 4)).coerceIn(0, 40)
            }
        }
    }

    fun add(d: Dish) { cart[d.id] = (cart[d.id] ?: 0) + 1 }
    fun remove(d: Dish) { val q = (cart[d.id] ?: 0) - 1; if (q <= 0) cart.remove(d.id) else cart[d.id] = q }

    fun bookSlot(time: String) {
        mySlot?.let { old -> val i = slots.indexOfFirst { it.time == old }; if (i >= 0) slots[i] = slots[i].copy(booked = slots[i].booked - 1) }
        val i = slots.indexOfFirst { it.time == time }
        if (i >= 0 && slots[i].left > 0) { slots[i] = slots[i].copy(booked = slots[i].booked + 1); mySlot = time }
    }
    fun cancelSlot() = mySlot?.let { old ->
        val i = slots.indexOfFirst { it.time == old }; slots[i] = slots[i].copy(booked = slots[i].booked - 1); mySlot = null
    }

    fun placeOrder() {
        if (cart.isEmpty()) return
        val lines = cart.map { (id, q) -> dishes.first { it.id == id } to q }
        val token = nextToken++
        orders.add(0, Order(token, lines, cartTotal, mySlot ?: "ASAP", Status.PLACED, queue))
        cart.clear()
        viewModelScope.launch {
            update(token) { it.copy(status = Status.PLACED) }
            delay(7000); update(token) { it.copy(status = Status.PREPARING, ahead = (it.ahead / 2)) }
            delay(9000); update(token) { it.copy(status = Status.READY, ahead = 0) }
        }
    }
    fun collect(token: Int) = update(token) { it.copy(status = Status.COLLECTED) }
    private fun update(token: Int, f: (Order) -> Order) {
        val i = orders.indexOfFirst { it.token == token }; if (i >= 0) orders[i] = f(orders[i])
    }
}
