package com.toolshop.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {
    private Money() {}

    public static BigDecimal parse(String text){
        String digits = text.replace("$", "").replace(",", "").trim();
        return new BigDecimal(digits).setScale(2, RoundingMode.HALF_UP);
    }
}
