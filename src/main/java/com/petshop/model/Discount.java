package com.petshop.model;

import java.time.LocalDate;

public class Discount {
    private int id;
    private String name;        // Nama event/promo
    private String periodType;  // HARIAN, MINGGUAN, BULANAN, EVENT
    private double percentage;  // Besar diskon (%)
    private LocalDate startDate;
    private LocalDate endDate;

    public Discount(int id, String name, String periodType, double percentage, LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.name = name;
        this.periodType = periodType;
        this.percentage = percentage;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public boolean isActive(LocalDate date) {
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPeriodType() { return periodType; }
    public double getPercentage() { return percentage; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
}