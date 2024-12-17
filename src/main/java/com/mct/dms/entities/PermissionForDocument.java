// package com.mct.dms.entities;

// import jakarta.persistence.Column;
// import jakarta.persistence.Entity;
// import jakarta.persistence.EnumType;
// import jakarta.persistence.Enumerated;
// import jakarta.persistence.FetchType;
// import jakarta.persistence.GeneratedValue;
// import jakarta.persistence.GenerationType;
// import jakarta.persistence.Id;
// import jakarta.persistence.JoinColumn;
// import jakarta.persistence.ManyToOne;
// import jakarta.persistence.Table;
// import lombok.Getter;
// import lombok.Setter;



// @Entity
// @Table(name = "permissions",schema="dmsdb")
// @Getter
// @Setter
// public class PermissionForDocument {


//         @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     private Integer id;

//     @ManyToOne(fetch = FetchType.EAGER)
//     // @JsonBackReference
//     @JoinColumn(name = "document_id", referencedColumnName = "id", nullable = false)
//     private DocumentEntity document; // The document this permission is for

//     @ManyToOne(fetch = FetchType.EAGER)
//     @JoinColumn(name = "department_id", referencedColumnName = "id", nullable = false)
//    // @JsonBackReference
//     private Department department; // Department associated with the permission

//     @ManyToOne(fetch = FetchType.EAGER)
//    // @JsonBackReference
//     @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
//     private User user; // User associated with the permission

   
//     @Enumerated(EnumType.STRING)
//     @Column(name = "roles", nullable = false)
//     private Roles roles;

//     @Column(name = "can_read", nullable = false)
//     private Boolean canRead;

//     @Column(name = "can_write", nullable = false)
//     private Boolean canWrite;

//     @Column(name = "can_edit", nullable = false)
//     private Boolean canEdit;

//     @Column(name = "can_download", nullable = false)
//     private Boolean canDownload;

//     @Column(name = "can_delete", nullable = false)
//     private Boolean canDelete;




// }
