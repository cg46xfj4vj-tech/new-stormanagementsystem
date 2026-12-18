package com.storemanagement.End.Exception;

public class DoubleException extends Exception {
    public DoubleException(double num) {
        super("double 类型"+num+"不合法");
    }
}
