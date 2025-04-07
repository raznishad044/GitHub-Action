package com.mct.dms.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "table_question")
public class TableQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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
