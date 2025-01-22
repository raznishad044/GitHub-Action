package com.mct.dms.entities;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
<<<<<<< 7cafdb6645c0f62ef64110f6a2268c76a5a95b33
@Table(name = "documentEditUser", schema = "db")
=======
@Table(name="documentEditUser", schema="dmsStream")
>>>>>>> 618e08716f5cb227a31a42e7499da0287d753094
public class DocumentEditUser extends AbstractEntity {

    private static final Logger log = LoggerFactory.getLogger(DocumentEditUser.class);

    private String name;
    private String email;
    private Boolean favorite;
    @ManyToOne
    private Group group;
    @OneToOne
    private Permission permissions;
    //    @Column(columnDefinition = "CLOB")
    @ElementCollection
    @CollectionTable(name = "user_descriptions")
    private List<String> descriptions;
    private Boolean avatar;
    private String image;

}
