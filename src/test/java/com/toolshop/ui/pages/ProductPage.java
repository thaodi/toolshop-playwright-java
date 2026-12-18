package com.toolshop.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;
import com.toolshop.core.Money;

import java.math.BigDecimal;

public class ProductPage {
    private final Page page;

    public ProductPage(Page page) {
        this.page = page;
    }

    public Locator productName() { return page.getByTestId("product-name"); }
    public Locator productPrice() { return page.getByTestId("unit-price"); }
    public Locator productDescription() { return page.getByTestId("product-description"); }
    public Locator quantityInput() { return page.getByTestId("quantity"); }
    public Locator addToCartBtn() { return page.getByTestId("add-to-cart"); }
    public Locator toastMessage() { return page.getByRole(AriaRole.ALERT); }
    public Locator cartQuantityBtn() { return page.getByTestId("cart-quantity"); }
    public Locator addToFavouriteBtn() { return page.getByTestId("add-to-favorites"); };

    public String productNameTxt(){
        return productName().innerText().split("\n")[0].trim();
    }

    public String productDescriptionTxt(){
        return productDescription().innerText().trim();
    }

    public BigDecimal unitPrice() {
        return Money.parse(productPrice().innerText());
    }

    public ProductPage setQuantity(int quantity){
        quantityInput().fill(String.valueOf(quantity));
        return this;
    }

    public ProductPage addToCart(){
        addToCartBtn().click();
        return this;
    }

    public ProductPage openCart(){
        cartQuantityBtn().click();
        return this;
    }

    public Response addToFavourite(){
        Response res = page.waitForResponse(r -> r.url().endsWith("/favorites") && r.request().method().equals("POST"), () -> addToFavouriteBtn().click());
        return res;
    }
}