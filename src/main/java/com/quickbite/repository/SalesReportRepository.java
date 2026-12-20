package com.quickbite.repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.quickbite.report.SalesReport;
import com.quickbite.report.SalesReport.BestSeller;
import com.quickbite.report.SalesReport.DailySales;

public class SalesReportRepository {

    public List<SalesReport.DailySales> findDailySales() throws SQLException {
        String sql = "SELECT sale_date, transactions, total_sales FROM v_daily_sales ORDER BY sale_date DESC";
        List<SalesReport.DailySales> results = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql);
                ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                Date sqlDate = rs.getDate("sale_date");
                LocalDate saleDate = sqlDate != null ? sqlDate.toLocalDate() : null;
                results.add(new SalesReport.DailySales(
                        saleDate,
                        rs.getInt("transactions"),
                        rs.getDouble("total_sales")));
            }
        }
        return results;
    }

    public List<SalesReport.BestSeller> findBestSellers() throws SQLException {
        String sql = "SELECT item_name, units_sold FROM v_best_sellers";
        List<SalesReport.BestSeller> results = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql);
                ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                results.add(new SalesReport.BestSeller(
                        rs.getString("item_name"),
                        rs.getInt("units_sold")));
            }
        }
        return results;
    }
}
