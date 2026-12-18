package com.storemanagement.End.Bean.StockRecord;

import com.storemanagement.End.Exception.DateException;
import com.storemanagement.End.Exception.DecimalException;
import com.storemanagement.End.Exception.DoubleException;

import java.math.BigDecimal;
import java.sql.Date;

public class StockRecord_In extends StockRecord{
    public StockRecord_In() {
    }

    public StockRecord_In(String supplierId, String recordId, String productId, Date date, BigDecimal singlePrice, double amount,StockRecordStateEnum state)
    throws DateException, DecimalException, DoubleException
    {
        super(supplierId, recordId, productId, date, singlePrice, amount);
        super.setRecordCapacity(StockRecordCapacityEnum.IN);
        super.setState(state);
    }

    public StockRecord_In(String supplierId, String recordId, String productId, Date date, BigDecimal singlePrice, double amount,String state)
    throws DateException, DecimalException, DoubleException
    {
        super(supplierId, recordId, productId, date, singlePrice, amount);
        super.setRecordCapacity(StockRecordCapacityEnum.IN);
        super.setState(state);
    }
}
