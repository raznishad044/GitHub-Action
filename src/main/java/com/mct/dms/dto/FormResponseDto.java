package com.mct.dms.dto;
import java.util.List;
import java.util.Map;


public class FormResponseDto {

    private String formName;
    private List<String> columns;
    private List<Map<String, Object>> responses;
    private Map<String, List<Map<String, Object>>> sectionResponses;

    public String getFormName() {
        return formName;
    }

    public void setFormName(String formName) {
        this.formName = formName;
    }

    public List<String> getColumns() {
        return columns;
    }

    public void setColumns(List<String> columns) {
        this.columns = columns;
    }

    public List<Map<String, Object>> getResponses() {
        return responses;
    }

    public void setResponses(List<Map<String, Object>> responses) {
        this.responses = responses;
    }

    public Map<String, List<Map<String, Object>>> getSectionResponses() {
        return sectionResponses;
    }

    public void setSectionResponses(Map<String, List<Map<String, Object>>> sectionResponses) {
        this.sectionResponses = sectionResponses;
    }

    public FormResponseDto(String formName, List<String> columns, List<Map<String, Object>> responses, Map<String, List<Map<String, Object>>> sectionResponses) {
        this.formName = formName;
        this.columns = columns;
        this.responses = responses;
        this.sectionResponses = sectionResponses;
    }

    public FormResponseDto() {
    }

    @Override
    public String toString() {
        return "FormResponseDto{" +
                "formName='" + formName + '\'' +
                ", columns=" + columns +
                ", responses=" + responses +
                ", sectionResponses=" + sectionResponses +
                '}';
    }
}
