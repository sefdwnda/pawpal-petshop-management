package com.petshop.service;

import com.petshop.config.KoneksiDB;
import com.petshop.model.Discount;
import java.time.LocalDate;

public class AppLogicTest {
    public static void main(String[] args) throws Exception {
        KoneksiDB.getConnection();
        DiscountService ds = new DiscountService();
        ReportService rs = new ReportService();

        // 1. Uji perhitungan diskon
        long potongan = ds.calculateDiscountAmount(100000, 15.0);
        System.out.println("Test Diskon 15% dari 100.000 = " + potongan + " (Valid: " + (potongan == 15000) + ")");

        // 2. Uji penambahan promo mingguan
        ds.addDiscount("Promo Akhir Pekan", "MINGGUAN", 10.0, LocalDate.now(), 7);
        Discount aktif = ds.getActiveDiscount(LocalDate.now());
        System.out.println("Promo aktif hari ini: " + (aktif != null ? aktif.getName() : "Tidak ada"));

        // 3. Uji laporan laba rugi mingguan & bulanan
        System.out.println("Jumlah data laporan mingguan: " + rs.getProfitLossReport("MINGGUAN").size());
        System.out.println("Jumlah data laporan bulanan: " + rs.getProfitLossReport("BULANAN").size());
    }
}