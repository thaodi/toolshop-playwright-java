package com.toolshop.tests.atomic.ui;

import com.toolshop.tests.base.BaseUITest;
import com.toolshop.ui.pages.HomePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("smoke")
public class AT001_HomePageSmokeTest extends BaseUITest {
    @Test
    @DisplayName("AT_001 Catalog home page loads")
    void homePageShowsProducts(){
        HomePage homePage = new HomePage(page).open();
        assertThat(page).hasTitle(Pattern.compile("Toolshop"));
        assertThat(homePage.productCards().first()).isVisible();

        int count = homePage.productCards().count();
        assertTrue(count >= 1 && count <= 9, "Page 1 must contain 1–9 products; actual count: " + count);
        assertThat(homePage.pagination()).isVisible();
    }
}
