package com.petshop.model;

public class ProfitLossReport {
    private String periodLabel; // Contoh: "2026 - Minggu 48" atau "2026-11"
    private long totalRevenue;  // Total Pemasukan (Omzet)
    private long totalCost;     // Total Modal (HPP)
    private long netProfit;     // Laba Bersih

    public ProfitLossReport(String periodLabel, long totalRevenue, long totalCost) {
        this.periodLabel = periodLabel;
        this.totalRevenue = totalRevenue;
        this.totalCost = totalCost;
        this.netProfit = totalRevenue - totalCost;
    }

    public String getPeriodLabel() { return periodLabel; }
    public long getTotalRevenue() { return totalRevenue; }
    public long getTotalCost() { return totalCost; }
    public long getNetProfit() { return netProfit; }
}