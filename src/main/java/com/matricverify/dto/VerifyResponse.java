package com.matricverify.dto;

import java.util.UUID;

public class VerifyResponse {
    private boolean verified;
    private UUID certificateId;
    private String sha256;
    private Integer examYear;
    private String message;

    public VerifyResponse() {
    }

    public VerifyResponse(boolean verified, UUID certificateId, String sha256,
                          Integer examYear, String message) {
        this.verified = verified;
        this.certificateId = certificateId;
        this.sha256 = sha256;
        this.examYear = examYear;
        this.message = message;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public UUID getCertificateId() {
        return certificateId;
    }

    public void setCertificateId(UUID certificateId) {
        this.certificateId = certificateId;
    }

    public String getSha256() {
        return sha256;
    }

    public void setSha256(String sha256) {
        this.sha256 = sha256;
    }

    public Integer getExamYear() {
        return examYear;
    }

    public void setExamYear(Integer examYear) {
        this.examYear = examYear;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}