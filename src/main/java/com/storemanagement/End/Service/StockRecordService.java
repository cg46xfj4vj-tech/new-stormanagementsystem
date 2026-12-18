package com.storemanagement.End.Service;

import com.storemanagement.End.Bean.Product.Product;
import com.storemanagement.End.Bean.StockRecord.StockRecord;
import com.storemanagement.End.Bean.StockRecord.StockRecordCapacityEnum;
import com.storemanagement.End.Bean.StockRecord.StockRecord_In;
import com.storemanagement.End.Bean.StockRecord.StockRecord_Out;
import com.storemanagement.End.Bean.StockRecord.StockRecordStateEnum;
import com.storemanagement.End.Dao.ProductDao;
import com.storemanagement.End.Dao.StockRecordDao;
import com.storemanagement.End.DB.DBUtil;
import com.storemanagement.End.Exception.DoubleException;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class StockRecordService {

    private final StockRecordDao recordDao = new StockRecordDao();
    private final ProductDao productDao = new ProductDao();

    public List<StockRecord> findAll() throws SQLException {
        return recordDao.findAll();
    }

    public List<StockRecord> search(String keyword) throws SQLException {
        return recordDao.search(keyword);
    }

    public void create(StockRecord record) throws SQLException {
        inTransaction(conn -> {
            applyStock(conn, record);
            recordDao.insert(conn, record);
        });
    }

    public void update(StockRecord oldRecord, StockRecord newRecord) throws SQLException {
        inTransaction(conn -> {
            revertStock(conn, oldRecord);
            applyStock(conn, newRecord);
            recordDao.update(conn, newRecord);
        });
    }

    public void delete(StockRecord record) throws SQLException {
        inTransaction(conn -> {
            revertStock(conn, record);
            recordDao.deleteById(conn, record.getRecordId());
        });
    }

    // 已完成的记录才影响库存
    private void applyStock(Connection conn, StockRecord record) throws SQLException {
        if (record.getState() != StockRecordStateEnum.FINISH) {
            return;
        }
        Product product = productDao.findById(conn, record.getProductId());
        if (product == null) {
            throw new IllegalStateException("商品不存在，无法更新库存：" + record.getProductId());
        }
        product.updateStock(record);
        productDao.update(conn, product);
    }

    // 编辑、删除前先撤销原记录对库存的影响
    private void revertStock(Connection conn, StockRecord record) throws SQLException {
        if (record.getState() != StockRecordStateEnum.FINISH) {
            return;
        }
        Product product = productDao.findById(conn, record.getProductId());
        if (product == null) {
            throw new IllegalStateException("商品不存在，无法回滚库存：" + record.getProductId());
        }
        product.updateStock(reverse(record));
        productDao.update(conn, product);
    }

    // 生成方向相反、数量相同的记录，用于抵消原记录
    private StockRecord reverse(StockRecord record) {
        StockRecordCapacityEnum capacity = record.getRecordCapacity();
        if (capacity == null) {
            throw new IllegalStateException("记录类型为空，无法回滚库存");
        }
        try {
            if (capacity == StockRecordCapacityEnum.IN) {
                return new StockRecord_Out(record.getSupplierId(), record.getRecordId(), record.getProductId(),
                        record.getDate(), record.getSinglePrice(), record.getAmount(), StockRecordStateEnum.FINISH);
            }
            return new StockRecord_In(record.getSupplierId(), record.getRecordId(), record.getProductId(),
                    record.getDate(), record.getSinglePrice(), record.getAmount(), StockRecordStateEnum.FINISH);
        } catch (DoubleException e) {
            throw new IllegalStateException("数量不合法，无法回滚库存：" + record.getAmount(), e);
        }
    }

    private void inTransaction(SqlWork work) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                work.run(conn);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommit);
            }
        }
    }

    @FunctionalInterface
    private interface SqlWork {
        void run(Connection conn) throws SQLException;
    }
}
