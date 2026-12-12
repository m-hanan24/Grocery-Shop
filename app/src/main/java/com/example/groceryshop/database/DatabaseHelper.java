package com.example.groceryshop.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.R;
import com.example.groceryshop.models.CartItem;
import com.example.groceryshop.models.Category;
import com.example.groceryshop.models.Order;
import com.example.groceryshop.models.Product;
import com.example.groceryshop.models.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "grocery_shop.db";
    public static final int DATABASE_VERSION = 1;

    // Users table
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "user_id";
    public static final String COL_USER_NAME = "name";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PASSWORD = "password";

    // Products table
    public static final String TABLE_PRODUCTS = "products";
    public static final String COL_PROD_ID = "product_id";
    public static final String COL_PROD_NAME = "name";
    public static final String COL_PROD_CATEGORY = "category";
    public static final String COL_PROD_PRICE = "price";
    public static final String COL_PROD_IMAGE = "image_res";
    public static final String COL_PROD_DESC = "description";
    public static final String COL_PROD_STOCK = "stock_quantity";
    public static final String COL_PROD_FEATURED = "is_featured";

    // Cart table
    public static final String TABLE_CART = "cart";
    public static final String COL_CART_ID = "cart_id";
    public static final String COL_CART_PROD_ID = "product_id";
    public static final String COL_CART_QTY = "quantity";
    public static final String COL_CART_USER_EMAIL = "user_email";

    // Favorites table
    public static final String TABLE_FAVORITES = "favorites";
    public static final String COL_FAV_ID = "fav_id";
    public static final String COL_FAV_PROD_ID = "product_id";
    public static final String COL_FAV_USER_EMAIL = "user_email";

    // Orders table
    public static final String TABLE_ORDERS = "orders";
    public static final String COL_ORDER_ID = "order_id";
    public static final String COL_ORDER_USER_EMAIL = "user_email";
    public static final String COL_ORDER_DATE = "order_date";
    public static final String COL_ORDER_TOTAL = "total_amount";
    public static final String COL_ORDER_ADDRESS = "delivery_address";
    public static final String COL_ORDER_PAYMENT = "payment_method";
    public static final String COL_ORDER_ITEMS = "items_summary";
    public static final String COL_ORDER_STATUS = "status";

    public static final double DELIVERY_FEE = 2.99;

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsers = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USER_NAME + " TEXT NOT NULL, "
                + COL_USER_EMAIL + " TEXT NOT NULL UNIQUE, "
                + COL_USER_PASSWORD + " TEXT NOT NULL)";

        String createProducts = "CREATE TABLE " + TABLE_PRODUCTS + " ("
                + COL_PROD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_PROD_NAME + " TEXT NOT NULL, "
                + COL_PROD_CATEGORY + " TEXT NOT NULL, "
                + COL_PROD_PRICE + " REAL NOT NULL, "
                + COL_PROD_IMAGE + " TEXT NOT NULL, "
                + COL_PROD_DESC + " TEXT NOT NULL, "
                + COL_PROD_STOCK + " INTEGER NOT NULL, "
                + COL_PROD_FEATURED + " INTEGER NOT NULL DEFAULT 0)";

        String createCart = "CREATE TABLE " + TABLE_CART + " ("
                + COL_CART_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_CART_PROD_ID + " INTEGER NOT NULL, "
                + COL_CART_QTY + " INTEGER NOT NULL, "
                + COL_CART_USER_EMAIL + " TEXT NOT NULL)";

        String createFavorites = "CREATE TABLE " + TABLE_FAVORITES + " ("
                + COL_FAV_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_FAV_PROD_ID + " INTEGER NOT NULL, "
                + COL_FAV_USER_EMAIL + " TEXT NOT NULL)";

        String createOrders = "CREATE TABLE " + TABLE_ORDERS + " ("
                + COL_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ORDER_USER_EMAIL + " TEXT NOT NULL, "
                + COL_ORDER_DATE + " TEXT NOT NULL, "
                + COL_ORDER_TOTAL + " REAL NOT NULL, "
                + COL_ORDER_ADDRESS + " TEXT NOT NULL, "
                + COL_ORDER_PAYMENT + " TEXT NOT NULL, "
                + COL_ORDER_ITEMS + " TEXT NOT NULL, "
                + COL_ORDER_STATUS + " TEXT NOT NULL)";

        db.execSQL(createUsers);
        db.execSQL(createProducts);
        db.execSQL(createCart);
        db.execSQL(createFavorites);
        db.execSQL(createOrders);

        seedDemoUser(db);
        seedSampleProducts(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void seedDemoUser(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, "Alex Shopper");
        values.put(COL_USER_EMAIL, "alex@groceryshop.com");
        values.put(COL_USER_PASSWORD, "password123");
        db.insert(TABLE_USERS, null, values);
    }

    private void seedSampleProducts(SQLiteDatabase db) {
        // Fruits
        insertProductInternal(db, "Honeycrisp Apples", "Fruits", 3.99, "ic_prod_apple",
                "Crisp, juicy organic Honeycrisp apples picked fresh from local orchards (1 lb).", 30, 1);
        insertProductInternal(db, "Organic Bananas", "Fruits", 1.79, "ic_prod_banana",
                "Sweet, potassium-rich Cavendish bananas ideal for smoothies and snacks (bunch).", 45, 1);
        insertProductInternal(db, "Fresh Strawberries", "Fruits", 4.49, "ic_prod_strawberry",
                "Sun-ripened red strawberries packed with natural sweetness and vitamin C (16 oz).", 22, 0);

        // Vegetables
        insertProductInternal(db, "Hass Avocados", "Vegetables", 4.99, "ic_prod_avocado",
                "Creamy, ripe Hass avocados perfect for toast, salads, and guacamole (pack of 3).", 28, 1);
        insertProductInternal(db, "Organic Broccoli", "Vegetables", 2.49, "ic_prod_broccoli",
                "Tender green broccoli crowns harvested daily for crisp steaming or roasting.", 35, 0);
        insertProductInternal(db, "Sweet Baby Carrots", "Vegetables", 2.19, "ic_prod_carrot",
                "Crunchy, peeled organic baby carrots ready for healthy snacking (1 lb bag).", 40, 0);

        // Dairy Products
        insertProductInternal(db, "Whole Organic Milk", "Dairy Products", 4.29, "ic_prod_milk",
                "Rich, pasture-raised grade-A organic whole milk fortified with vitamin D (1 gal).", 25, 1);
        insertProductInternal(db, "Aged Cheddar Cheese", "Dairy Products", 5.49, "ic_prod_cheese",
                "Sharp, creamy aged farmhouse cheddar block aged 12 months (8 oz).", 18, 0);
        insertProductInternal(db, "Greek Vanilla Yogurt", "Dairy Products", 3.79, "ic_prod_yogurt",
                "Thick, protein-packed strained Greek yogurt infused with real Madagascar vanilla.", 30, 0);

        // Beverages
        insertProductInternal(db, "Fresh Orange Juice", "Beverages", 4.59, "ic_prod_orange_juice",
                "100% pure cold-pressed Valencia orange juice with no added sugar (52 fl oz).", 20, 1);
        insertProductInternal(db, "Matcha Green Tea", "Beverages", 3.49, "ic_prod_green_tea",
                "Refreshing antioxidant-rich brewed green tea lightly sweetened with honey.", 26, 0);
        insertProductInternal(db, "Artisan Cold Brew", "Beverages", 4.89, "ic_prod_coffee",
                "Smooth, slow-steeped dark roast Arabica cold brew coffee ready to pour.", 24, 0);

        // Snacks
        insertProductInternal(db, "Roasted Almonds", "Snacks", 6.29, "ic_prod_almonds",
                "Lightly salted California almonds dry-roasted for maximum crunch (10 oz).", 32, 0);
        insertProductInternal(db, "Sea Salt Kettle Chips", "Snacks", 3.29, "ic_prod_chips",
                "Thick-cut golden potatoes kettle-cooked in avocado oil with flaky sea salt.", 38, 1);
        insertProductInternal(db, "70% Dark Chocolate", "Snacks", 3.99, "ic_prod_chocolate",
                "Fair-trade single-origin 70% cacao dark chocolate bar with velvety finish.", 27, 0);

        // Bakery
        insertProductInternal(db, "Artisan Sourdough Loaf", "Bakery", 4.79, "ic_prod_bread",
                "Crusty stone-baked sourdough bread fermented 24 hours for complex flavor.", 16, 1);
        insertProductInternal(db, "Butter Croissants", "Bakery", 5.29, "ic_prod_croissant",
                "Flaky golden French-style croissants layered with real cultured butter (4-pack).", 14, 0);
        insertProductInternal(db, "Blueberry Muffins", "Bakery", 4.49, "ic_prod_muffin",
                "Moist bakery muffins bursting with wild blueberries and streusel topping (4-pack).", 19, 0);
    }

    private void insertProductInternal(SQLiteDatabase db, String name, String category, double price,
                                       String imageKey, String description, int stock, int featured) {
        ContentValues values = new ContentValues();
        values.put(COL_PROD_NAME, name);
        values.put(COL_PROD_CATEGORY, category);
        values.put(COL_PROD_PRICE, price);
        values.put(COL_PROD_IMAGE, imageKey);
        values.put(COL_PROD_DESC, description);
        values.put(COL_PROD_STOCK, stock);
        values.put(COL_PROD_FEATURED, featured);
        db.insert(TABLE_PRODUCTS, null, values);
    }

    // ==================== USER OPERATIONS ====================

    public boolean registerUser(String name, String email, String password) {
        if (emailExists(email)) {
            return false;
        }
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, name.trim());
        values.put(COL_USER_EMAIL, email.trim().toLowerCase(Locale.US));
        values.put(COL_USER_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public User loginUser(String emailOrUsername, String password) {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USERS
                + " WHERE (LOWER(" + COL_USER_EMAIL + ") = LOWER(?) OR LOWER(" + COL_USER_NAME + ") = LOWER(?))"
                + " AND " + COL_USER_PASSWORD + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{emailOrUsername.trim(), emailOrUsername.trim(), password});
        try {
            if (cursor.moveToFirst()) {
                return cursorToUser(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_USER_ID + " FROM " + TABLE_USERS + " WHERE LOWER(" + COL_USER_EMAIL + ") = LOWER(?)",
                new String[]{email.trim()}
        );
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    public User getUserByEmail(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE LOWER(" + COL_USER_EMAIL + ") = LOWER(?)",
                new String[]{email.trim()}
        );
        try {
            if (cursor.moveToFirst()) {
                return cursorToUser(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_PASSWORD, newPassword);
        int rows = db.update(
                TABLE_USERS,
                values,
                "LOWER(" + COL_USER_EMAIL + ") = LOWER(?)",
                new String[]{email.trim()}
        );
        return rows > 0;
    }

    private User cursorToUser(Cursor cursor) {
        return new User(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD))
        );
    }

    // ==================== PRODUCT OPERATIONS ====================

    public List<Product> getAllProducts(String userEmail) {
        return queryProducts(
                "SELECT * FROM " + TABLE_PRODUCTS + " ORDER BY " + COL_PROD_ID + " ASC",
                null,
                userEmail
        );
    }

    public List<Product> getFeaturedProducts(String userEmail) {
        return queryProducts(
                "SELECT * FROM " + TABLE_PRODUCTS + " WHERE " + COL_PROD_FEATURED + " = 1 ORDER BY " + COL_PROD_ID + " ASC",
                null,
                userEmail
        );
    }

    public List<Product> getProductsByCategory(String category, String userEmail) {
        if (category == null || category.equalsIgnoreCase("All")) {
            return getAllProducts(userEmail);
        }
        return queryProducts(
                "SELECT * FROM " + TABLE_PRODUCTS + " WHERE " + COL_PROD_CATEGORY + " = ? ORDER BY " + COL_PROD_ID + " ASC",
                new String[]{category},
                userEmail
        );
    }

    public List<Product> searchProducts(String query, String userEmail) {
        if (query == null || query.trim().isEmpty()) {
            return getAllProducts(userEmail);
        }
        String pattern = "%" + query.trim() + "%";
        return queryProducts(
                "SELECT * FROM " + TABLE_PRODUCTS + " WHERE " + COL_PROD_NAME + " LIKE ? OR " + COL_PROD_CATEGORY + " LIKE ?",
                new String[]{pattern, pattern},
                userEmail
        );
    }

    public List<Product> searchProductsInCategory(String query, String category, String userEmail) {
        boolean hasQuery = query != null && !query.trim().isEmpty();
        boolean hasCategory = category != null && !category.equalsIgnoreCase("All");
        if (!hasQuery && !hasCategory) {
            return getAllProducts(userEmail);
        }
        if (!hasQuery) {
            return getProductsByCategory(category, userEmail);
        }
        if (!hasCategory) {
            return searchProducts(query, userEmail);
        }
        String pattern = "%" + query.trim() + "%";
        return queryProducts(
                "SELECT * FROM " + TABLE_PRODUCTS + " WHERE " + COL_PROD_CATEGORY + " = ? AND " + COL_PROD_NAME + " LIKE ?",
                new String[]{category, pattern},
                userEmail
        );
    }

    public Product getProductById(int productId, String userEmail) {
        List<Product> list = queryProducts(
                "SELECT * FROM " + TABLE_PRODUCTS + " WHERE " + COL_PROD_ID + " = ?",
                new String[]{String.valueOf(productId)},
                userEmail
        );
        return list.isEmpty() ? null : list.get(0);
    }

    private List<Product> queryProducts(String sql, String[] args, String userEmail) {
        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(sql, args);
        try {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PROD_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_PROD_NAME));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(COL_PROD_CATEGORY));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PROD_PRICE));
                String imageKey = cursor.getString(cursor.getColumnIndexOrThrow(COL_PROD_IMAGE));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(COL_PROD_DESC));
                int stock = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PROD_STOCK));
                boolean featured = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PROD_FEATURED)) == 1;
                boolean favorite = isFavorite(id, userEmail);

                products.add(new Product(
                        id, name, category, price, resolveProductDrawable(imageKey),
                        desc, stock, featured, favorite
                ));
            }
        } finally {
            cursor.close();
        }
        return products;
    }

    public List<Category> getCategoriesWithCounts(boolean includeAllOption) {
        List<Category> categories = new ArrayList<>();
        if (includeAllOption) {
            categories.add(new Category("All", R.drawable.ic_storefront, getTotalProductCount(), R.color.green_soft));
        }
        categories.add(new Category("Fruits", R.drawable.ic_prod_apple, getCategoryCount("Fruits"), R.color.cat_fruits_bg));
        categories.add(new Category("Vegetables", R.drawable.ic_prod_avocado, getCategoryCount("Vegetables"), R.color.cat_vegetables_bg));
        categories.add(new Category("Dairy Products", R.drawable.ic_prod_milk, getCategoryCount("Dairy Products"), R.color.cat_dairy_bg));
        categories.add(new Category("Beverages", R.drawable.ic_prod_orange_juice, getCategoryCount("Beverages"), R.color.cat_beverages_bg));
        categories.add(new Category("Snacks", R.drawable.ic_prod_chips, getCategoryCount("Snacks"), R.color.cat_snacks_bg));
        categories.add(new Category("Bakery", R.drawable.ic_prod_croissant, getCategoryCount("Bakery"), R.color.cat_bakery_bg));
        return categories;
    }

    private int getTotalProductCount() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PRODUCTS, null);
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }

    private int getCategoryCount(String category) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_PRODUCTS + " WHERE " + COL_PROD_CATEGORY + " = ?",
                new String[]{category}
        );
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }

    // ==================== FAVORITES OPERATIONS ====================

    public boolean isFavorite(int productId, String userEmail) {
        if (userEmail == null) return false;
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_FAV_ID + " FROM " + TABLE_FAVORITES
                        + " WHERE " + COL_FAV_PROD_ID + " = ? AND LOWER(" + COL_FAV_USER_EMAIL + ") = LOWER(?)",
                new String[]{String.valueOf(productId), userEmail}
        );
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    public boolean toggleFavorite(int productId, String userEmail) {
        boolean currentlyFav = isFavorite(productId, userEmail);
        setFavorite(productId, userEmail, !currentlyFav);
        return !currentlyFav;
    }

    public void setFavorite(int productId, String userEmail, boolean favorite) {
        if (userEmail == null) return;
        SQLiteDatabase db = getWritableDatabase();
        if (favorite) {
            if (!isFavorite(productId, userEmail)) {
                ContentValues values = new ContentValues();
                values.put(COL_FAV_PROD_ID, productId);
                values.put(COL_FAV_USER_EMAIL, userEmail.toLowerCase(Locale.US));
                db.insert(TABLE_FAVORITES, null, values);
            }
        } else {
            db.delete(
                    TABLE_FAVORITES,
                    COL_FAV_PROD_ID + " = ? AND LOWER(" + COL_FAV_USER_EMAIL + ") = LOWER(?)",
                    new String[]{String.valueOf(productId), userEmail}
            );
        }
    }

    public List<Product> getFavoriteProducts(String userEmail) {
        if (userEmail == null) return new ArrayList<>();
        String sql = "SELECT p.* FROM " + TABLE_PRODUCTS + " p INNER JOIN " + TABLE_FAVORITES + " f "
                + "ON p." + COL_PROD_ID + " = f." + COL_FAV_PROD_ID
                + " WHERE LOWER(f." + COL_FAV_USER_EMAIL + ") = LOWER(?)"
                + " ORDER BY f." + COL_FAV_ID + " DESC";
        return queryProducts(sql, new String[]{userEmail}, userEmail);
    }

    // ==================== CART OPERATIONS ====================

    public void addToCart(int productId, int quantityToAdd, String userEmail) {
        if (userEmail == null || quantityToAdd <= 0) return;
        SQLiteDatabase db = getWritableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_CART_ID + ", " + COL_CART_QTY + " FROM " + TABLE_CART
                        + " WHERE " + COL_CART_PROD_ID + " = ? AND LOWER(" + COL_CART_USER_EMAIL + ") = LOWER(?)",
                new String[]{String.valueOf(productId), userEmail}
        );
        try {
            if (cursor.moveToFirst()) {
                int cartId = cursor.getInt(0);
                int currentQty = cursor.getInt(1);
                ContentValues values = new ContentValues();
                values.put(COL_CART_QTY, currentQty + quantityToAdd);
                db.update(TABLE_CART, values, COL_CART_ID + " = ?", new String[]{String.valueOf(cartId)});
            } else {
                ContentValues values = new ContentValues();
                values.put(COL_CART_PROD_ID, productId);
                values.put(COL_CART_QTY, quantityToAdd);
                values.put(COL_CART_USER_EMAIL, userEmail.toLowerCase(Locale.US));
                db.insert(TABLE_CART, null, values);
            }
        } finally {
            cursor.close();
        }
    }

    public List<CartItem> getCartItems(String userEmail) {
        List<CartItem> items = new ArrayList<>();
        if (userEmail == null) return items;
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_CART + " WHERE LOWER(" + COL_CART_USER_EMAIL + ") = LOWER(?)"
                        + " ORDER BY " + COL_CART_ID + " DESC",
                new String[]{userEmail}
        );
        try {
            while (cursor.moveToNext()) {
                int cartId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CART_ID));
                int productId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CART_PROD_ID));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CART_QTY));
                Product product = getProductById(productId, userEmail);
                if (product != null) {
                    items.add(new CartItem(cartId, productId, quantity, product));
                }
            }
        } finally {
            cursor.close();
        }
        return items;
    }

    public int getCartItemCount(String userEmail) {
        if (userEmail == null) return 0;
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(" + COL_CART_QTY + "), 0) FROM " + TABLE_CART
                        + " WHERE LOWER(" + COL_CART_USER_EMAIL + ") = LOWER(?)",
                new String[]{userEmail}
        );
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }

    public void updateCartQuantity(int cartId, int newQuantity) {
        SQLiteDatabase db = getWritableDatabase();
        if (newQuantity <= 0) {
            removeFromCart(cartId);
            return;
        }
        ContentValues values = new ContentValues();
        values.put(COL_CART_QTY, newQuantity);
        db.update(TABLE_CART, values, COL_CART_ID + " = ?", new String[]{String.valueOf(cartId)});
    }

    public void removeFromCart(int cartId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_CART, COL_CART_ID + " = ?", new String[]{String.valueOf(cartId)});
    }

    public void clearCart(String userEmail) {
        if (userEmail == null) return;
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_CART, "LOWER(" + COL_CART_USER_EMAIL + ") = LOWER(?)", new String[]{userEmail});
    }

    public double getCartSubtotal(String userEmail) {
        double subtotal = 0.0;
        for (CartItem item : getCartItems(userEmail)) {
            subtotal += item.getLineTotal();
        }
        return subtotal;
    }

    // ==================== ORDER OPERATIONS ====================

    public long placeOrder(String userEmail, String deliveryAddress, String paymentMethod) {
        List<CartItem> cartItems = getCartItems(userEmail);
        if (cartItems.isEmpty()) {
            return -1;
        }
        StringBuilder summary = new StringBuilder();
        double subtotal = 0.0;
        for (int i = 0; i < cartItems.size(); i++) {
            CartItem item = cartItems.get(i);
            subtotal += item.getLineTotal();
            if (i > 0) {
                summary.append(", ");
            }
            summary.append(item.getQuantity()).append("x ").append(item.getProduct().getName());
        }
        double grandTotal = subtotal + DELIVERY_FEE;
        String dateStr = new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.US).format(new Date());

        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(COL_ORDER_USER_EMAIL, userEmail.toLowerCase(Locale.US));
            values.put(COL_ORDER_DATE, dateStr);
            values.put(COL_ORDER_TOTAL, grandTotal);
            values.put(COL_ORDER_ADDRESS, deliveryAddress.trim());
            values.put(COL_ORDER_PAYMENT, paymentMethod);
            values.put(COL_ORDER_ITEMS, summary.toString());
            values.put(COL_ORDER_STATUS, "Confirmed");

            long orderId = db.insert(TABLE_ORDERS, null, values);
            if (orderId != -1) {
                db.delete(TABLE_CART, "LOWER(" + COL_CART_USER_EMAIL + ") = LOWER(?)", new String[]{userEmail});
                db.setTransactionSuccessful();
            }
            return orderId;
        } finally {
            db.endTransaction();
        }
    }

    public List<Order> getOrdersForUser(String userEmail) {
        List<Order> orders = new ArrayList<>();
        if (userEmail == null) return orders;
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_ORDERS + " WHERE LOWER(" + COL_ORDER_USER_EMAIL + ") = LOWER(?)"
                        + " ORDER BY " + COL_ORDER_ID + " DESC",
                new String[]{userEmail}
        );
        try {
            while (cursor.moveToNext()) {
                orders.add(new Order(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ORDER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_USER_EMAIL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_DATE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_ORDER_TOTAL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_ADDRESS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_PAYMENT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_ITEMS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER_STATUS))
                ));
            }
        } finally {
            cursor.close();
        }
        return orders;
    }

    private int resolveProductDrawable(String imageKey) {
        if (imageKey == null) return R.drawable.ic_prod_apple;
        switch (imageKey) {
            case "ic_prod_apple":
                return R.drawable.ic_prod_apple;
            case "ic_prod_banana":
                return R.drawable.ic_prod_banana;
            case "ic_prod_strawberry":
                return R.drawable.ic_prod_strawberry;
            case "ic_prod_avocado":
                return R.drawable.ic_prod_avocado;
            case "ic_prod_broccoli":
                return R.drawable.ic_prod_broccoli;
            case "ic_prod_carrot":
                return R.drawable.ic_prod_carrot;
            case "ic_prod_milk":
                return R.drawable.ic_prod_milk;
            case "ic_prod_cheese":
                return R.drawable.ic_prod_cheese;
            case "ic_prod_yogurt":
                return R.drawable.ic_prod_yogurt;
            case "ic_prod_orange_juice":
                return R.drawable.ic_prod_orange_juice;
            case "ic_prod_green_tea":
                return R.drawable.ic_prod_green_tea;
            case "ic_prod_coffee":
                return R.drawable.ic_prod_coffee;
            case "ic_prod_almonds":
                return R.drawable.ic_prod_almonds;
            case "ic_prod_chips":
                return R.drawable.ic_prod_chips;
            case "ic_prod_chocolate":
                return R.drawable.ic_prod_chocolate;
            case "ic_prod_bread":
                return R.drawable.ic_prod_bread;
            case "ic_prod_croissant":
                return R.drawable.ic_prod_croissant;
            case "ic_prod_muffin":
                return R.drawable.ic_prod_muffin;
            default:
                return R.drawable.ic_prod_apple;
        }
    }
}
