package com.toolshop.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class HomePage {
    private final Page page;

    public HomePage(Page page){
        this.page = page;
    }

    public HomePage open(){
        page.navigate("/");
        return this;
    }

    public Locator productCards() { return page.locator("a[data-test^='product-']"); }
    public Locator productNames() { return page.getByTestId("product-name"); }
    public Locator productPrices() { return page.getByTestId("product-price"); }

    public Locator pagination() { return page.locator("//ul[@class = 'pagination']"); }
}