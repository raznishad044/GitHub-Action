package com.mct.dms.entities;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import org.hibernate.envers.Audited;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonFormat;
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

import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name = "document")
@Audited(targetAuditMode = NOT_AUDITED)
@Entity
public class DocumentEntity {

    private static final Logger log = LoggerFactory.getLogger(DocumentEntity.class);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String fileName;

    private String filePath;

    @ManyToMany
    @JoinTable(
            name = "document_department",
            joinColumns = @JoinColumn(name = "document_id"),
            inverseJoinColumns = @JoinColumn(name = "department_id")
    )
    @Column(nullable = true)
    private List<Department> assignToDepartments;

    private String createdBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdDate;

    @ManyToOne
    @JoinColumn(name = "assign_to_owner_id", referencedColumnName = "id", nullable = true)
    private User assignToOwner;

    private String keyword;
    private String comment;
    private String description;
    private double version;

    @ElementCollection
    @Column(nullable = true)
    private List<Long> notifyUserIds;

    @Lob
    @Column(name = "file_data", columnDefinition = "LONGBLOB")
    private byte[] fileData;

    @OneToMany(mappedBy = "document", fetch = FetchType.LAZY)
    @JsonManagedReference
    private Set<PermissionForDocument> permissions;

    @ManyToOne
    @JoinColumn(name = "current_acknowledger_id")
    private User currentAcknowledger;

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

    @ManyToOne
    @JoinColumn(name = "workflow_template_id", nullable = true)
    private AutomationWorkflowTemplate workflowTemplate;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL)
    private List<MetadataValue> metadataValues = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "folder_id")
    private Folder folder;

    @Column(name = "folder_path")
    private String folderPath;

    private String lastModifiedBy;
    private String downloadedBy;

    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;
}

