package com.mct.dms.requestDto;

import java.util.List;

import lombok.*;

public class FieldRequest {

    private String question;
    private String type; // e.g., "textbox", "radio", "checkbox"
    private List<String> options; // Only for "radio" or "checkbox"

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

    public FieldRequest() {
    }

    public FieldRequest(String question, String type, List<String> options) {
        this.question = question;
        this.type = type;
        this.options = options;
    }

    @Override
    public String toString() {
        return "FieldRequest{" +
                "question='" + question + '\'' +
                ", type='" + type + '\'' +
                ", options=" + options +
                '}';
    }
}
