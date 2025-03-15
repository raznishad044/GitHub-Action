package com.mct.dms.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;


@Entity
@Table(name = "document_links")
public class DocumentLinkEntity {

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "document_id", nullable = false)
    private DocumentEntity document;

    @ManyToOne
    @JoinColumn(name = "linked_document_id", nullable = false)
    private DocumentEntity linkedDocument;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // Constructors, Getters, Setters
    public DocumentLinkEntity() {}

    public DocumentLinkEntity(DocumentEntity document, DocumentEntity linkedDocument) {
        this.document = document;
        this.linkedDocument = linkedDocument;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DocumentEntity getDocument() {
        return document;
    }

    public void setDocument(DocumentEntity document) {
        this.document = document;
    }

    public DocumentEntity getLinkedDocument() {
        return linkedDocument;
    }

    public void setLinkedDocument(DocumentEntity linkedDocument) {
        this.linkedDocument = linkedDocument;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "DocumentLinkEntity{" +
                "id=" + id +
                ", document=" + document +
                ", linkedDocument=" + linkedDocument +
                ", createdAt=" + createdAt +
                '}';
    }
}
