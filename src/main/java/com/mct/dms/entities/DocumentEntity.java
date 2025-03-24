package com.mct.dms.entities;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.envers.Audited;
import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;

import org.hibernate.envers.NotAudited;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Audited(targetAuditMode = NOT_AUDITED)
@Entity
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
    private Date createdDate;

  private String encryptionKey;

  public String getEncryptionKey() {
    return encryptionKey;
  }

  public void setEncryptionKey(String encryptionKey) {
    this.encryptionKey = encryptionKey;
  }

  @ManyToOne
    @JoinColumn(name = "assign_to_owner_id", referencedColumnName = "id", nullable = true)
    private User assignToOwner;

  @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
  @Size(min = 3, max = 100, message = "Keyword  must be between 3 and 100 characters.")
    private String keyword;

  @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
  @Size(min = 3, max = 100, message = "Comment  must be between 3 and 100 characters.")
    private String comment;

  @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
  @Size(min = 3, max = 100, message = "Comment  must be between 3 and 100 characters.")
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

    @OneToMany(mappedBy = "document", fetch = FetchType.LAZY)
    @JsonManagedReference // Prevent the department from serializing the related PermissionForDocument
    // Prevent the document from serializing the related PermissionForDocument
    private Set<PermissionForDocument> permissions;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "initiator_id", nullable = true)
    private User initiator;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Approval> approvals;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Review> reviews;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Acknowledge> acknowleder;

  @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    private String status;

    // New field to store the ID of the AutomationWorkflowTemplate
    @ManyToOne
    @JoinColumn(name = "workflow_template_id", nullable = true)
    private AutomationWorkflowTemplate workflowTemplate;

  @NotAudited
    @JsonIgnore
    @OneToMany(mappedBy = "document", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<MetadataValue> metadataValues;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "folder_id")
    @JsonBackReference
    private Folder folder;

    @Column(name = "folder_path")
    private String folderPath;

    private String lastModifiedBy;

    private String downloadedBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private Date modifiedDate;

    @ManyToOne
    @JoinColumn(name = "manualWorkflow_id")
    private BaseWorkflow workflowId;

    @Column(name = "is_encrypted")
    private boolean isEncrypted = false;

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

  public Date getUploadDate() {
    return uploadDate;
  }

  public void setUploadDate(Date uploadDate) {
    this.uploadDate = uploadDate;
  }

  // New fields
  @ManyToOne
  @JoinColumn(name = "user_id", nullable = true)
  private User user;

  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
  private Date uploadDate;



  @Column(name = "archived", nullable = true)
    @Audited
    private boolean archived = false; // New field to indicate if the document is archive

    public byte[] getContent() {
        return new byte[0];
    }
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    public Date documentArchievedDate;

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

  public Date getCreatedDate() {
    return createdDate;
  }

  public void setCreatedDate(Date createdDate) {
    this.createdDate = createdDate;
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

  public Date getModifiedDate() {
    return modifiedDate;
  }

  public void setModifiedDate(Date modifiedDate) {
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

  public Date getDocumentArchievedDate() {
    return documentArchievedDate;
  }

  public void setDocumentArchievedDate(Date documentArchievedDate) {
    this.documentArchievedDate = documentArchievedDate;
  }

  public DocumentEntity(Long id, String fileName, String filePath, List<Department> assignToDepartments, String createdBy, Date createdDate, User assignToOwner, String keyword, String comment, String description, BigDecimal version, List<Long> notifyUserIds, byte[] fileData, Set<PermissionForDocument> permissions, User initiator, List<Approval> approvals, List<Review> reviews, List<Acknowledge> acknowleder, String status, AutomationWorkflowTemplate workflowTemplate, List<MetadataValue> metadataValues, Folder folder, String folderPath, String lastModifiedBy, String downloadedBy, Date modifiedDate, BaseWorkflow workflowId, boolean archived, Date documentArchievedDate) {
    this.id = id;
    this.fileName = fileName;
    this.filePath = filePath;
    this.assignToDepartments = assignToDepartments;
    this.createdBy = createdBy;
    this.createdDate = createdDate;
    this.assignToOwner = assignToOwner;
    this.keyword = keyword;
    this.comment = comment;
    this.description = description;
    this.version = version;
    this.notifyUserIds = notifyUserIds;
    this.fileData = fileData;
    this.permissions = permissions;
    this.initiator = initiator;
    this.approvals = approvals;
    this.reviews = reviews;
    this.acknowleder = acknowleder;
    this.status = status;
    this.workflowTemplate = workflowTemplate;
    this.metadataValues = metadataValues;
    this.folder = folder;
    this.folderPath = folderPath;
    this.lastModifiedBy = lastModifiedBy;
    this.downloadedBy = downloadedBy;
    this.modifiedDate = modifiedDate;
    this.workflowId = workflowId;
    this.archived = archived;
    this.documentArchievedDate = documentArchievedDate;
  }

  public DocumentEntity() {
  }

  @Override
  public String toString() {
    return "DocumentEntity{" +
            "id=" + id +
            ", fileName='" + fileName + '\'' +
            ", filePath='" + filePath + '\'' +
            ", assignToDepartments=" + assignToDepartments +
            ", createdBy='" + createdBy + '\'' +
            ", createdDate=" + createdDate +
            ", assignToOwner=" + assignToOwner +
            ", keyword='" + keyword + '\'' +
            ", comment='" + comment + '\'' +
            ", description='" + description + '\'' +
            ", version=" + version +
            ", notifyUserIds=" + notifyUserIds +
            ", fileData=" + Arrays.toString(fileData) +
            ", permissions=" + permissions +
            ", initiator=" + initiator +
            ", approvals=" + approvals +
            ", reviews=" + reviews +
            ", acknowleder=" + acknowleder +
            ", status='" + status + '\'' +
            ", workflowTemplate=" + workflowTemplate +
            ", metadataValues=" + metadataValues +
            ", folder=" + folder +
            ", folderPath='" + folderPath + '\'' +
            ", lastModifiedBy='" + lastModifiedBy + '\'' +
            ", downloadedBy='" + downloadedBy + '\'' +
            ", modifiedDate=" + modifiedDate +
            ", workflowId=" + workflowId +
            ", archived=" + archived +
            ", documentArchievedDate=" + documentArchievedDate +
            '}';
  }
}
