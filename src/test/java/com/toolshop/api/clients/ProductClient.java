package com.toolshop.api.clients;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

public class ProductClient {
    private final APIRequestContext api;

    public ProductClient(APIRequestContext api) {
        this.api = api;
    }

    public APIResponse getProducts(int page) {
        return api.get("/products", RequestOptions.create().setQueryParam("page", page));
    }

    public APIResponse searchByKeyword(String keyword, int page) {
        return api.get("/products", RequestOptions.create().setQueryParam("q", keyword).setQueryParam("page", page));
    }
}
