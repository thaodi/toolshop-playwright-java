package com.toolshop.tests.workflows;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.toolshop.api.clients.ProductClient;
import com.toolshop.core.BrowserManager;
import com.toolshop.core.Config;
import com.toolshop.data.Card;
import com.toolshop.data.CompareData;
import com.toolshop.data.DatasetLoader;
import com.toolshop.tests.base.BaseUITest;
import com.toolshop.ui.pages.ComparisonPage;
import com.toolshop.ui.pages.HomePage;
import com.toolshop.ui.pages.ProductPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("workflow")
public class WF004_MultiProductComparisonTest extends BaseUITest {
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

    static List<CompareData> datasets(){
        return DatasetLoader.load("WF_004.json", new TypeToken<List<CompareData>>(){});
    }

    private static boolean isPicked(List<Card> picked, Card c){
        for(Card card: picked){
            if(card.id().equals(c.id())){
                return true;
            }
        }
        return false;
    }

    private List<Card> pickProducts(CompareData data){
        HomePage homePage = new HomePage(page).open();
        List<Card> selectedComparison = new ArrayList<>();
        for(String keyword : data.keywords()){
            List<Card> candidates = homePage.search(keyword).productOnAllPages();
            Card cheapest = null;
            for(Card c: candidates){
                if(!c.inStock()){
                    continue;
                }
                if(isPicked(selectedComparison, c)){
                    continue;
                }
                if(cheapest == null || c.price().compareTo(cheapest.price()) < 0){
                    cheapest = c;
                }
            }
            if(cheapest != null){
                selectedComparison.add(cheapest);
            }
            if(selectedComparison.size() == data.maxProducts()){
                break;
            }
        }
        return selectedComparison;
    }

    @ParameterizedTest(name = "WF_004 [{0}]")
    @MethodSource("datasets")
    void comparedProductsMatchListingApiAndDetail(CompareData data){
        // Step 1-3: search each keyword and pick the cheapest in-stock product (no duplicates)
        List<Card> selectedComparison = pickProducts(data);
        assertTrue(selectedComparison.size() >= 2 && selectedComparison.size() <= 4, "Must select 2–4 products: " + selectedComparison);
        assertEquals(selectedComparison.size(), selectedComparison.stream().map(Card::id).distinct().count(), "Duplicate products");

        // Step 4: new context, so the comparison list is empty (no comparison bar)
        HomePage homePage = new HomePage(page);
        assertThat(homePage.comparisonBar()).isHidden();

        // Step 5: add each product, the bar count goes up by 1 each time
        homePage = new HomePage(page).open();
        int count = 0;
        for(Card card : selectedComparison){
            count++;
            homePage.search(card.name()).addProductToCompare(card.name());
            assertThat(homePage.comparisonBar()).containsText(count + " product(s) selected");
        }

        // Step 6: open the comparison view, one column per selected product
        ComparisonPage comparisonPage = new ComparisonPage(page).open();
        List<ComparisonPage.Column> columns = comparisonPage.columns();
        assertEquals(selectedComparison.size(), columns.size(), "Number of columns in the comparison table");

        // Step 7: price in the comparison equals the price on the listing
        for(Card card: selectedComparison){
            ComparisonPage.Column col = comparisonPage.column(columns, card.name());
            assertEquals(card.price(), col.price(), card.name() + ": price in the comparison table");
        }

        ProductClient products = new ProductClient(api);
        ProductPage productPage = new ProductPage(page);
        for (Card card : selectedComparison) {
            ComparisonPage.Column col = comparisonPage.column(columns, card.name());

            // Step 8: brand, category and stock equal the product API
            JsonObject json = products.getProduct(card.id());
            assertEquals(json.getAsJsonObject("brand").get("name").getAsString(), col.brand(), card.name() + ": brand");
            assertEquals(json.getAsJsonObject("category").get("name").getAsString(), col.category(), card.name() + ": category");
            assertTrue(json.getAsJsonPrimitive("in_stock").getAsBoolean(), card.name() + ": API reports out of stock");

            // Step 9-10: detail page shows the same name, price and description
            page.navigate("/product/" + card.id());
            assertEquals(col.name(), productPage.productNameTxt(), "Name on the detail page");
            assertEquals(col.price(), productPage.unitPrice(), card.name() + ": price on the detail page");
            assertEquals(col.description(), productPage.productDescriptionTxt(), card.name() + ": description");
        }

        // Step 11: 'show differences' only filters spec rows; a missing spec ("-") counts as different
        comparisonPage.open();
        if(comparisonPage.showDifferencesOnlyCb().count() == 0){
            System.out.println("Step 11: products have no specs, so there is no 'show differences' checkbox");
        }
        else {
            int allRows = comparisonPage.specRows().count();
            comparisonPage.showDifferencesOnlyCheck();
            int diffRows = comparisonPage.specRows().count();
            System.out.println("Step 11: spec rows " + allRows + " -> " + diffRows);
            assertTrue(diffRows <= allRows, "Show differences should not add rows");
            comparisonPage.showDifferencesOnlyUnCheck();
        }

        // Step 12: remove the first product, the others are still compared
        comparisonPage.removeProduct(selectedComparison.get(0).name());
        List<String> names = new ArrayList<>();
        for(int i = 1; i < selectedComparison.size(); i++){
            names.add(selectedComparison.get(i).name());
        }
        String[] remaining = names.toArray(new String[0]);
        assertThat(comparisonPage.productNames()).hasText(remaining);

        // Step 13: clear the comparison, the empty message is shown (context is closed in BaseUITest)
        comparisonPage.clearAll();
        assertThat(comparisonPage.emptyMessage()).isVisible();
    }
}
