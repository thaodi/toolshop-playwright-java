package com.toolshop.api.clients;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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

    public JsonObject getProduct(String id) {
        APIResponse res = api.get("/products/" + id);
        if (res.status() != 200) {
            throw new IllegalStateException("GET /products/" + id + " error " + res.status() + ": " + res.text());
        }
        return JsonParser.parseString(res.text()).getAsJsonObject();
    }
}
