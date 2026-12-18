package com.toolshop.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.List;

public class FavouritePage {
    private final Page page;

    public FavouritePage(Page page) {
        this.page = page;
    }

    public Locator favouriteCards() { return page.locator("div[data-test^='favorite-']"); }
    public Locator productNames() { return page.getByTestId("product-name"); }

    public FavouritePage open(){
        page.navigate("/account/favorites");
        favouriteCards().first().waitFor();
        return this;
    }

    public List<String> allProductName() {
        return productNames().allInnerTexts().stream().map(String::trim).sorted().toList();
    }

    public Locator productCard(String name){
       Locator title = productNames().getByText(name, new Locator.GetByTextOptions().setExact(true));
        return favouriteCards().filter(new Locator.FilterOptions().setHas(title));
    }

    public FavouritePage removeCard(String name) {
        page.waitForResponse(r -> r.url().endsWith("/favorites") && r.request().method().equals("GET"),
                () -> productCard(name).getByTestId("delete").click());
        return this;
    }
}
