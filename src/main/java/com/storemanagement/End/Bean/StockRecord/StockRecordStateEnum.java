package com.storemanagement.End.Bean.StockRecord;

public enum StockRecordStateEnum {
    WAITING("未完成"),FINISH("已完成");

    private String description;

    StockRecordStateEnum(String description){
        this.description = description;
    }
    public String getDescription(){
        return description;
    }
}
