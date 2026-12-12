package com.example.groceryshop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ApplicationProvider;

import com.example.R;
import com.example.groceryshop.activities.DashboardActivity;
import com.example.groceryshop.database.DatabaseHelper;
import com.example.groceryshop.models.CartItem;
import com.example.groceryshop.models.Order;
import com.example.groceryshop.models.Product;
import com.example.groceryshop.models.User;
import com.example.groceryshop.utils.ValidationUtils;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class GroceryShopRobolectricTest {

    private Context context;
    private DatabaseHelper dbHelper;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(DatabaseHelper.DATABASE_NAME);
        dbHelper = new DatabaseHelper(context);
    }

    @Test
    public void appNameAndPreloadedProductsExist() {
        assertEquals("GroceryShop", context.getString(R.string.app_name));
        List<Product> products = dbHelper.getAllProducts("alex@groceryshop.com");
        assertEquals(18, products.size());
        assertEquals(6, dbHelper.getCategoriesWithCounts(false).size());
    }

    @Test
    public void userRegistrationLoginAndPasswordResetWork() {
        assertTrue(dbHelper.registerUser("Jane Doe", "jane@example.com", "secret123"));
        assertFalse(dbHelper.registerUser("Jane Duplicate", "jane@example.com", "secret123"));

        User user = dbHelper.loginUser("jane@example.com", "secret123");
        assertNotNull(user);
        assertEquals("Jane Doe", user.getName());

        assertTrue(dbHelper.updatePassword("jane@example.com", "newpass456"));
        assertNotNull(dbHelper.loginUser("jane@example.com", "newpass456"));
    }

    @Test
    public void cartFavoritesAndCheckoutPersistInSqlite() {
        String email = "alex@groceryshop.com";
        List<Product> fruits = dbHelper.getProductsByCategory("Fruits", email);
        assertEquals(3, fruits.size());

        Product apple = fruits.get(0);
        dbHelper.addToCart(apple.getId(), 2, email);
        List<CartItem> cart = dbHelper.getCartItems(email);
        assertEquals(1, cart.size());
        assertEquals(2, dbHelper.getCartItemCount(email));
        assertEquals(apple.getPrice() * 2, dbHelper.getCartSubtotal(email), 0.01);

        assertTrue(dbHelper.toggleFavorite(apple.getId(), email));
        assertEquals(1, dbHelper.getFavoriteProducts(email).size());

        long orderId = dbHelper.placeOrder(email, "456 Oak Lane", "Cash on Delivery");
        assertTrue(orderId > 0);
        assertEquals(0, dbHelper.getCartItemCount(email));

        List<Order> orders = dbHelper.getOrdersForUser(email);
        assertEquals(1, orders.size());
        assertEquals(apple.getPrice() * 2 + DatabaseHelper.DELIVERY_FEE, orders.get(0).getTotalAmount(), 0.01);
    }

    @Test
    public void validationUtilsCheckInputsProperly() {
        assertTrue(ValidationUtils.isValidEmail("user@domain.com"));
        assertFalse(ValidationUtils.isValidEmail("bad-email"));
        assertTrue(ValidationUtils.isValidPassword("123456"));
        assertFalse(ValidationUtils.isValidPassword("123"));
        assertEquals("$4.99", ValidationUtils.formatCurrency(4.99));
    }

    @Test
    public void dashboardHomeScrollConfigurationIsValid() {
        DashboardActivity activity = Robolectric.buildActivity(DashboardActivity.class).setup().get();
        NestedScrollView scrollView = activity.findViewById(R.id.nested_scroll_home);
        assertNotNull(scrollView);
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, scrollView.getLayoutParams().height);

        LinearLayout content = activity.findViewById(R.id.layout_home_content);
        assertNotNull(content);
        assertEquals(ViewGroup.LayoutParams.WRAP_CONTENT, content.getLayoutParams().height);

        RecyclerView rvPopular = activity.findViewById(R.id.rv_popular_products);
        RecyclerView rvAll = activity.findViewById(R.id.rv_all_products_home);
        assertNotNull(rvPopular.getLayoutManager());
        assertNotNull(rvAll.getLayoutManager());
        assertFalse(rvPopular.getLayoutManager().canScrollVertically());
        assertFalse(rvAll.getLayoutManager().canScrollVertically());
        assertFalse(rvPopular.isNestedScrollingEnabled());
        assertFalse(rvAll.isNestedScrollingEnabled());
    }
}
