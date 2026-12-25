package com.toolshop.ui.components;


import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class NavBar {
    private final Page page;

    public NavBar(Page page) {
        this.page = page;
    }

    public Locator userNameMenu() { return page.getByTestId("nav-menu"); }
    public Locator signInBtn() { return page.getByTestId("nav-sign-in"); }
    public Locator signOutBtn() { return page.getByTestId("nav-sign-out"); }

    public NavBar openMenu(){
        userNameMenu().click();
        return this;
    }

    public NavBar signOut(){
        signOutBtn().click();
        return this;
    }
}
