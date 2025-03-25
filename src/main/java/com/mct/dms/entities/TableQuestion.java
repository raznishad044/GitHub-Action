package com.mct.dms.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "table_question")
public class TableQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Size(min = 3, max = 200, message = "Ques  must be between 3 and 50 characters.")
    private String questions;

    @ManyToOne
    @JoinColumn(name = "table_entity_id")
    private TableEntity tableEntity;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuestions() {
        return questions;
    }

    public void setQuestions(String questions) {
        this.questions = questions;
    }

    public TableEntity getTableEntity() {
        return tableEntity;
    }

    public void setTableEntity(TableEntity tableEntity) {
        this.tableEntity = tableEntity;
    }

    public TableQuestion(Long id, String questions, TableEntity tableEntity) {
        this.id = id;
        this.questions = questions;
        this.tableEntity = tableEntity;
    }

    public TableQuestion() {
    }

    @Override
    public String toString() {
        return "TableQuestion{" +
                "id=" + id +
                ", questions='" + questions + '\'' +
                ", tableEntity=" + tableEntity +
                '}';
    }
}
