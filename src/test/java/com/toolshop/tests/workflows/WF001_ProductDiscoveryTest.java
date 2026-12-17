package com.toolshop.tests.workflows;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.toolshop.api.clients.ProductClient;
import com.toolshop.core.BrowserManager;
import com.toolshop.core.Config;
import com.toolshop.data.DatasetLoader;
import com.toolshop.data.SearchData;
import com.toolshop.tests.base.BaseUITest;
import com.toolshop.ui.pages.HomePage;
import com.toolshop.ui.pages.ProductPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.*;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@Tag("workflow")
public class WF001_ProductDiscoveryTest extends BaseUITest {
    private APIRequestContext api;

    @BeforeEach
    void openApi() {
        api = BrowserManager.playwright().request().newContext(
                new APIRequest.NewContextOptions().setBaseURL(Config.apiUrl()));
    }

    @AfterEach
    void closeApi() {
        if (api != null) api.dispose();
    }

    static List<SearchData> datasets(){
        return DatasetLoader.load("WF_001.json", new TypeToken<List<SearchData>>() {});
    }

    private Map<String, JsonObject> productsFromAPI(String keyword) {
        Map<String, JsonObject> byName = new HashMap<>();
        int pageNo = 1;
        int lastPage;
        do {
            APIResponse response = new ProductClient(api).searchByKeyword(keyword, pageNo);
            assertEquals(200, response.status(), "Body: " + response.text());
            JsonObject body = JsonParser.parseString(response.text()).getAsJsonObject();
            for (var item : body.getAsJsonArray("data")) {
                JsonObject p = item.getAsJsonObject();
                byName.put(p.get("name").getAsString(), p);
            }
            lastPage = body.get("last_page").getAsInt();
            pageNo++;
        } while (pageNo <= lastPage);
        return byName;
    }

    private void checkEachCard(List<HomePage.Card> cards, SearchData data) {
        Map<String, JsonObject> fromAPI = productsFromAPI(data.keyword());
        BigDecimal min = BigDecimal.valueOf(data.minPrice());
        BigDecimal max = BigDecimal.valueOf(data.maxPrice());
        BigDecimal previousPrice = BigDecimal.ZERO;

        for (HomePage.Card card : cards) {
            String name = card.name();

            assertTrue(name.toLowerCase().contains(data.keyword().toLowerCase()), name + " does not contain " + data.keyword());
            assertTrue(card.price().compareTo(min) >= 0, name + " is cheaper than " + min);
            assertTrue(card.price().compareTo(max) <= 0, name + " is more expensive than " + max);
            assertTrue(card.price().compareTo(previousPrice) >= 0, name + " breaks the price order");

            previousPrice = card.price();

            JsonObject fromServer = fromAPI.get(name);
            assertNotNull(fromServer, name + " not found in API");
            assertEquals(data.category(), fromServer.getAsJsonObject("category").get("name").getAsString(), name + " wrong category");
            assertEquals(data.brand(), fromServer.getAsJsonObject("brand").get("name").getAsString(), name + " wrong brand");
        }
    }

    private HomePage.Card firstInStock(List<HomePage.Card> cards) {
        for (HomePage.Card card : cards) {
            if (card.inStock()) {
                return card;
            }
        }
        throw new AssertionError("No product is in stock: " + cards);
    }

    @ParameterizedTest(name = "WF_001 [{0}]")
    @MethodSource("datasets")
    void cheapestInStockProductIsFound(SearchData data){
        // Load the discovery dataset
        data.validate();

        HomePage homePage = new HomePage(page).open();

        // Search the catalog by keyword, apply category, brand filter, set the price range and sort the listing
        homePage.search(data.keyword());
        homePage.filterBy(data.category());
        homePage.filterBy(data.brand());
        homePage.setPriceRange(data.minPrice(), data.maxPrice());
        homePage.sortBy("price,asc");

        // Verify filters are still applied
        assertThat(homePage.searchTerm()).hasText(data.keyword());
        assertThat(homePage.filterCheckbox(data.category())).isChecked();
        assertThat(homePage.filterCheckbox(data.brand())).isChecked();

        // Collect products from every page
        List<HomePage.Card> cards = homePage.productOnAllPages();
        assertEquals(homePage.resultCount(), cards.size(), "The number of products collected differs from the number displayed in the website.");
        assertTrue(cards.size() >= data.minMatches(), "At least " + data.minMatches() + " results required, actual: " + cards);

        // Every product matches the search
        checkEachCard(cards, data);

        // Cheapest product in stock: detail page shows the same name and price
        HomePage.Card cheapest = firstInStock(cards);

        ProductPage product = homePage.openProduct(cheapest.name());
        assertEquals(cheapest.name(), product.productNameTxt(), "Product name on the detail page does not match the card");
        assertEquals(cheapest.price(), product.unitPrice(), "Product price on the detail page does not match the card");

        // Return to the product listing
        homePage.backToListing();

        // Back to the list: filters are cleared
        assertThat(homePage.searchTerm()).isHidden();
        assertThat(homePage.filterCheckbox(data.category())).not().isChecked();
        assertThat(homePage.filterCheckbox(data.brand())).not().isChecked();
    }
}
