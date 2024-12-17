package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "app_user", schema = "dmsdb")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String email;

    // @OneToMany(mappedBy = "app_user", fetch = FetchType.LAZY)
    // @JsonManagedReference // Prevent the department from serializing the related PermissionForDocument
    // private Set<PermissionForDocument> permissions;

   public User()
   {

   }

//    public Set<PermissionForDocument> getPermissions() {
//     return permissions;
// }

public User(Long id, String email) {
    this.id = id;
    this.email = email;
}



    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // public void setPermissions(Set<PermissionForDocument> permissions) {
    //     this.permissions = permissions;
    // }



    


}
