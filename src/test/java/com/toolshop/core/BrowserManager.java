package com.toolshop.core;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.Proxy;

import java.util.Optional;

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
        if(BROWSER.get() == null){
            BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(Config.headless());
            proxy().ifPresent(options::setProxy);
            BROWSER.set(playwright().chromium().launch(options));
        }
        return BROWSER.get();
    }

    /** New API context for the configured API base URL; the caller disposes it. */
    public static APIRequestContext newApiContext(){
        APIRequest.NewContextOptions options = new APIRequest.NewContextOptions().setBaseURL(Config.apiUrl());
        proxy().ifPresent(options::setProxy);
        return playwright().request().newContext(options);
    }

    private static Optional<Proxy> proxy(){
        return Config.proxy().map(server -> {
            Proxy proxy = new Proxy(server);
            Config.proxyBypass().ifPresent(proxy::setBypass);
            return proxy;
        });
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
