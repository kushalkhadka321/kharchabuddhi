package com.smartspend.dto;

import java.math.BigDecimal;


public class CategoryTotal {

    private final String categoryName;
    private final BigDecimal total;
    private BigDecimal percentage = BigDecimal.ZERO;

    
    public CategoryTotal(String categoryName, BigDecimal total) {
        this.categoryName = categoryName;
        this.total = total;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }
}
