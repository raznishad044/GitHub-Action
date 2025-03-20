package com.mct.dms.requestDto;

public class ForwordDocumentRequest {

    private Long documentId;
    private Long senderUserId;
    private Long receiverUserId;

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public Long getSenderUserId() {
        return senderUserId;
    }

    public void setSenderUserId(Long senderUserId) {
        this.senderUserId = senderUserId;
    }

    public Long getReceiverUserId() {
        return receiverUserId;
    }

    public void setReceiverUserId(Long receiverUserId) {
        this.receiverUserId = receiverUserId;
    }

    public ForwordDocumentRequest(Long documentId, Long senderUserId, Long receiverUserId) {
        this.documentId = documentId;
        this.senderUserId = senderUserId;
        this.receiverUserId = receiverUserId;
    }

    @Override
    public String toString() {
        return "ForwordDocumentRequest{" +
                "documentId=" + documentId +
                ", senderUserId=" + senderUserId +
                ", receiverUserId=" + receiverUserId +
                '}';
    }

    public ForwordDocumentRequest() {
    }
}
