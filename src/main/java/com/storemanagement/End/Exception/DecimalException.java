package com.storemanagement.End.Exception;

import java.math.BigDecimal;

public class DecimalException extends RuntimeException {
    public DecimalException(BigDecimal num) {
        super("BigDecimal 类型"+num+"不合法");
    }
}
