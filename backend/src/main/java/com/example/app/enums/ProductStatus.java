package com.example.app.enums;

public enum ProductStatus {

    ON_SALE(1, "在售"),
    SOLD_OUT(2, "已售出");

    private Integer code;
    private String description;

    ProductStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static ProductStatus fromCode(Integer code) {
        for (ProductStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}