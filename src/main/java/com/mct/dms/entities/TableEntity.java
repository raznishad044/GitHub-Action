package com.mct.dms.entities;

import java.util.Date;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "tableEntity")
public class TableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Size(min = 3, max = 50, message = "TableName  must be between 3 and 8 characters.")
    private String tableName;


    @Size(min = 3, max = 50, message = "Table title  must be between 3 and 50 characters.")
    private String tableTitle;

    @ManyToOne
    @JoinColumn(name = "section_id")
  //  @JsonBackReference
    private SectionEntity sectionEntity;

    @OneToMany(mappedBy = "tableEntity")
 //   @JsonManagedReference
    private List<TableQuestion> tableQuestions;

    private Date createdDate;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getTableTitle() {
        return tableTitle;
    }

    public void setTableTitle(String tableTitle) {
        this.tableTitle = tableTitle;
    }

    public SectionEntity getSectionEntity() {
        return sectionEntity;
    }

    public void setSectionEntity(SectionEntity sectionEntity) {
        this.sectionEntity = sectionEntity;
    }

    public List<TableQuestion> getTableQuestions() {
        return tableQuestions;
    }

    public void setTableQuestions(List<TableQuestion> tableQuestions) {
        this.tableQuestions = tableQuestions;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public TableEntity(Long id, String tableName, String tableTitle, SectionEntity sectionEntity, List<TableQuestion> tableQuestions, Date createdDate) {
        this.id = id;
        this.tableName = tableName;
        this.tableTitle = tableTitle;
        this.sectionEntity = sectionEntity;
        this.tableQuestions = tableQuestions;
        this.createdDate = createdDate;
    }

    public TableEntity() {
    }

    @Override
    public String toString() {
        return "TableEntity{" +
                "id=" + id +
                ", tableName='" + tableName + '\'' +
                ", tableTitle='" + tableTitle + '\'' +
                ", sectionEntity=" + sectionEntity +
                ", tableQuestions=" + tableQuestions +
                ", createdDate=" + createdDate +
                '}';
    }
}
