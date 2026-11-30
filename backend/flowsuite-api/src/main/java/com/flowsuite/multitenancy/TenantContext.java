package com.flowsuite.multitenancy;

public final class TenantContext {

  private static final ThreadLocal<Long> CURRENT = new ThreadLocal<>();

  public static void set(Long organizationId) {
    CURRENT.set(organizationId);
  }

  public static Long get() {
    return CURRENT.get();
  }

  public static void clear() {
    CURRENT.remove();
  }
}
