# GroceryShop — Android Application (Java & XML)

A complete Material Design 3 Grocery Shop Android application built in **Java** and **XML** for Mobile Application Development (MAD) coursework, fulfilling all Assignment 2 and Assignment 3 requirements.

## Features

### Assignment 2: Authentication & Core Dashboard
- **Splash Screen (`SplashActivity`)**: Branded launch screen with custom adaptive icon and automatic transition to Login.
- **Login (`LoginActivity`)**: Email/Username & password validation against SQLite (`alex@groceryshop.com` / `password123` preloaded for quick testing).
- **Registration (`RegisterActivity`)**: Full Name, Email, Password, and Confirm Password validation with duplicate check and local SQLite persistence.
- **Forgot & Reset Password (`ForgotPasswordActivity`, `ResetPasswordActivity`)**: Email verification and local SQLite password update.
- **Dashboard (`DashboardActivity`)**: Personalized greeting, real-time product search, hero banner, category `GridLayout`, featured & popular `RecyclerView`s, live cart badge, and profile access.
- **Profile (`ProfileActivity`)**: Displays user name and email, quick orders link, and logout confirmation.

### Assignment 3: Adapters, SQLite & Menus
- **Custom RecyclerView Adapters**: `ProductAdapter`, `CategoryAdapter`, `CartAdapter`, and `OrderAdapter`.
- **SQLite Persistence (`DatabaseHelper`)**: Persistent tables for `users`, `products` (18 preloaded items across 6 categories), `cart`, `favorites`, and `orders`.
- **Android Menus**:
  - **Options Menu** (`menu_options.xml`): Home, My Cart, My Profile, Settings, Logout.
  - **Context Menu** (`menu_cart_context.xml`): View Details, Edit Quantity, Delete Item (available on cart items and long-pressed product cards).
  - **Popup Menu** (`menu_product_popup.xml`): View Details, Add to Cart, Add/Remove Favorites on each product card.
- **Tab Navigation**: `TabLayout` + `ViewPager2` switching between **Home**, **Categories**, and **Favorites** fragments.
- **Navigation Drawer**: `DrawerLayout` + `NavigationView` with Home, All Products, Categories, My Cart, My Orders, Favorites, My Profile, Settings, and Logout.
- **Shopping Flow**: Product details with stock & quantity stepper, Shopping Cart with subtotal/delivery/grand total, Checkout with delivery address & payment selection, and Order History (`OrdersActivity`).
- **UI & Alternative Resources**: Emerald green & crisp white theme with Night Mode (`values-night/`), tablet (`values-sw600dp/`), and landscape (`values-land/`) resources.

## Project Structure

```
app/src/main/java/com/example/groceryshop/
├── activities/
│   ├── AllProductsActivity.java
│   ├── BaseMenuActivity.java
│   ├── CartActivity.java
│   ├── CheckoutActivity.java
│   ├── DashboardActivity.java
│   ├── ForgotPasswordActivity.java
│   ├── LoginActivity.java
│   ├── OrdersActivity.java
│   ├── ProductDetailActivity.java
│   ├── ProfileActivity.java
│   ├── RegisterActivity.java
│   ├── ResetPasswordActivity.java
│   ├── SettingsActivity.java
│   └── SplashActivity.java
├── adapters/
│   ├── CartAdapter.java
│   ├── CategoryAdapter.java
│   ├── DashboardPagerAdapter.java
│   ├── OrderAdapter.java
│   └── ProductAdapter.java
├── database/
│   └── DatabaseHelper.java
├── fragments/
│   ├── CategoriesFragment.java
│   ├── FavoritesFragment.java
│   └── HomeFragment.java
├── models/
│   ├── CartItem.java
│   ├── Category.java
│   ├── Order.java
│   ├── Product.java
│   └── User.java
└── utils/
    ├── ProductInteractionHelper.java
    ├── SessionManager.java
    └── ValidationUtils.java
```

## Demo Credentials
- **Email**: `alex@groceryshop.com`
- **Password**: `password123`
