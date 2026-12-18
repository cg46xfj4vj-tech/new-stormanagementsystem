package com.storemanagement.End.Bean.Product;

public enum ProductStateEnum {
    NORMAL("正常"),LOW("偏低"),NONE("缺货");

    private String description;

    ProductStateEnum(String description){
        this.description = description;
    }

    public String getDescription(){
        return description;
    }
}
