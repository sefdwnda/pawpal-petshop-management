package com.petshop.service;

import com.petshop.dao.PetShopDataDAO;
import com.petshop.model.ProfitLossReport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReportService {
private final PetShopDataDAO dataDAO = new PetShopDataDAO();

    public List<ProfitLossReport> getProfitLossReport(String periodFilter) throws SQLException {
        String groupExpr;
        if ("MINGGUAN".equalsIgnoreCase(periodFilter)) {
            groupExpr = "strftime('%Y - Minggu %W', s.created_at)";
        } else {
            groupExpr = "strftime('%Y-%m', s.created_at)";
        }

        String sql = "SELECT " + groupExpr + " AS periode, " +
                     "COALESCE(SUM(s.subtotal), 0) AS omzet, " +
                     "COALESCE(SUM(si.qty * COALESCE(p.cost_price, p.price * 0.7)), 0) AS modal " +
                     "FROM sales s " +
                     "LEFT JOIN sale_items si ON s.id = si.sale_id " +
                     "LEFT JOIN products p ON si.product_id = p.id " +
                     "GROUP BY periode ORDER BY periode DESC";

        var rows = dataDAO.rows(sql);
        List<ProfitLossReport> reports = new ArrayList<>();

        for (Map<String, Object> r : rows) {
            String periode = r.get("periode") != null ? r.get("periode").toString() : "Tidak diketahui";
            long omzet = Math.round(Double.parseDouble(r.get("omzet").toString()));
            long modal = Math.round(Double.parseDouble(r.get("modal").toString()));
            reports.add(new ProfitLossReport(periode, omzet, modal));
        }
        return reports;
    }
}