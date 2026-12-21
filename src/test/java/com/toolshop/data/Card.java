package com.toolshop.data;

import java.math.BigDecimal;

public record Card(String id, String name, BigDecimal price, boolean inStock) {}
