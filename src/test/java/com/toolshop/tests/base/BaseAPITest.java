package com.toolshop.tests.base;

import com.microsoft.playwright.APIRequestContext;
import com.toolshop.core.BrowserManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

public abstract class BaseAPITest {
    protected APIRequestContext api;

    @BeforeEach
    void openAPI(){
        api = BrowserManager.newApiContext();
    }

    @AfterEach
    void closeAPI() {
        if (api != null) api.dispose();
    }

    @AfterAll
    static void closePlaywright() {
        BrowserManager.close();
    }
}