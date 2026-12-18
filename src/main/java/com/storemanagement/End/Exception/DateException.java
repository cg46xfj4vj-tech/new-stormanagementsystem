package com.storemanagement.End.Exception;

import java.sql.Date;

public class DateException extends RuntimeException {
    public DateException(Date date) {
        super("sql.Date 类型"+date+"不合法");
    }
}
