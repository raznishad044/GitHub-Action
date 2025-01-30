package com.mct.dms.dto;

import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class TableEntityDto {


    private Long id;
    private String tableName;
    private String tableTitle;
    private List<TableQuestionDto> tableQuestions;

}
