package com.mct.dms.dto;

import java.util.List;


public class TableEntityDto {


    private Long id;
    private String tableName;
    private String tableTitle;
    private List<TableQuestionDto> tableQuestions;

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

    public List<TableQuestionDto> getTableQuestions() {
        return tableQuestions;
    }

    public void setTableQuestions(List<TableQuestionDto> tableQuestions) {
        this.tableQuestions = tableQuestions;
    }

    public TableEntityDto(Long id, String tableName, String tableTitle, List<TableQuestionDto> tableQuestions) {
        this.id = id;
        this.tableName = tableName;
        this.tableTitle = tableTitle;
        this.tableQuestions = tableQuestions;
    }

    public TableEntityDto() {
    }

    @Override
    public String toString() {
        return "TableEntityDto{" +
                "id=" + id +
                ", tableName='" + tableName + '\'' +
                ", tableTitle='" + tableTitle + '\'' +
                ", tableQuestions=" + tableQuestions +
                '}';
    }
}
