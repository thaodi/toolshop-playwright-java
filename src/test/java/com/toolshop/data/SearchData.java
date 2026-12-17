package com.toolshop.data;

public record SearchData (String id, String keyword, String category, String brand, int minPrice, int maxPrice, int minMatches){
    public SearchData validate() {
        require(keyword, "keyword");
        require(category, "category");
        require(brand, "brand");
        if (maxPrice <= minPrice) {
            throw new IllegalArgumentException(id + ": invalid price range " + minPrice + "-" + maxPrice);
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
