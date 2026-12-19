package com.sky.utils;

public class ThreadLocalUtil {

    private static final ThreadLocal<Object> threadLocal =new ThreadLocal<>();

    public static Object getValue() {
        return threadLocal.get();
    }

    public static void setValue(Object obj) {
        threadLocal.set(obj);
    }
}
