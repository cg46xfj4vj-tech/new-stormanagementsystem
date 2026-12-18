package com.storemanagement.End.Exception;

public class IntException extends Exception {
    public IntException(int num) {
        super("int 类型"+num+"不合法");
    }
}
