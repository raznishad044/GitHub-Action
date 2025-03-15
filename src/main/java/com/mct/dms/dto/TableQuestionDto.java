package com.mct.dms.dto;




public class TableQuestionDto {

    private Long id;
    private String questions;

    public TableQuestionDto(Long id, String questions) {
        this.id = id;
        this.questions = questions;
    }

    public TableQuestionDto() {
    }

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

    @Override
    public String toString() {
        return "TableQuestionDto{" +
                "id=" + id +
                ", questions='" + questions + '\'' +
                '}';
    }
}
