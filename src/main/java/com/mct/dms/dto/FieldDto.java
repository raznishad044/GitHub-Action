package com.mct.dms.dto;

import java.util.List;


public class FieldDto {

    private Long id;
    private String question;
    private String type;
    private List<String> options;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public FieldDto(Long id, String question, String type, List<String> options) {
        this.id = id;
        this.question = question;
        this.type = type;
        this.options = options;
    }

    public FieldDto() {
    }

    @Override
    public String toString() {
        return "FieldDto{" +
                "id=" + id +
                ", question='" + question + '\'' +
                ", type='" + type + '\'' +
                ", options=" + options +
                '}';
    }
}
