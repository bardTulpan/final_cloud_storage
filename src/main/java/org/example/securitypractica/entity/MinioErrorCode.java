package org.example.securitypractica.entity;

public enum MinioErrorCode {

    NO_SUCH_KEY("NoSuchKey");

    private final String code;

    MinioErrorCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static MinioErrorCode fromCode(String code) {
        for (MinioErrorCode error : values()) {
            if (error.code.equals(code)) {
                return error;
            }
        }
        return null;
    }
}