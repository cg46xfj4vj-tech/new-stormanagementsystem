package com.storemanagement.End.Bean.Supplier;

import com.storemanagement.End.Exception.DecimalException;
import com.storemanagement.End.Exception.IntException;

import java.math.BigDecimal;

public class Supplier_Dealer extends Supplier{
    public Supplier_Dealer() {
    }

    public Supplier_Dealer(String supplierId, String supplierName, int quantity, BigDecimal maxAmount)
    throws IntException, DecimalException
    {
        super(supplierId, supplierName, quantity, maxAmount);
        super.setSupplierCapacity(SupplierCapacityEnum.DEALER);
    }
}
