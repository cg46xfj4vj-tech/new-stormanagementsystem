package com.storemanagement.End.Bean.StockRecord;

import com.storemanagement.End.Exception.DateException;
import com.storemanagement.End.Exception.DecimalException;
import com.storemanagement.End.Exception.DoubleException;

import java.math.BigDecimal;
import java.sql.Date;

public abstract class StockRecord {
    /*
    * 进销存记录： 关键业务纽带，连接商品与供应商。
    * 属性： 记录ID、关联的供应商、关联的商品、进货或销售日期、单价、数量、状态（待入库/已入库/已售出）。
    * */
    private String recordId;
    private String supplierId;
    private String productId;
    private Date date;
    private StockRecordCapacityEnum recordCapacity;
    private BigDecimal singlePrice;
    private double amount;
    private StockRecordStateEnum state;

    public StockRecord() {
    }

    public StockRecord(String supplierId, String recordId, String productId, Date date, BigDecimal singlePrice, double amount)
    throws DateException, DecimalException, DoubleException
    {
        this.supplierId = supplierId;
        this.recordId = recordId;
        this.productId = productId;
        this.date = date;
        this.singlePrice = singlePrice;
        this.amount = amount;
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public BigDecimal getSinglePrice() {
        return singlePrice;
    }

    public void setSinglePrice(BigDecimal singlePrice) {
        this.singlePrice = singlePrice;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    //Enum类
    public StockRecordCapacityEnum getRecordCapacity() {
        return recordCapacity;
    }

    public void setRecordCapacity(StockRecordCapacityEnum recordCapacity) {
        this.recordCapacity = recordCapacity;
    }

    public void setRecordCapacity(String recordCapacity){
        switch(recordCapacity){
            case "进货" -> this.recordCapacity = StockRecordCapacityEnum.IN;
            case "销售" -> this.recordCapacity = StockRecordCapacityEnum.OUT;
            default -> this.recordCapacity = StockRecordCapacityEnum.IN;
        }
    }

    public StockRecordStateEnum getState() {
        return state;
    }

    public void setState(StockRecordStateEnum state) {
        this.state = state;
    }

    public void setState(String state){
        switch (state){
            case "未完成" -> this.state = StockRecordStateEnum.WAITING;
            case "已完成" -> this.state = StockRecordStateEnum.FINISH;
            default -> this.state = StockRecordStateEnum.WAITING;
        }
    }

    public String getRecordCapacityDescription(){
        return recordCapacity.getDescription();
    }

    public String getStateDescription(){
        return state.getDescription();
    }
}
