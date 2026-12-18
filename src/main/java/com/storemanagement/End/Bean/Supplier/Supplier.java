package com.storemanagement.End.Bean.Supplier;

import com.storemanagement.End.Bean.Product.ProductCapacityEnum;
import com.storemanagement.End.Exception.DateException;
import com.storemanagement.End.Exception.DecimalException;
import com.storemanagement.End.Exception.DoubleException;
import com.storemanagement.End.Exception.IntException;

import java.math.BigDecimal;

public abstract class Supplier {
    /*
    * 供应商：系统服务对象。
    * 属性： 供应商ID（唯一标识）、名称、类型（生产商/批发商/经销商）、供货品类数、最大供货额度。
    * */
    private String supplierId;
    private String supplierName;
    private SupplierCapacityEnum supplierCapacity;
    private int quantity;
    private BigDecimal maxAmount;

    public Supplier() {
    }

    public Supplier(String supplierId, String supplierName, int quantity, BigDecimal maxAmount)
    throws IntException, DecimalException
    {
        this.supplierId = supplierId;
        this.supplierName = supplierName;
//        this.supplierCapacity = supplierCapacity;
        this.quantity = quantity;
        this.maxAmount = maxAmount;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getMaxAmount() {
        return maxAmount;
    }

    public void setMaxAmount(BigDecimal maxAmount) {
        this.maxAmount = maxAmount;
    }

    //Enum类
    public void setSupplierCapacity(SupplierCapacityEnum supplierCapacity) {
        this.supplierCapacity = supplierCapacity;
    }

    public void setSupplierCapacity(String capacity){
        switch (capacity) {
            case "生产商" -> this.supplierCapacity = SupplierCapacityEnum.PRODUCE;
            case "零售商" -> this.supplierCapacity = SupplierCapacityEnum.DEALER;
            case "批发商" -> this.supplierCapacity = SupplierCapacityEnum.WHOLESALE;
            default -> this.supplierCapacity = SupplierCapacityEnum.PRODUCE;
        }
    }

    public SupplierCapacityEnum getSupplierCapacity() {
        return supplierCapacity;
    }

    public String getSupplierCapacityDescription(){
        return supplierCapacity.getDescription();
    }
}
