package com.storemanagement.End.Bean.StockRecord;

import com.storemanagement.End.Exception.DateException;
import com.storemanagement.End.Exception.DecimalException;
import com.storemanagement.End.Exception.DoubleException;

import java.math.BigDecimal;
import java.sql.Date;

public class StockRecord_Out extends StockRecord{
    public StockRecord_Out() {
    }

    public StockRecord_Out(String supplierId, String recordId, String productId, Date date, BigDecimal singlePrice, double amount,StockRecordStateEnum state)
    throws DateException, DecimalException, DoubleException
    {
        super(supplierId, recordId, productId, date, singlePrice, amount);
        super.setRecordCapacity(StockRecordCapacityEnum.OUT);
        super.setState(state);
    }

    public StockRecord_Out(String supplierId, String recordId, String productId, Date date, BigDecimal singlePrice, double amount,String state)
    throws DateException, DecimalException, DoubleException
    {
        super(supplierId, recordId, productId, date, singlePrice, amount);
        super.setRecordCapacity(StockRecordCapacityEnum.OUT);
        super.setState(state);
    }
}
