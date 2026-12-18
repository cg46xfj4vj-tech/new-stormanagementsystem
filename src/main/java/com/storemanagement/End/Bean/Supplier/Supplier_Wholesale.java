package com.storemanagement.End.Bean.Supplier;

import com.storemanagement.End.Exception.DecimalException;
import com.storemanagement.End.Exception.IntException;

import java.math.BigDecimal;

public class Supplier_Wholesale extends Supplier{
    public Supplier_Wholesale() {
    }

    public Supplier_Wholesale(String supplierId, String supplierName, int quantity, BigDecimal maxAmount)
    throws IntException, DecimalException
    {
        super(supplierId, supplierName, quantity, maxAmount);
        super.setSupplierCapacity(SupplierCapacityEnum.WHOLESALE);
    }
}
