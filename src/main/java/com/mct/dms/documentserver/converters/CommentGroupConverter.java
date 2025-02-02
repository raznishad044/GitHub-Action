package com.mct.dms.documentserver.converters;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mct.dms.documentserver.models.filemodel.CommentGroup;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Converter(autoApply = true)
public class CommentGroupConverter implements AttributeConverter<CommentGroup ,String> {

    private static final ObjectMapper objectMapper=new ObjectMapper();


    @Override
    public String convertToDatabaseColumn(CommentGroup commentGroup) {
        try {


            return commentGroup == null ? null : objectMapper.writeValueAsString(commentGroup);
        } catch (JsonProcessingException e){
            log.error("Error in converting comment group",e);

            return null;
        }
    }

    @Override
    public CommentGroup convertToEntityAttribute(String dbData) {


        try {
            return dbData == null ? null : objectMapper.readValue(dbData,CommentGroup.class);

        }catch (JsonProcessingException e){
            log.error(" Error converting JSON string to CommentGroup",e);
            return null;
        }

    }
}
