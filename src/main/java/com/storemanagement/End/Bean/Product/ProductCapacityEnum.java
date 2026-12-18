package com.storemanagement.End.Bean.Product;

public enum ProductCapacityEnum {
    FOOD("食品"),DAILY("日用"),TAAL("烟酒"),OTHER("其他");

    private final String Description;

    ProductCapacityEnum(String productEnumDescription){
        this.Description = productEnumDescription;
    }

    public String getDescription() {
        return Description;
    }
}
