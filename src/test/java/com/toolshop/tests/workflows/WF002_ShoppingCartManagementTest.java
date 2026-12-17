package com.toolshop.tests.workflows;

import com.google.gson.reflect.TypeToken;
import com.toolshop.data.CartData;
import com.toolshop.data.DatasetLoader;
import com.toolshop.tests.base.BaseUITest;
import com.toolshop.ui.pages.CartPage;
import com.toolshop.ui.pages.HomePage;
import com.toolshop.ui.pages.ProductPage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("workflow")
public class WF002_ShoppingCartManagementTest extends BaseUITest {

    static List<CartData> datasets(){
        return DatasetLoader.load("WF_002.json", new TypeToken<List<CartData>>() {});
    }

    @ParameterizedTest(name = "WF_002 [{0}]")
    @MethodSource("datasets")
    void cartHasCorrectLinesAndTotal(CartData data) throws InterruptedException {
        // Step 1: Load the cart dataset and validate it
        data.validate();

        Map<String, BigDecimal> prices = new HashMap<>();
        int totalQuantity = 0;
        BigDecimal expectedTotal = BigDecimal.ZERO;

        // Steps 3-6: For each item, search by exact name, open it, capture the unit price,
        // set the quantity and add it to the cart
        for(CartData.CartItem item: data.items()){
            HomePage homePage = new HomePage(page).open();
            homePage.search(item.product());
            homePage.openProduct(item.product());

            // Verify the detail page shows the expected product
            ProductPage productPage = new ProductPage(page);
            assertEquals(item.product(), productPage.productNameTxt(), "Product name on the detail page does not match the data");

            // Capture the unit price for later calculations
            prices.put(item.product(), productPage.unitPrice());
            productPage.setQuantity(item.quantity());
            productPage.addToCart();

            // Verify the success message and the cart quantity indicator
            totalQuantity += item.quantity();
            assertThat(productPage.successMessage()).hasText("Product added to shopping cart.");
            assertTrue(productPage.getNumberProductInCart() == totalQuantity, "The shopping cart indicator is showing an incorrect value (it has increased incorrectly).");
        }

        // Step 7: Open the cart
        CartPage cartPage = new CartPage(page).open();

        // Step 8: Verify one row per product with name, quantity, unit price and line total;
        // cart total equals the sum of captured price x quantity
        List<CartPage.Row> rows = cartPage.rows();
        assertEquals(data.items().size(), rows.size(), "Cart rows: " + rows);

        for (int i = 0; i < data.items().size(); i++) {
            CartData.CartItem item = data.items().get(i);
            CartPage.Row row = rows.get(i);

            assertEquals(item.product(), row.name(), "Row " + (i + 1) + " wrong product");
            assertEquals(item.quantity(), row.quantity(), item.product() + " wrong quantity");
            assertEquals(prices.get(item.product()), row.unitPrice(), item.product() + " wrong unit price");

            BigDecimal expectedLine = prices.get(item.product()).multiply(BigDecimal.valueOf(item.quantity()));
            assertEquals(expectedLine, row.linePrice(), item.product() + " wrong line total");
            expectedTotal = expectedTotal.add(expectedLine);
        }
        assertEquals(expectedTotal, cartPage.cartTotal(), "Cart total is wrong");

        // Step 9: Update the quantity of the item that has an updated quantity
        cartPage.setQuantity(data.update().product(), data.update().quantity());

        // Verify only the targeted row changes; line totals and cart total recalculated
        expectedTotal = BigDecimal.ZERO;
        List<CartPage.Row> rowsAfterUpdate = cartPage.rows();
        for (int i = 0; i < data.items().size(); i++) {
            CartData.CartItem item = data.items().get(i);
            CartPage.Row row = rowsAfterUpdate.get(i);
            int expectedQty = item.product().equals(data.update().product()) ? data.update().quantity() : item.quantity();

            assertEquals(expectedQty, row.quantity(), item.product() + " wrong quantity after update");

            BigDecimal expectedLine = prices.get(item.product()).multiply(BigDecimal.valueOf(expectedQty));
            assertEquals(expectedLine, row.linePrice(), item.product() + " wrong line total after update");
            expectedTotal = expectedTotal.add(expectedLine);
        }
        assertEquals(expectedTotal, cartPage.cartTotal(), "Cart total is wrong");

        // Step 10: Remove the item flagged for removal by its product name
        cartPage.removeRow(data.remove());

        // Step 11: Recalculate expected values for the remaining items
        expectedTotal = BigDecimal.ZERO;
        List<CartPage.Row> expectedLines2 = new ArrayList<>();
        for (CartPage.Row row : rowsAfterUpdate) {
            if(row.name().equals(data.remove())){
                continue;
            }
            expectedLines2.add(row);
            expectedTotal = expectedTotal.add(row.linePrice());
        }

        // Step 12: Verify the cart total for the remaining rows (subtotal when a discount is shown)
        BigDecimal shownSum = cartPage.hasSubTotal() ? cartPage.subTotal() : cartPage.cartTotal();
        assertEquals(expectedTotal, shownSum, "Sum of line totals is wrong");

        // Step 13: If a discount line is displayed, verify total equals subtotal minus discount
        if(cartPage.hasSubTotal()){
            BigDecimal subtotal = cartPage.subTotal();

            BigDecimal discount = subtotal.multiply(BigDecimal.valueOf(5)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);;
            assertEquals(discount, cartPage.discountEco(), "Eco discount should be 5% of the subtotal");

            BigDecimal finalTotal = subtotal.subtract(cartPage.discountEco());
            assertEquals(finalTotal, cartPage.cartTotal(), "Total should be subtotal minus eco discount");
        }

        // Step 14: Refresh the browser page
        page.reload();
        page.getByTestId("product-title").first().waitFor();

        // Step 15: Verify the cart contents after refresh
        // TODO: nothing is verified here yet

        // Step 16: Cleanup, remove the remaining items (context is closed by BaseUITest)
        for (CartPage.Row row : expectedLines2) {
            cartPage.removeRow(row.name());
        }
        assertEquals(0, cartPage.rows().size(), "Cart should be empty after cleanup");
    }
}
