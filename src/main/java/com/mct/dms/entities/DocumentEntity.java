package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;

@Audited(targetAuditMode = NOT_AUDITED)
@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Table(
name = "document",
uniqueConstraints = @UniqueConstraint(columnNames = {"created_by", "file_path", "file_name"})
)

public class DocumentEntity {



    private static final Logger log = LoggerFactory.getLogger(DocumentEntity.class);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

  //  @Column(unique = true)
    private String fileName;

    private String filePath;


  // ManyToMany relationship with Department
    @ManyToMany
    @JoinTable(
            name = "document_department", // The name of the join table
            joinColumns = @JoinColumn(name = "document_id"), // Foreign key column for DocumentEntity
            inverseJoinColumns = @JoinColumn(name = "department_id") // Foreign key column for DepartmentEntity
    )
    @Column(nullable = true)
    private List<Department> assignToDepartments; // List of departments

    private String createdBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    //@JsonIgnore
    private LocalDateTime createdDate;

  private String encryptionKey;


  @ManyToOne
    @JoinColumn(name = "assign_to_owner_id", referencedColumnName = "id", nullable = true)
  @OnDelete(action = OnDeleteAction.SET_NULL)
    private User assignToOwner;

    private String keyword;

    private String comment;

    private String description;

    @Column(name = "version", precision = 3,scale = 1)
    private BigDecimal version;

    // ElementCollection to store user IDs for notifications
    @ElementCollection
    @Column(nullable = true)
    private List<Long> notifyUserIds; // List of users to notify

    @Lob
    @Column(name = "file_data", columnDefinition = "LONGBLOB")
    private byte[] fileData;  // Storing the file as a BLOB

    @OneToMany(mappedBy = "document", fetch = FetchType.LAZY,cascade = CascadeType.ALL,orphanRemoval = true)
    @JsonManagedReference
    private Set<PermissionForDocument> permissions;

    @ManyToOne(fetch = FetchType.LAZY,cascade =CascadeType.ALL)
    @JoinColumn(name = "initiator_id", nullable = true)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private User initiator;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private List<Approval> approvals;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private List<Review> reviews;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private List<Acknowledge> acknowleder;


    private String status;

    // New field to store the ID of the AutomationWorkflowTemplate
    @ManyToOne
    @JoinColumn(name = "workflow_template_id", nullable = true)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private AutomationWorkflowTemplate workflowTemplate;

    @JsonIgnore
     @NotAudited
    @OneToMany(mappedBy = "document", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<MetadataValue> metadataValues;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "folder_id")
    @JsonBackReference
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Folder folder;

    @Column(name = "folder_path")
    private String folderPath;

    private String lastModifiedBy;

    private String downloadedBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private LocalDateTime modifiedDate;

    @ManyToOne
    @JoinColumn(name = "manualWorkflow_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private BaseWorkflow workflowId;

    @Column(name = "is_encrypted")
    private boolean isEncrypted = false;

  private boolean signed;


  // New fields
  @ManyToOne
  @JoinColumn(name = "user_id", nullable = true)
  @OnDelete(action = OnDeleteAction.SET_NULL)
  private User user;

  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
  private LocalDateTime uploadDate;


  @ManyToOne
  @JoinColumn(name = "original_document_id")
  @OnDelete(action = OnDeleteAction.SET_NULL)
  private DocumentEntity originalDocument;



  @Column(name = "archived", nullable = true)
  @Audited
  private boolean archived = false; // New field to indicate if the document is archive

  // NEW: Store document hash to prevent tampering
  private String documentHash;

  public DocumentEntity(Long id) {
    this.id = id;
  }

  public String getDocumentHash() {
    return documentHash;
  }

  public void setDocumentHash(String documentHash) {
    this.documentHash = documentHash;
  }

  public DocumentEntity() {

  }

  public byte[] getContent() {
    return new byte[0];
  }
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
  public LocalDateTime documentArchievedDate;

    public boolean isEncrypted() {
      return isEncrypted;
  }

  public void setEncrypted(boolean encrypted) {
      isEncrypted = encrypted;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public LocalDateTime getUploadDate() {
    return uploadDate;
  }

  public void setUploadDate(LocalDateTime uploadDate) {
    this.uploadDate = uploadDate;
  }



  public boolean isSigned() {
    return signed;
  }

  public void setSigned(boolean signed) {
    this.signed = signed;
  }

  public DocumentEntity getOriginalDocument() {
    return originalDocument;
  }

  public void setOriginalDocument(DocumentEntity originalDocument) {
    this.originalDocument = originalDocument;
  }

  public String getEncryptionKey() {
    return encryptionKey;
  }

  public void setEncryptionKey(String encryptionKey) {
    this.encryptionKey = encryptionKey;
  }



  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getFileName() {
    return fileName;
  }

  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

  public String getFilePath() {
    return filePath;
  }

  public void setFilePath(String filePath) {
    this.filePath = filePath;
  }

  public List<Department> getAssignToDepartments() {
    return assignToDepartments;
  }

  public void setAssignToDepartments(List<Department> assignToDepartments) {
    this.assignToDepartments = assignToDepartments;
  }

  public String getCreatedBy() {
    return createdBy;
  }

  public void setCreatedBy(String createdBy) {
    this.createdBy = createdBy;
  }

  public User getAssignToOwner() {
    return assignToOwner;
  }

  public void setAssignToOwner(User assignToOwner) {
    this.assignToOwner = assignToOwner;
  }

  public String getKeyword() {
    return keyword;
  }

  public void setKeyword(String keyword) {
    this.keyword = keyword;
  }

  public String getComment() {
    return comment;
  }

  public void setComment(String comment) {
    this.comment = comment;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public BigDecimal getVersion() {
    return version;
  }

  public void setVersion(BigDecimal version) {
    this.version = version;
  }

  public List<Long> getNotifyUserIds() {
    return notifyUserIds;
  }

  public void setNotifyUserIds(List<Long> notifyUserIds) {
    this.notifyUserIds = notifyUserIds;
  }

  public byte[] getFileData() {
    return fileData;
  }

  public void setFileData(byte[] fileData) {
    this.fileData = fileData;
  }

  public Set<PermissionForDocument> getPermissions() {
    return permissions;
  }

  public void setPermissions(Set<PermissionForDocument> permissions) {
    this.permissions = permissions;
  }

  public User getInitiator() {
    return initiator;
  }

  public void setInitiator(User initiator) {
    this.initiator = initiator;
  }

  public List<Approval> getApprovals() {
    return approvals;
  }

  public void setApprovals(List<Approval> approvals) {
    this.approvals = approvals;
  }

  public List<Review> getReviews() {
    return reviews;
  }

  public void setReviews(List<Review> reviews) {
    this.reviews = reviews;
  }

  public List<Acknowledge> getAcknowleder() {
    return acknowleder;
  }

  public void setAcknowleder(List<Acknowledge> acknowleder) {
    this.acknowleder = acknowleder;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public AutomationWorkflowTemplate getWorkflowTemplate() {
    return workflowTemplate;
  }

  public void setWorkflowTemplate(AutomationWorkflowTemplate workflowTemplate) {
    this.workflowTemplate = workflowTemplate;
  }

  public List<MetadataValue> getMetadataValues() {
    return metadataValues;
  }

  public void setMetadataValues(List<MetadataValue> metadataValues) {
    this.metadataValues = metadataValues;
  }

  public Folder getFolder() {
    return folder;
  }

  public void setFolder(Folder folder) {
    this.folder = folder;
  }

  public String getFolderPath() {
    return folderPath;
  }

  public void setFolderPath(String folderPath) {
    this.folderPath = folderPath;
  }

  public String getLastModifiedBy() {
    return lastModifiedBy;
  }

  public void setLastModifiedBy(String lastModifiedBy) {
    this.lastModifiedBy = lastModifiedBy;
  }

  public String getDownloadedBy() {
    return downloadedBy;
  }

  public void setDownloadedBy(String downloadedBy) {
    this.downloadedBy = downloadedBy;
  }

  public LocalDateTime getModifiedDate() {
    return modifiedDate;
  }

  public void setModifiedDate(LocalDateTime modifiedDate) {
    this.modifiedDate = modifiedDate;
  }

  public BaseWorkflow getWorkflowId() {
    return workflowId;
  }

  public void setWorkflowId(BaseWorkflow workflowId) {
    this.workflowId = workflowId;
  }

  public boolean isArchived() {
    return archived;
  }

  public void setArchived(boolean archived) {
    this.archived = archived;
  }

  public LocalDateTime getDocumentArchievedDate() {
    return documentArchievedDate;
  }

  public void setDocumentArchievedDate(LocalDateTime documentArchievedDate) {
    this.documentArchievedDate = documentArchievedDate;
  }





}
