package com.example.digitalhuman.agent

import android.content.Context
import org.json.JSONObject
import java.io.InputStreamReader

/**
 * RestaurantScenarioManager - Manages restaurant-specific scenarios and data
 */
class RestaurantScenarioManager(private val context: Context) {
    
    private val menuItems = mutableListOf<MenuItem>()
    private val chefInfo = ChefInfo(
        name = "主厨张三",
        specialty = "川菜/粤菜",
        experience = "15年",
        description = "拥有15年烹饪经验的资深厨师，擅长川菜和粤菜，曾获得多项烹饪大奖。"
    )
    
    private val bookingSlots = mutableListOf<BookingSlot>()
    
    init {
        loadMenuData()
        loadBookingSlots()
    }
    
    /**
     * Load menu data from assets
     */
    private fun loadMenuData() {
        // In production, load from JSON file in assets
        menuItems.addAll(
            listOf(
                MenuItem("宫保鸡丁", 38, "川菜", "经典川菜，鸡肉配花生米"),
                MenuItem("麻婆豆腐", 28, "川菜", "麻辣鲜香的经典豆腐菜"),
                MenuItem("虾饺", 45, "粤菜", "新鲜虾仁制作的传统点心"),
                MenuItem("烧鹅", 88, "粤菜", "脆皮烧鹅，口感鲜嫩"),
                MenuItem("鱼香肉丝", 35, "川菜", "酸甜辣口味的经典菜肴"),
                MenuItem("叉烧包", 25, "粤菜", "传统广式点心")
            )
        )
    }
    
    /**
     * Load available booking slots
     */
    private fun loadBookingSlots() {
        for (hour in 10..22) {
            bookingSlots.add(
                BookingSlot(
                    time = "$hour:00",
                    available = Math.random() > 0.3,
                    seats = if (Math.random() > 0.5) 4 else 2
                )
            )
        }
    }
    
    /**
     * Get recommended dishes based on user preference
     */
    fun getRecommendations(preference: String): List<MenuItem> {
        return menuItems.filter { item ->
            item.category.contains(preference) || 
            item.description.contains(preference)
        }.take(5)
    }
    
    /**
     * Get all menu items
     */
    fun getAllMenuItems(): List<MenuItem> = menuItems.toList()
    
    /**
     * Get chef information
     */
    fun getChefInfo(): ChefInfo = chefInfo
    
    /**
     * Check booking availability
     */
    fun getAvailableSlots(): List<BookingSlot> = bookingSlots.filter { it.available }
    
    /**
     * Make a booking
     */
    fun makeBooking(slot: BookingSlot, customerName: String): Boolean {
        slot.available = false
        // In production, save to database
        return true
    }
}

data class MenuItem(
    val name: String,
    val price: Int,
    val category: String,
    val description: String
)

data class ChefInfo(
    val name: String,
    val specialty: String,
    val experience: String,
    val description: String
)

data class BookingSlot(
    val time: String,
    var available: Boolean,
    val seats: Int
)
