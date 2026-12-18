package com.toolshop.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class LoginPage {
    private final Page page;

    public LoginPage(Page page) {
        this.page = page;
    }

    public Locator emailInput() { return page.getByTestId("email"); }
    public Locator passwordInput() { return page.getByTestId("password"); };
    public Locator loginBtn() { return page.getByTestId("login-submit"); }

    public LoginPage open(){
        page.navigate("/auth/login");
        return this;
    }

    public void login(String email, String password){
        emailInput().fill(email);
        passwordInput().fill(password);
        loginBtn().click();
        page.waitForURL("**/account");
    }
}
