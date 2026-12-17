package com.toolshop.data;

import java.util.List;

public record CartData (String id, List<CartItem> items, CartItem update, String remove){
    public record CartItem(String product, int quantity) {}

    public CartData validate() {
        require(remove, "remove");
        if (items == null || items.size() < 3) {
            throw new IllegalArgumentException(id + ": needs 3 or more items");
        }
        for (CartItem item : items) {
            if (item.quantity() < 1 || item.quantity() > 99) {
                throw new IllegalArgumentException(id + ": quantity of " + item.product() + " must be 1-99, was " + item.quantity());
            }
        }
        return this;
    }

    private void require(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(id + ": missing " + field);
        }
    }

    @Override
    public String toString(){
        return id;
    }
}
