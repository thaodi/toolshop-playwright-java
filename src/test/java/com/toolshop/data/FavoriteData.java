package com.toolshop.data;

import java.util.List;

public record FavoriteData(String id, List<String> favorites) {
    @Override
    public String toString() { return id; }
}