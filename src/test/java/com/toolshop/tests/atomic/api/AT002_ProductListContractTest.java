package com.toolshop.tests.atomic.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIResponse;
import com.toolshop.api.clients.ProductClient;
import com.toolshop.tests.base.BaseAPITest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@Tag("smoke")
public class AT002_ProductListContractTest extends BaseAPITest {
    private static final String[] PAGINATION_FIELDS = {"current_page", "last_page", "per_page", "total", "data"};
    private static final String[] PRODUCT_FIELDS = {"id", "name", "description", "price",
            "in_stock", "is_rental", "is_location_offer", "category", "brand"};

    @Test
    @DisplayName("AT_002 Product list contract")
    void productListHasPaginationAndProducts() {
        int pageNumber = 1;
        APIResponse response = new ProductClient(api).getProducts(pageNumber);

        //1. Status
        assertEquals(200, response.status(), "Status code are not equal");
        JsonObject body = JsonParser.parseString(response.text()).getAsJsonObject();

        // 2. Pagination fields
        for(String field: PAGINATION_FIELDS){
            assertTrue(body.has(field), "Missing pagination field: " + field);
        }
        assertEquals(1, body.get("current_page").getAsInt(), "Current page are not equal");

        // 3. Product schema
        JsonArray products = body.getAsJsonArray("data");
        assertFalse(products.isEmpty(), "Products list is empty");

        for (JsonElement item : products) {
            JsonObject product = item.getAsJsonObject();
            for (String field : PRODUCT_FIELDS) {
                assertTrue(product.has(field), "Missing product field : " + field);
            }

            assertTrue(product.get("id").getAsJsonPrimitive().isString(), "Id must be string");
            assertTrue(product.get("name").getAsJsonPrimitive().isString(), "Name must be string");
            assertTrue(product.get("description").getAsJsonPrimitive().isString(), "Description must be string");

            assertTrue(product.get("price").getAsJsonPrimitive().isNumber(), "Price must be number");
            assertTrue(product.get("price").getAsDouble() > 0, "Price must be greater than > 0");
            assertTrue(product.get("in_stock").getAsJsonPrimitive().isBoolean(), "In stock must be boolean");
        }
    }
}
