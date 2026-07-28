package com.carrental.auth.entity;

public enum PlanTier {
    FREE(1),
    BASIC(2),
    PRO(3),
    ENTERPRISE(4);

    private final int code;

    PlanTier(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static PlanTier fromCode(Integer code) {
        if (code == null) {
            return FREE;
        }
        for (PlanTier tier : PlanTier.values()) {
            if (tier.getCode() == code) {
                return tier;
            }
        }
        throw new IllegalArgumentException("Unknown PlanTier code: " + code);
    }

    public static PlanTier fromString(String val) {
        if (val == null) {
            return FREE;
        }
        try {
            int code = Integer.parseInt(val);
            return fromCode(code);
        } catch (NumberFormatException e) {
            for (PlanTier tier : PlanTier.values()) {
                if (tier.name().equalsIgnoreCase(val)) {
                    return tier;
                }
            }
        }
        return FREE;
    }
}
