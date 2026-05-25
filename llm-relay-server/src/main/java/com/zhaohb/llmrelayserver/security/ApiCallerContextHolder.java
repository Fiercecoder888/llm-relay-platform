package com.zhaohb.llmrelayserver.security;

public final class ApiCallerContextHolder {
    private static final ThreadLocal<ApiCallerContext> HOLDER = new ThreadLocal<>();

    private ApiCallerContextHolder() {
    }

    public static void set(ApiCallerContext context) {
        HOLDER.set(context);
    }

    public static ApiCallerContext get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}

