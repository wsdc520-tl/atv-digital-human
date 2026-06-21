package com.example.digitalhuman.agent

import android.content.Context
import android.util.Log
import org.json.JSONObject
import java.io.InputStreamReader

/**
 * RestaurantScenarioManager - Manages restaurant-specific scenarios and data
 * Loads menu/chef/booking data from assets/restaurant_data.json
 */
class RestaurantScenarioManager(private val context: Context) {
    
    companion object {
        private const val TAG = "RestaurantScenario"
        private const val DATA_FILE = "restaurant_data.json"
        private const val DEFAULT_AVAILABILITY_RATE = 0.7
        private val SEAT_OPTIONS = intArrayOf(2, 4, 6, 8)
    }
    
    private val menuItems = mutableListOf<MenuItem>()
    private var chefInfo = ChefInfo("", "", "", "")
    private val bookingSlots = mutableListOf<BookingSlot>()
    private val bookings = mutableMapOf<String, String>() // slotTime -> customerName
    
    // Synchronized access for thread safety
    private val bookingLock = Any()
    
    init {
        loadFromAssets()
        if (menuItems.isEmpty()) {
            Log.w(TAG, "Failed to load from assets, using fallback data")
            loadFallbackData()
        }
        loadBookingSlots()
    }
    
    /**
     * Load all data from assets/restaurant_data.json
     */
    private fun loadFromAssets() {
        try {
            val inputStream = context.assets.open(DATA_FILE)
            val reader = InputStreamReader(inputStream, "UTF-8")
            val jsonStr = reader.readText()
            reader.close()
            
            val root = JSONObject(jsonStr)
            
            // Load menu items
            val menuArray = root.getJSONArray("menu_items")
            for (i in 0 until menuArray.length()) {
                val item = menuArray.getJSONObject(i)
                menuItems.add(MenuItem(
                    name = item.getString("name"),
                    price = item.getInt("price"),
                    category = item.getString("category"),
                    description = item.getString("description")
                ))
            }
            
            // Load chef info
            val chef = root.getJSONObject("chef")
            chefInfo = ChefInfo(
                name = chef.getString("name"),
                specialty = chef.getString("specialty"),
                experience = chef.getString("experience"),
                description = chef.getString("description")
            )
            
            Log.d(TAG, "Loaded ${menuItems.size} menu items from $DATA_FILE")
            
        } catch (e: Exception) {
            Log.e(TAG, "Error loading $DATA_FILE", e)
        }
    }
    
    /**
     * Fallback hardcoded data if JSON loading fails
     */
    private fun loadFallbackData() {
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
        chefInfo = ChefInfo(
            name = "主厨张三",
            specialty = "川菜/粤菜",
            experience = "15年",
            description = "拥有15年烹饪经验的资深厨师，擅长川菜和粤菜，曾获得多项烹饪大奖。"
        )
    }
    
    /**
     * Load available booking slots with deterministic availability
     * Uses time-based seed instead of Math.random() for reproducibility
     */
    private fun loadBookingSlots() {
        val config = loadBookingConfig()
        for (hour in config.openHour..config.closeHour) {
            // Deterministic: slots based on hour, not random
            // Peak hours (11-13, 17-20) have lower availability
            val isPeakHour = hour in 11..13 || hour in 17..20
            val available = !isPeakHour || (hour % 3 != 0) // ~70% off-peak, ~67% peak
            val seatIndex = hour % SEAT_OPTIONS.size
            bookingSlots.add(
                BookingSlot(
                    time = String.format("%02d:00", hour),
                    available = available,
                    seats = SEAT_OPTIONS[seatIndex]
                )
            )
        }
    }
    
    private data class BookingConfig(val openHour: Int, val closeHour: Int)
    
    private fun loadBookingConfig(): BookingConfig {
        return try {
            val inputStream = context.assets.open(DATA_FILE)
            val reader = InputStreamReader(inputStream, "UTF-8")
            val jsonStr = reader.readText()
            reader.close()
            val config = JSONObject(jsonStr).getJSONObject("booking_config")
            BookingConfig(
                openHour = config.getInt("open_hour"),
                closeHour = config.getInt("close_hour")
            )
        } catch (e: Exception) {
            Log.w(TAG, "Using default booking config", e)
            BookingConfig(openHour = 10, closeHour = 22)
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
    fun getAvailableSlots(): List<BookingSlot> = synchronized(bookingLock) {
        bookingSlots.filter { it.available }.toList()
    }
    
    /**
     * Make a booking - thread-safe with validation
     * @return true if booking succeeded, false if slot unavailable or already booked
     */
    fun makeBooking(slot: BookingSlot, customerName: String): Boolean = synchronized(bookingLock) {
        // Validate: slot must be available
        if (!slot.available) {
            Log.w(TAG, "Booking rejected: slot ${slot.time} is not available")
            return false
        }
        
        // Validate: customer name must not be empty
        if (customerName.isBlank()) {
            Log.w(TAG, "Booking rejected: customer name is empty")
            return false
        }
        
        // Validate: slot must exist in our list
        val targetSlot = bookingSlots.find { it.time == slot.time }
        if (targetSlot == null || !targetSlot.available) {
            Log.w(TAG, "Booking rejected: slot ${slot.time} not found or unavailable")
            return false
        }
        
        // Book the slot
        targetSlot.available = false
        bookings[slot.time] = customerName
        Log.d(TAG, "Booking confirmed: ${slot.time} for $customerName")
        return true
    }
    
    /**
     * Get all bookings (for admin/debug)
     */
    fun getAllBookings(): Map<String, String> = synchronized(bookingLock) {
        bookings.toMap()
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
