package com.carrental.branch.entity;

public enum BranchStatus {
    ACTIVE(1),
    INACTIVE(2);

    private final int code;

    BranchStatus(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static BranchStatus fromCode(Integer code) {
        if (code == null) {
            return ACTIVE;
        }
        for (BranchStatus status : BranchStatus.values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown BranchStatus code: " + code);
    }

    public static BranchStatus fromString(String name) {
        if (name == null) {
            return ACTIVE;
        }
        try {
            int code = Integer.parseInt(name);
            return fromCode(code);
        } catch (NumberFormatException e) {
            for (BranchStatus status : BranchStatus.values()) {
                if (status.name().equalsIgnoreCase(name)) {
                    return status;
                }
            }
        }
        return ACTIVE;
    }
}
