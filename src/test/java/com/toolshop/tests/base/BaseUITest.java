package com.toolshop.tests.base;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Tracing;
import com.toolshop.core.BrowserManager;
import com.toolshop.core.Config;
import com.toolshop.core.FailureEvidence;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(FailureEvidence.class)
public abstract class BaseUITest {
    protected BrowserContext context;
    protected Page page;

    @BeforeEach
    void openContext() {
        newContext();
    }

    protected void restartContext() {
        context.close();
        newContext();
    }

    private void newContext() {
        Browser.NewContextOptions options = new Browser.NewContextOptions().setBaseURL(Config.baseUrl());
        if (Config.headless()) {
            options.setViewportSize(1920, 1080);
        } else {
            options.setViewportSize(null);
        }
        context = BrowserManager.browser().newContext(options);
        context.setDefaultTimeout(Config.timeoutMs());
        context.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
        page = context.newPage();
    }

    @AfterEach
    void closeContext(){
        if(context != null){
            context.close();
        }
    }

    @AfterAll
    static void closeBrowser() {
        BrowserManager.close();
    }

    public BrowserContext context() { return context; }
    public Page page() { return page; }
}
