package com.mct.dms.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;
import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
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

    @ManyToOne
    @JoinColumn(name = "assign_to_owner_id", referencedColumnName = "id", nullable = true)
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

    private String status;

    // New field to store the ID of the AutomationWorkflowTemplate
    @ManyToOne
    @JoinColumn(name = "workflow_template_id", nullable = true)
    private AutomationWorkflowTemplate workflowTemplate;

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

  // New fields
  @ManyToOne
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
  private Date uploadDate;



  @Column(name = "archived", nullable = false)
    @Audited
    private boolean archived = false; // New field to indicate if the document is archive

    public byte[] getContent() {
        return new byte[0];
    }
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    public Date documentArchievedDate;
}
