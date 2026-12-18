package com.storemanagement.End.Bean.Product;

import com.storemanagement.End.Bean.StockRecord.StockRecord;
import com.storemanagement.End.Bean.StockRecord.StockRecordCapacityEnum;
import com.storemanagement.End.Bean.StockRecord.StockRecordStateEnum;
import com.storemanagement.End.Exception.DecimalException;
import com.storemanagement.End.Exception.DoubleException;

import java.math.BigDecimal;

public class Product {
    /*
    * 商品： 系统核心资产。
    * 属性： 商品编号（唯一标识）、商品名称、分类、供应商、进价、售价、库存数量、是否缺货。
    * */

    //属性
    private String productId;
    private String productName;
    private ProductCapacityEnum productCapacity;
    private String supplierId;
    private BigDecimal purchasePrice;
    private BigDecimal SalePrice;
    private double productStock;
    private ProductStateEnum productState;
    private double StockLine;

   //构建
    public Product() {
    }

    public Product(String productId, String productName, String supplierId, BigDecimal purchasePrice, BigDecimal salePrice, double stock,ProductCapacityEnum capacity, ProductStateEnum state)
    throws DecimalException, DoubleException
    {
        this.productId = productId;
        this.productName = productName;
        this.supplierId = supplierId;
        this.purchasePrice = purchasePrice;
        this.SalePrice = salePrice;
        this.productStock = stock;
        this.productCapacity = capacity;
        this.productState = state;
        this.StockLine = stock/5;   //状态分界线
    }

    public Product(String productId, String productName, String supplierId, BigDecimal purchasePrice, BigDecimal salePrice, double stock,String capacity,String state)
            throws DecimalException, DoubleException
    {
        this.productId = productId;
        this.productName = productName;
        this.supplierId = supplierId;
        this.purchasePrice = purchasePrice;
        this.SalePrice = salePrice;
        this.productStock = stock;
        setProductCapacity(capacity);
        setProductState(state);
        this.StockLine = stock/5;   //状态分界线
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public BigDecimal getSalePrice() {
        return SalePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        SalePrice = salePrice;
    }

    public double getProductStock() {
        return productStock;
    }

    public void setProductStock(double productStock) {
        this.productStock = productStock;
    }

    public double getStockLine() {
        return StockLine;
    }

    public void setStockLine(double stockLine) {
        StockLine = stockLine;
    }

    //Enum枚举类的setter&getter
    //Capacity
    public ProductCapacityEnum getProductCapacity() {
        return productCapacity;
    }

    public void setProductCapacity(ProductCapacityEnum productCapacity) {
        this.productCapacity = productCapacity;
    }
    //通过生活语言设置 capacity
    public void setProductCapacity(String capacity){
        switch (capacity) {
            case "食品" -> this.productCapacity = ProductCapacityEnum.FOOD;
            case "日用" -> this.productCapacity = ProductCapacityEnum.DAILY;
            case "烟酒" -> this.productCapacity = ProductCapacityEnum.TAAL;
            default -> this.productCapacity = ProductCapacityEnum.OTHER;
        }
    }
    //State
    public ProductStateEnum getProductState() {
        return productState;
    }

    public void setProductState(ProductStateEnum productState) {
        this.productState = productState;
    }

    //通过生活语言设置 state
    public void setProductState(String state){
        switch (state) {
            case "正常" -> this.productState = ProductStateEnum.NORMAL;
            case "偏低" -> this.productState = ProductStateEnum.LOW;
            case "缺货" -> this.productState = ProductStateEnum.NONE;
            default -> this.productState = ProductStateEnum.NORMAL;
        }
    }

    //Enum 枚举类的描述的获取，方便判断
    public String getCapacityDescription(){
        return productCapacity.getDescription();
    }

    public String getStateDescription(){
        return productState.getDescription();
    }

    //行为
    //更新数量、状态
    public void updateStock(StockRecord stockRecord){
        //只有已完成的记录才影响库存
        if(stockRecord == null || stockRecord.getState() != StockRecordStateEnum.FINISH){
            return;
        }
        StockRecordCapacityEnum capacity = stockRecord.getRecordCapacity();
        double amount = stockRecord.getAmount();
        if(capacity == null || amount <= 0){
            return;
        }
        //进货
        if(capacity == StockRecordCapacityEnum.IN){
            setProductStock(getProductStock()+amount);
        }
        //销售，库存不足时拒绝
        else if(capacity == StockRecordCapacityEnum.OUT){
            if(getProductStock() < amount){
                throw new IllegalStateException("库存不足：当前库存 " + getProductStock() + "，本次需要 " + amount);
            }
            setProductStock(getProductStock()-amount);
        }
        else{
            return;
        }
        //根据库存与分界线刷新状态
        if(getProductStock() <= 0){
            setProductState(ProductStateEnum.NONE);
        }
        else if(getProductStock() >= getStockLine()){
            setProductState(ProductStateEnum.NORMAL);
        }
        else{
            setProductState(ProductStateEnum.LOW);
        }
    }


}
