package com.storemanagement.End.Bean.Supplier;

public enum SupplierCapacityEnum {
    PRODUCE("生产商"),DEALER("零售商"),WHOLESALE("批发商");

    private String description;

    SupplierCapacityEnum(String description){
        this.description = description;
    }

    public String getDescription(){
        return description;
    }
}
