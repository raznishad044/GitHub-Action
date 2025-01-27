package com.mct.dms.Deserialixer;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mct.dms.entities.SectionEntity;

import java.io.IOException;
import java.util.List;

public class SectionDeserializer  extends JsonDeserializer<List<SectionEntity>> {


    @Override
    public List<SectionEntity> deserialize(JsonParser p, DeserializationContext ctxt)
            throws IOException, JsonProcessingException {
        ObjectMapper mapper = (ObjectMapper) p.getCodec();
        return mapper.readValue(p, mapper.getTypeFactory().constructCollectionType(List.class, SectionEntity.class));
    }
}
