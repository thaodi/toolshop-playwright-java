package com.toolshop.api.clients;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

public class FavouriteClient {
    private final APIRequestContext api;
    private final String token;

    public FavouriteClient(APIRequestContext api, String token) {
        this.api = api;
        this.token = token;
    }

    public APIResponse getFavourites() {
        return api.get("/favorites", RequestOptions.create().setHeader("Authorization", "Bearer " + token));
    }

    public int delete(String favoriteId) {
        return api.delete("/favorites/" + favoriteId, RequestOptions.create().setHeader("Authorization", "Bearer " + token)).status();
    }
}
