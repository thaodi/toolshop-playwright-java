package com.toolshop.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;
import com.toolshop.core.Money;
import com.toolshop.data.Card;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class HomePage {
    private final Page page;

    public HomePage(Page page){
        this.page = page;
    }

    public Locator productCards() { return page.locator("a[data-test^='product-']"); }
    public Locator productNames() { return page.getByTestId("product-name"); }
    public Locator pagination() { return page.locator("//ul[@class = 'pagination']"); }
    public Locator searchInput() { return page.getByTestId("search-query"); }
    public Locator searchBtn() { return page.getByTestId("search-submit"); }
    public Locator searchTerm() { return page.getByTestId("search-term"); }
    public Locator sortOption() { return page.getByTestId("sort"); }
    public Locator minBtnSlider() { return page.locator(".ngx-slider-pointer-min"); }
    public Locator maxBtnSlider() { return page.locator(".ngx-slider-pointer-max"); }
    public Locator paginationNextBtn() { return page.getByTestId("pagination-next"); }
    public Locator comparisonBar() { return page.getByTestId("comparison-bar"); }
    public Locator comparisonBtns() { return page.getByTestId("compare-btn"); }

    public HomePage open(){
        page.navigate("/");
        productNames().first().waitFor();
        return this;
    }

    public HomePage search(String keyword){
        searchInput().fill(keyword);
        waitForProducts(() -> searchBtn().click());
        return this;
    }

    public Locator filterCheckbox(String label) {
        return page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName(label).setExact(true));
    }

    public HomePage filterBy(String label){
        waitForProducts(() -> filterCheckbox(label).check());
        return this;
    }

    public HomePage sortBy(String value){
        waitForProducts(() -> sortOption().selectOption(value));
        return this;
    }

    public HomePage setPriceRange(int min, int max){
        moveSlider(maxBtnSlider(), max);
        moveSlider(minBtnSlider(), min);
        return this;
    }

    public Locator productCard(String name){
        Locator title = productNames().getByText(name, new Locator.GetByTextOptions().setExact(true));
        return productCards().filter(new Locator.FilterOptions().setHas(title));
    }

    public HomePage addProductToCompare(String name){
        productCard(name).getByTestId("compare-btn").click();
        return this;
    }

    public List<Card> productOnAllPages(){
        List<Card> allProducts = new ArrayList<>(productOnThisPage());
        while (hasNextPage()){
            waitForProducts(() -> paginationNextBtn().click());
            allProducts.addAll(productOnThisPage());
        }
        return allProducts;
    }

    public ProductPage openProduct(String name) {
        Locator titleProduct = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName(name).setExact(true));
        titleProduct.click();
        return new ProductPage(page);
    }

    public int resultCount() {
        String text = page.getByTestId("search-result-count").innerText().trim();
        return Integer.parseInt(text.split(" ")[0]);
    }

    private boolean hasNextPage(){
        if(paginationNextBtn().count() == 0) return false;
        String css = page.locator("li.page-item").filter(new Locator.FilterOptions().setHas(paginationNextBtn())).getAttribute("class");
        return !css.contains("disabled");
    }

    public HomePage backToListing() {
        page.goBack();
        productNames().first().waitFor();
        return this;
    }

    private List<Card> productOnThisPage(){
        List<Card> cards = new ArrayList<>();
        for(Locator card: productCards().all()){
            String id = card.getAttribute("data-test").replace("product-", "");
            String name = card.getByTestId("product-name").innerText().trim();
            BigDecimal price = Money.parse(card.getByTestId("product-price").innerText());
            boolean inStock = card.getByTestId("out-of-stock").count() == 0;
            cards.add(new Card(id, name, price, inStock));
        }
        return cards;
    }

    private void waitForProducts(Runnable action){
        page.waitForResponse(HomePage::isProductList, action);
    }

    private static boolean isProductList(Response response){
        String path = response.url().split("\\?")[0];
        return (path.endsWith("/products") || path.endsWith("/products/search"))
                && !response.request().method().equals("OPTIONS");
    }

    private void moveSlider(Locator locator, int target){
        int steps = target - Integer.parseInt(locator.getAttribute("aria-valuenow"));
        if (steps == 0) return;
        String key = steps > 0 ? "ArrowRight" : "ArrowLeft";
        locator.focus();
        for (int i = 0; i < Math.abs(steps); i++) {
            page.keyboard().down(key);
        }
        waitForProducts(() -> page.keyboard().up(key));
    }
}