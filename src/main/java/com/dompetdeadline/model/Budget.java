package com.dompetdeadline.model;

import java.time.YearMonth;

public class Budget {

    private int id;
    private YearMonth month;
    private int categoryId;
    private String categoryName;
    private long amount;
    private long spent;

    public Budget(
        int id,
        YearMonth month,
        int categoryId,
        String categoryName,
        long amount,
        long spent
    ) {
        this.id = id;
        this.month = month;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.amount = amount;
        this.spent = spent;
    }

    public Budget(
        YearMonth month,
        int categoryId,
        long amount
    ) {
        this(0, month, categoryId, null, amount, 0);
    }

    public int getId() {
        return id;
    }

    public YearMonth getMonth() {
        return month;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public long getAmount() {
        return amount;
    }

    public long getSpent() {
        return spent;
    }

    public long getRemaining() {
        return amount - spent;
    }

    public double getPercentage() {
        if (amount <= 0) {
            return 0;
        }

        return (double) spent / amount * 100.0;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void setSpent(long spent) {
        this.spent = spent;
    }
}