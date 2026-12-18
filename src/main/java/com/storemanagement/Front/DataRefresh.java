package com.storemanagement.Front;

import java.util.ArrayList;
import java.util.List;

// 页面间的数据刷新通知：进销存页面改动库存后，商品表格重新从数据库加载
public final class DataRefresh {

    private static final List<Runnable> PRODUCT_LISTENERS = new ArrayList<>();

    private DataRefresh() {
    }

    public static void addProductListener(Runnable listener) {
        PRODUCT_LISTENERS.add(listener);
    }

    public static void fireProductsChanged() {
        for (Runnable listener : PRODUCT_LISTENERS) {
            listener.run();
        }
    }
}
