package com.mct.dms.dto.digitalSignature;


public class DigitalSignatureDTO {

    private String filePath;
    private String signerName;
    private String publicKey;
    private Long documentId;
    private String email;
    private Long folderId;
    private Long userId;

    @Override
    public String toString() {
        return "DigitalSignatureDTO{" +
                "filePath='" + filePath + '\'' +
                ", signerName='" + signerName + '\'' +
                ", publicKey='" + publicKey + '\'' +
                ", documentId=" + documentId +
                ", email='" + email + '\'' +
                ", folderId=" + folderId +
                ", userId=" + userId +
                '}';
    }

    public DigitalSignatureDTO(String filePath, String signerName, String publicKey, Long documentId, String email, Long folderId, Long userId) {
        this.filePath = filePath;
        this.signerName = signerName;
        this.publicKey = publicKey;
        this.documentId = documentId;
        this.email = email;
        this.folderId = folderId;
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getSignerName() {
        return signerName;
    }

    public void setSignerName(String signerName) {
        this.signerName = signerName;
    }

    public String getPublicKey() {
        return publicKey;
    }

    public void setPublicKey(String publicKey) {
        this.publicKey = publicKey;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getFolderId() {
        return folderId;
    }

    public void setFolderId(Long folderId) {
        this.folderId = folderId;
    }

    public DigitalSignatureDTO(String filePath, String signerName, String publicKey, Long documentId, String email, Long folderId) {
        this.filePath = filePath;
        this.signerName = signerName;
        this.publicKey = publicKey;
        this.documentId = documentId;
        this.email = email;
        this.folderId = folderId;
    }

    public DigitalSignatureDTO() {
    }

}
