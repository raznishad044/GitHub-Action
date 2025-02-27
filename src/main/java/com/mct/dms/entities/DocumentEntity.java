package com.mct.dms.entities;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;

import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.envers.Audited;
import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;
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
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name = "document")
@Audited(targetAuditMode = NOT_AUDITED)
@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@DynamicUpdate
public class DocumentEntity {

    private static final Logger log = LoggerFactory.getLogger(DocumentEntity.class);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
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
    private double version;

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

//    @ManyToOne
//    @JoinColumn(name = "current_acknowledger_id")
//    private User currentAcknowledger;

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

    @Column(name = "file_url")
    private String fileUrl;

    private String downloadedBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private LocalDateTime modifiedDate;

    @ManyToOne
    @JoinColumn(name = "manualWorkflow_id")
    private BaseWorkflow workflowId;


    @Column(name = "archived", nullable = false)
    @Audited
    private boolean archived = false; // New field to indicate if the document is archive

    public byte[] getContent() {
        return new byte[0];
    }

    public void setFileUrl(String fileUrl) {
    }
}
