package com.storemanagement.End.Dao;

import com.storemanagement.End.Bean.StockRecord.StockRecord;
import com.storemanagement.End.Bean.StockRecord.StockRecord_In;
import com.storemanagement.End.Bean.StockRecord.StockRecord_Out;
import com.storemanagement.End.DB.DBUtil;
import com.storemanagement.End.Exception.DoubleException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StockRecordDao {

    private static final String INSERT_SQL = """
            INSERT INTO stock_record
            (record_id, supplier_id, product_id, record_date, record_capacity, single_price, amount, state)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE stock_record
            SET supplier_id = ?, product_id = ?, record_date = ?, record_capacity = ?,
                single_price = ?, amount = ?, state = ?
            WHERE record_id = ?
            """;

    private static final String DELETE_SQL = "DELETE FROM stock_record WHERE record_id = ?";

    private static final String SELECT_SQL = """
            SELECT record_id, supplier_id, product_id, record_date,
                   record_capacity, single_price, amount, state
            FROM stock_record
            ORDER BY record_date DESC, record_id
            """;

    private static final String SEARCH_SQL = """
            SELECT record_id, supplier_id, product_id, record_date,
                   record_capacity, single_price, amount, state
            FROM stock_record
            WHERE record_id LIKE ? OR product_id LIKE ? OR supplier_id LIKE ?
            ORDER BY record_date DESC, record_id
            """;

    public void insert(StockRecord record) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            insert(conn, record);
        }
    }

    public void insert(Connection conn, StockRecord record) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
            ps.setString(1, record.getRecordId());
            ps.setString(2, record.getSupplierId());
            ps.setString(3, record.getProductId());
            ps.setDate(4, record.getDate());
            ps.setString(5, record.getRecordCapacityDescription());
            ps.setBigDecimal(6, record.getSinglePrice());
            ps.setBigDecimal(7, BigDecimal.valueOf(record.getAmount()));
            ps.setString(8, record.getStateDescription());
            ps.executeUpdate();
        }
    }

    public void update(StockRecord record) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            update(conn, record);
        }
    }

    public void update(Connection conn, StockRecord record) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {
            ps.setString(1, record.getSupplierId());
            ps.setString(2, record.getProductId());
            ps.setDate(3, record.getDate());
            ps.setString(4, record.getRecordCapacityDescription());
            ps.setBigDecimal(5, record.getSinglePrice());
            ps.setBigDecimal(6, BigDecimal.valueOf(record.getAmount()));
            ps.setString(7, record.getStateDescription());
            ps.setString(8, record.getRecordId());
            ps.executeUpdate();
        }
    }

    public void deleteById(String recordId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            deleteById(conn, recordId);
        }
    }

    public void deleteById(Connection conn, String recordId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {
            ps.setString(1, recordId);
            ps.executeUpdate();
        }
    }

    public List<StockRecord> search(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String like = "%" + keyword.trim() + "%";
        List<StockRecord> records = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH_SQL)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(toStockRecord(rs));
                }
            }
        }
        return records;
    }

    public List<StockRecord> findAll() throws SQLException {
        List<StockRecord> records = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                records.add(toStockRecord(rs));
            }
        }
        return records;
    }

    private StockRecord toStockRecord(ResultSet rs) throws SQLException {
        String recordId = rs.getString("record_id");
        String supplierId = rs.getString("supplier_id");
        String productId = rs.getString("product_id");
        Date date = rs.getDate("record_date");
        String capacity = rs.getString("record_capacity");
        BigDecimal singlePrice = rs.getBigDecimal("single_price");
        double amount = rs.getDouble("amount");
        String state = rs.getString("state");
        try {
            if ("进货".equals(capacity)) {
                return new StockRecord_In(supplierId, recordId, productId, date, singlePrice, amount, state);
            }
            return new StockRecord_Out(supplierId, recordId, productId, date, singlePrice, amount, state);
        } catch (DoubleException e) {
            throw new IllegalStateException("数据库中的数量不合法：" + amount, e);
        }
    }
}
