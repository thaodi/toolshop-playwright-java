package com.toolshop.api.clients;

import com.google.gson.JsonParser;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;
import com.toolshop.api.models.Customer;

import java.util.HashMap;
import java.util.Map;

public class UserClient {
    private final APIRequestContext api;

    public UserClient(APIRequestContext api) {
        this.api = api;
    }

    public String register(Customer c){
        Map<String, Object> data = new HashMap<>();
        data.put("id", c.id());
        data.put("first_name", c.firstName());
        data.put("last_name", c.lastName());
        data.put("email", c.email());
        data.put("address", Map.of(
                "street", c.address().street(),
                "city", c.address().city(),
                "state", c.address().state(),
                "country", c.address().country()));
        data.put("password", c.password());
        APIResponse res = api.post("/users/register", RequestOptions.create().setData(data));
        if (res.status() != 201) {
            throw new IllegalStateException("Register error " + res.status() + ": " + res.text());
        }
        return JsonParser.parseString(res.text()).getAsJsonObject().get("id").getAsString();
    }

    public String login(String email, String password) {
        Map<String, Object> data = new HashMap<>();
        data.put("email", email);
        data.put("password", password);
        APIResponse res = api.post("/users/login", RequestOptions.create().setData(data));
        if (res.status() != 200) {
            throw new IllegalStateException("Login error " + res.status() + ": " + res.text());
        }
        return JsonParser.parseString(res.text()).getAsJsonObject().get("access_token").getAsString();
    }
}
