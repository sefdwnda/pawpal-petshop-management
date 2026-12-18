package com.petshop.service;

import com.petshop.dao.PetShopDataDAO;
import com.petshop.model.Discount;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DiscountService {
private final PetShopDataDAO dataDAO = new PetShopDataDAO();

    public void addDiscount(String name, String periodType, double percentage, LocalDate startDate, int durationDays) throws SQLException {
        if (percentage <= 0 || percentage > 100) {
            throw new IllegalArgumentException("Persentase diskon harus antara 1 - 100%");
        }
        LocalDate endDate = startDate.plusDays(Math.max(0, durationDays - 1));
        dataDAO.update(
            "INSERT INTO discounts(name, period_type, percentage, start_date, end_date) VALUES(?,?,?,?,?)",
            name, periodType, percentage, startDate.toString(), endDate.toString()
        );
    }

    public List<Discount> getAllDiscounts() throws SQLException {
        var rows = dataDAO.rows("SELECT * FROM discounts ORDER BY id DESC");
        List<Discount> list = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            int id = Integer.parseInt(r.get("id").toString());
            String name = r.get("name").toString();
            String type = r.get("period_type").toString();
            double pct = Double.parseDouble(r.get("percentage").toString());
            LocalDate start = LocalDate.parse(r.get("start_date").toString());
            LocalDate end = LocalDate.parse(r.get("end_date").toString());
            list.add(new Discount(id, name, type, pct, start, end));
        }
        return list;
    }

    public Discount getActiveDiscount(LocalDate transactionDate) throws SQLException {
        Discount best = null;
        for (Discount d : getAllDiscounts()) {
            if (d.isActive(transactionDate)) {
                if (best == null || d.getPercentage() > best.getPercentage()) {
                    best = d;
                }
            }
        }
        return best;
    }

    public long calculateDiscountAmount(long subtotal, double percentage) {
        return Math.round(subtotal * (percentage / 100.0));
    }
}