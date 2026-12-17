package com.toolshop.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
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
    public Locator quantityInput() { return page.getByTestId("quantity"); }
    public Locator addToCartBtn() { return page.getByTestId("add-to-cart"); }
    public Locator successMessage() { return page.getByRole(AriaRole.ALERT); }
    public Locator cartQuantityBtn() { return page.getByTestId("cart-quantity"); }

    public String productNameTxt(){
        String text = page.getByTestId("product-name").innerText();
        return text.split("\n")[0].trim();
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

    public int getNumberProductInCart(){
        return Integer.parseInt(cartQuantityBtn().innerText());
    }

    public ProductPage openCart(){
        cartQuantityBtn().click();
        return this;
    }
}