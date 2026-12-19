package com.storemanagement.End.Dao;

import com.storemanagement.End.DB.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class StatisticsDao {

    private static final String CATEGORY_SQL = """
            SELECT COALESCE(p.product_capacity, '未知品类') AS name,
                   SUM(r.single_price * r.amount) AS total
            FROM stock_record r
            LEFT JOIN product p ON r.product_id = p.product_id
            """;

    private static final String SUPPLIER_SQL = """
            SELECT COALESCE(s.supplier_name, '未知供应商') AS name,
                   SUM(r.single_price * r.amount) AS total
            FROM stock_record r
            LEFT JOIN supplier s ON r.supplier_id = s.supplier_id
            """;

    // capacity 为 null 时统计全部类型，否则只统计“进货”或“销售”
    public Map<String, BigDecimal> sumByCategory(String capacity) throws SQLException {
        return sum(CATEGORY_SQL, capacity);
    }

    public Map<String, BigDecimal> sumBySupplier(String capacity) throws SQLException {
        return sum(SUPPLIER_SQL, capacity);
    }

    private Map<String, BigDecimal> sum(String baseSql, String capacity) throws SQLException {
        StringBuilder sql = new StringBuilder(baseSql);
        if (capacity != null) {
            sql.append(" WHERE r.record_capacity = ?");
        }
        sql.append(" GROUP BY name ORDER BY total DESC");

        Map<String, BigDecimal> result = new LinkedHashMap<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (capacity != null) {
                ps.setString(1, capacity);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("name"), rs.getBigDecimal("total"));
                }
            }
        }
        return result;
    }
}
