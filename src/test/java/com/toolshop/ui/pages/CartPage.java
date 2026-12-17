package com.toolshop.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.toolshop.core.Money;

import java.math.BigDecimal;
import java.util.List;

public class CartPage {
    private final Page page;

    public CartPage(Page page) {
        this.page = page;
    }

    public record Row(String name, int quantity, BigDecimal unitPrice, BigDecimal linePrice) {}

    public Locator productTitles() { return page.getByTestId("product-title"); }
    public Locator discountEcoTxt() { return page.getByTestId("cart-eco-discount"); }
    public Locator subTotalTxt() { return page.getByTestId("cart-subtotal"); }
    public Locator cartTotalTxt() { return page.getByTestId("cart-total"); }

    public CartPage open(){
        page.navigate("/checkout");
        productTitles().first().waitFor();
        return this;
    }

    public List<Row> rows() {
        Locator trs = page.locator("tbody tr");
        return trs.all().stream().map(tr -> new Row(tr.getByTestId("product-title").innerText().replace(' ', ' ').trim(),
                Integer.parseInt(tr.getByTestId("product-quantity").inputValue()),
                Money.parse(tr.getByTestId("product-price").innerText()),
                Money.parse(tr.getByTestId("line-price").innerText()))).toList();
    }

    private Locator row(String productName){
        return page.locator("tbody tr").filter(new Locator.FilterOptions().setHas(page.getByTestId("product-title")
                .filter(new Locator.FilterOptions().setHasText(productName))));
    }

    public CartPage setQuantity(String productName, int quantity){
        Locator box = row(productName).getByTestId("product-quantity");
        box.fill(String.valueOf(quantity));

        page.waitForResponse(r -> r.url().endsWith("/product/quantity") && r.request().method().equals("PUT"),
                () -> box.press("Enter"));
        return this;
    }

    public CartPage removeRow(String productName){
        page.waitForResponse(r -> r.request().method().equals("DELETE"), () -> row(productName).locator("a.btn-danger").click());
        row(productName).waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED)); //wait until row disappears
        return this;
    }

    public BigDecimal discountEco(){
        return Money.parse(discountEcoTxt().innerText().replace("-", "").trim());
    }

    public boolean hasSubTotal(){
        return subTotalTxt().count() > 0;
    }

    public BigDecimal subTotal(){
        return Money.parse(subTotalTxt().innerText());
    }

    public BigDecimal cartTotal(){
        return Money.parse(cartTotalTxt().innerText());
    }
}
