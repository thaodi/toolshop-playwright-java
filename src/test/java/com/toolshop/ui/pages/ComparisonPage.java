package com.toolshop.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.toolshop.core.Money;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ComparisonPage {
    private final Page page;

    public ComparisonPage(Page page) {
        this.page = page;
    }
    public Locator tableComparison() { return page.getByTestId("comparison-table"); }
    public Locator showDifferencesOnlyCb() { return page.getByTestId("show-differences"); }
    public Locator clearAllBtn() { return page.getByTestId("clear-comparison"); }
    public Locator emptyMessage() { return page.getByTestId("comparison-empty"); }
    public Locator productNames() { return page.getByTestId("product-name"); }

    public Locator specRows() {
        return page.locator("tr:has([data-test='compare-spec'])");
    }

    public record Column(String name, BigDecimal price, String brand, String category, String description) {
    }

    public ComparisonPage open() {
        page.navigate("/comparison");
        tableComparison().waitFor();
        return this;
    }

    public List<Column> columns() {
        List<String> names = page.getByTestId("product-name").allInnerTexts();
        List<String> prices = page.getByTestId("compare-price").allInnerTexts();
        List<String> brands = page.getByTestId("compare-brand").allInnerTexts();
        List<String> categories = page.getByTestId("compare-category").allInnerTexts();
        List<String> descriptions = page.getByTestId("compare-description").allInnerTexts();

        List<Column> columns = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            columns.add(new Column(names.get(i).trim(), Money.parse(prices.get(i)), brands.get(i).trim(),
                    categories.get(i).trim(), descriptions.get(i).trim()));
        }
        return columns;
    }

    public Column column(List<Column> columns, String name) {
        for (Column col : columns) {
            if (col.name().equals(name)) {
                return col;
            }
        }
        throw new AssertionError(name + " is not in the comparison table: " + columns);
    }

    public ComparisonPage showDifferencesOnlyCheck(){
        showDifferencesOnlyCb().check();
        return this;
    }

    public ComparisonPage showDifferencesOnlyUnCheck(){
        showDifferencesOnlyCb().uncheck();
        return this;
    }

    public void removeProduct(String name) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Remove " + name + " from comparison").setExact(true)).click();
    }

    public ComparisonPage clearAll(){
        clearAllBtn().click();
        return this;
    }
}
