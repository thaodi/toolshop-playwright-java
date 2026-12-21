package com.toolshop.core;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

import java.util.List;

public final class BrowserManager {
    private static final ThreadLocal<Playwright> PLAYWRIGHT = new ThreadLocal<>();
    private static final ThreadLocal<Browser> BROWSER = new ThreadLocal<>();

    private BrowserManager() {};

    public static Playwright playwright(){
        if(PLAYWRIGHT.get() == null){
            Playwright pw = Playwright.create();
            pw.selectors().setTestIdAttribute("data-test");
            PLAYWRIGHT.set(pw);
        }
        return PLAYWRIGHT.get();
    }

    public static Browser browser(){
        if (BROWSER.get() == null) {
            BROWSER.set(playwright().chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(Config.headless())
                    .setArgs(List.of("--start-maximized"))));
        }
        return BROWSER.get();
    }

    public static void close(){
        if(browser() != null){
            browser().close();
            BROWSER.remove();
        }
        if(playwright() != null){
            playwright().close();
            PLAYWRIGHT.remove();;
        }
    }
}
