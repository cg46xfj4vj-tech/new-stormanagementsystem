package com.storemanagement.End.Dao;

import com.storemanagement.End.Bean.Product.Product;
import com.storemanagement.End.DB.DBUtil;
import com.storemanagement.End.Exception.DoubleException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {

    private static final String INSERT_SQL = """
            INSERT INTO product 
            (product_id, product_name, supplier_id, purchase_price, sale_price,
             product_stock, product_capacity, product_state)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE product
            SET product_name = ?, supplier_id = ?, purchase_price = ?, sale_price = ?,
                product_stock = ?, product_capacity = ?, product_state = ?
            WHERE product_id = ?
            """;

    private static final String DELETE_SQL = "DELETE FROM product WHERE product_id = ?";

    private static final String SELECT_SQL = """
            SELECT product_id, product_name, supplier_id, purchase_price, sale_price,
                   product_stock, product_capacity, product_state
            FROM product
            ORDER BY product_id
            """;

    private static final String SELECT_BY_ID_SQL = """
            SELECT product_id, product_name, supplier_id, purchase_price, sale_price,
                   product_stock, product_capacity, product_state
            FROM product
            WHERE product_id = ?
            """;

    private static final String SEARCH_SQL = """
            SELECT product_id, product_name, supplier_id, purchase_price, sale_price,
                   product_stock, product_capacity, product_state
            FROM product
            WHERE product_id LIKE ? OR product_name LIKE ?
            ORDER BY product_id
            """;

    public void insert(Product product) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            insert(conn, product);
        }
    }

    public void insert(Connection conn, Product product) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
            ps.setString(1, product.getProductId());
            ps.setString(2, product.getProductName());
            ps.setString(3, product.getSupplierId());
            ps.setBigDecimal(4, product.getPurchasePrice());
            ps.setBigDecimal(5, product.getSalePrice());
            ps.setDouble(6, product.getProductStock());
            ps.setString(7, product.getCapacityDescription());
            ps.setString(8, product.getStateDescription());
            ps.executeUpdate();
        }
    }

    public void update(Product product) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            update(conn, product);
        }
    }

    public void update(Connection conn, Product product) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {
            ps.setString(1, product.getProductName());
            ps.setString(2, product.getSupplierId());
            ps.setBigDecimal(3, product.getPurchasePrice());
            ps.setBigDecimal(4, product.getSalePrice());
            ps.setDouble(5, product.getProductStock());
            ps.setString(6, product.getCapacityDescription());
            ps.setString(7, product.getStateDescription());
            ps.setString(8, product.getProductId());
            ps.executeUpdate();
        }
    }

    public void deleteById(String productId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            deleteById(conn, productId);
        }
    }

    public void deleteById(Connection conn, String productId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {
            ps.setString(1, productId);
            ps.executeUpdate();
        }
    }

    public Product findById(String productId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return findById(conn, productId);
        }
    }

    public Product findById(Connection conn, String productId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            ps.setString(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? toProduct(rs) : null;
            }
        }
    }

    public List<Product> search(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String like = "%" + keyword.trim() + "%";
        List<Product> products = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH_SQL)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(toProduct(rs));
                }
            }
        }
        return products;
    }

    public List<Product> findAll() throws SQLException {
        List<Product> products = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                products.add(toProduct(rs));
            }
        }
        return products;
    }

    private Product toProduct(ResultSet rs) throws SQLException {
        try {
            return new Product(
                    rs.getString("product_id"),
                    rs.getString("product_name"),
                    rs.getString("supplier_id"),
                    rs.getBigDecimal("purchase_price"),
                    rs.getBigDecimal("sale_price"),
                    rs.getDouble("product_stock"),
                    rs.getString("product_capacity"),
                    rs.getString("product_state"));
        } catch (DoubleException e) {
            throw new IllegalStateException("数据库中的库存数量不合法", e);
        }
    }
}
