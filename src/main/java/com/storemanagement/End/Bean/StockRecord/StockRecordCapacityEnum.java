package com.storemanagement.End.Bean.StockRecord;

public enum StockRecordCapacityEnum {
    IN("进货"),OUT("销售");

    private String description;

    StockRecordCapacityEnum(String description){
        this.description = description;
    }

    public String getDescription(){
        return this.description;
    }
}
