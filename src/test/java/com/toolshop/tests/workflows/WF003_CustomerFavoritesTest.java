package com.toolshop.tests.workflows;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Locator;
import com.toolshop.api.clients.FavouriteClient;
import com.toolshop.api.clients.UserClient;
import com.toolshop.api.models.Address;
import com.toolshop.api.models.Customer;
import com.toolshop.core.BrowserManager;
import com.toolshop.core.Config;
import com.toolshop.data.DatasetLoader;
import com.toolshop.data.FavoriteData;
import com.toolshop.data.Favourite;
import com.toolshop.tests.base.BaseUITest;
import com.toolshop.ui.components.NavBar;
import com.toolshop.ui.pages.FavouritePage;
import com.toolshop.ui.pages.HomePage;
import com.toolshop.ui.pages.LoginPage;
import com.toolshop.ui.pages.ProductPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("workflow")
public class WF003_CustomerFavoritesTest extends BaseUITest {
    private APIRequestContext api;
    private Customer customer;
    private String customerId;

    // Step 1: register a unique customer through the API
    @BeforeEach
    void createCustomer() {
        api = BrowserManager.playwright().request().newContext(
                new APIRequest.NewContextOptions().setBaseURL(Config.apiUrl()));
        String email = "thaodi." + System.currentTimeMillis() + "@gmail.com";
        customer = new Customer("1", "Thao", "Nguyen", email,
                new Address("50 Vo Van Kiet", "Ho Chi Minh", "HCM", "Vietnam"), "Ts@2026Pass!");
        customerId = new UserClient(api).register(customer);
    }

    @AfterEach
    void closeApi() {
        if (api != null) api.dispose();
    }

    static List<FavoriteData> datasets() {
        return DatasetLoader.load("WF_003.json", new TypeToken<List<FavoriteData>>() {
        });
    }

    @ParameterizedTest(name = "WF_003 [{0}]")
    @MethodSource("datasets")
    void favoritesArePersistedPerCustomer(FavoriteData data) {
        // Step 2: sign in through the UI as the generated customer
        LoginPage loginPage = new LoginPage(page);
        loginPage.open().login(customer.email(), customer.password());
        assertThat(page).hasURL(Pattern.compile(".*/account$"));

        NavBar navBar = new NavBar(page);
        assertThat(navBar.userNameMenu()).isVisible();
        assertThat(navBar.userNameMenu()).hasText(customer.firstName() + " " + customer.lastName());

        // Step 3-4: add A, B, C to favorites and capture name + description
        HomePage homePage = new HomePage(page);
        ProductPage productPage = new ProductPage(page);

        List<Favourite> captured = new ArrayList<>();
        for (String favProduct : data.favorites()) {
            ProductPage product = homePage.open().search(favProduct).openProduct(favProduct);
            captured.add(new Favourite(product.productNameTxt(), product.productDescriptionTxt()));
            assertEquals(201, productPage.addToFavourite().status());
            assertThat(productPage.toastMessage()).hasText("Product added to your favorites list.");
        }

        Favourite favA = captured.get(0);
        Favourite favB = captured.get(1);
        Favourite favC = captured.get(2);

        // Step 5: add A again, no duplicate favorite created
        ProductPage again = homePage.open().search(favA.name()).openProduct(favA.name());
        assertEquals(409, again.addToFavourite().status());
        assertThat(again.toastMessage().last()).hasText("Product already in your favorites list.");

        // Step 6-7: favorites page lists A, B, C with correct details
        FavouritePage favouritePage = new FavouritePage(page).open();
        for (Favourite fav : captured) {
            Locator card = favouritePage.productCard(fav.name());
            assertThat(card).isVisible();
            assertEquals(fav.name(), card.getByTestId("product-name").innerText().trim());

            // the favorites page cuts the description at 250 chars and adds "..."
            String shown = card.getByTestId("product-description").innerText().replace("...", "").trim();
            assertTrue(fav.description().startsWith(shown), fav.name() + ": description does not match");
        }

        // Step 8-9: remove B, only A and C remain
        favouritePage.removeCard(favB.name());
        assertEquals(Stream.of(favA.name(), favC.name()).sorted().toList(), favouritePage.allProductName());

        // Step 10: sign out
        navBar.openMenu().signOut();
        assertThat(navBar.signInBtn()).isVisible();

        // Step 11: sign in again in a fresh browser context
        restartContext();
        new LoginPage(page).open().login(customer.email(), customer.password());
        assertThat(page).hasURL(Pattern.compile(".*/account$"));

        // Step 12: favorites persisted after re-login
        FavouritePage newFavouritePage = new FavouritePage(page).open();
        assertEquals(Stream.of(favA.name(), favC.name()).sorted().toList(), newFavouritePage.allProductName());

        // Step 13: API favorites equal the UI favorites (token from POST /users/login)
        String token = new UserClient(api).login(customer.email(), customer.password());
        Map<String, String> listFavouritesFromAPI = new HashMap<>();
        APIResponse response = new FavouriteClient(api, token).getFavourites();
        assertEquals(200, response.status(), "Body: " + response.text());
        JsonArray body = JsonParser.parseString(response.text()).getAsJsonArray();
        for (var item : body) {
            JsonObject fav = item.getAsJsonObject();
            listFavouritesFromAPI.put(fav.get("id").getAsString(), fav.getAsJsonObject("product").get("name").getAsString());
        }

        List<String> UINameFavourite = newFavouritePage.allProductName();
        List<String> APINameFavourite = listFavouritesFromAPI.values().stream().sorted().toList();
        assertEquals(UINameFavourite, APINameFavourite, "The UI & API favorites must match the UI.");

        // Step 14: delete all remaining test-created favorites
        FavouriteClient client = new FavouriteClient(api, token);
        for (String favoriteId : listFavouritesFromAPI.keySet()) {
            assertEquals(204, client.delete(favoriteId), "Delete " + favoriteId);
        }
        APIResponse after = client.getFavourites();
        assertEquals("[]", after.text().trim(), "Not all items in Favorites have been deleted.");
    }
}
