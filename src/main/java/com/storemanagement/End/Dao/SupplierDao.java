package com.storemanagement.End.Dao;

import com.storemanagement.End.Bean.Supplier.Supplier;
import com.storemanagement.End.Bean.Supplier.Supplier_Dealer;
import com.storemanagement.End.Bean.Supplier.Supplier_Produce;
import com.storemanagement.End.Bean.Supplier.Supplier_Wholesale;
import com.storemanagement.End.DB.DBUtil;
import com.storemanagement.End.Exception.IntException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SupplierDao {

    private static final String INSERT_SQL = """
            INSERT INTO supplier
            (supplier_id, supplier_name, supplier_capacity, quantity, max_amount)
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE supplier
            SET supplier_name = ?, supplier_capacity = ?, quantity = ?, max_amount = ?
            WHERE supplier_id = ?
            """;

    private static final String DELETE_SQL = "DELETE FROM supplier WHERE supplier_id = ?";

    private static final String SELECT_SQL = """
            SELECT supplier_id, supplier_name, supplier_capacity, quantity, max_amount
            FROM supplier
            ORDER BY supplier_id
            """;

    private static final String SEARCH_SQL = """
            SELECT supplier_id, supplier_name, supplier_capacity, quantity, max_amount
            FROM supplier
            WHERE supplier_id LIKE ? OR supplier_name LIKE ?
            ORDER BY supplier_id
            """;

    public void insert(Supplier supplier) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
            ps.setString(1, supplier.getSupplierId());
            ps.setString(2, supplier.getSupplierName());
            ps.setString(3, supplier.getSupplierCapacityDescription());
            ps.setInt(4, supplier.getQuantity());
            ps.setBigDecimal(5, supplier.getMaxAmount());
            ps.executeUpdate();
        }
    }

    public void update(Supplier supplier) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {
            ps.setString(1, supplier.getSupplierName());
            ps.setString(2, supplier.getSupplierCapacityDescription());
            ps.setInt(3, supplier.getQuantity());
            ps.setBigDecimal(4, supplier.getMaxAmount());
            ps.setString(5, supplier.getSupplierId());
            ps.executeUpdate();
        }
    }

    public void deleteById(String supplierId) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {
            ps.setString(1, supplierId);
            ps.executeUpdate();
        }
    }

    public List<Supplier> search(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String like = "%" + keyword.trim() + "%";
        List<Supplier> suppliers = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH_SQL)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    suppliers.add(toSupplier(rs));
                }
            }
        }
        return suppliers;
    }

    public List<Supplier> findAll() throws SQLException {
        List<Supplier> suppliers = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                suppliers.add(toSupplier(rs));
            }
        }
        return suppliers;
    }

    private Supplier toSupplier(ResultSet rs) throws SQLException {
        String supplierId = rs.getString("supplier_id");
        String supplierName = rs.getString("supplier_name");
        String capacity = rs.getString("supplier_capacity");
        int quantity = rs.getInt("quantity");
        java.math.BigDecimal maxAmount = rs.getBigDecimal("max_amount");
        try {
            return switch (capacity) {
                case "生产商" -> new Supplier_Produce(supplierId, supplierName, quantity, maxAmount);
                case "批发商" -> new Supplier_Wholesale(supplierId, supplierName, quantity, maxAmount);
                default -> new Supplier_Dealer(supplierId, supplierName, quantity, maxAmount);
            };
        } catch (IntException e) {
            throw new IllegalStateException("数据库中的供货品类数不合法：" + quantity, e);
        }
    }
}
