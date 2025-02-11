package com.mct.dms.custmDeserializer;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.mct.dms.entities.MetadataType;

import java.io.IOException;
import java.lang.reflect.Type;

public class MetadataTypeEnumDeserializer extends JsonDeserializer<MetadataType.TypeEnum> {



    @Override
    public MetadataType.TypeEnum deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getValueAsString();
        if (value != null) {
            try {
                return MetadataType.TypeEnum.valueOf(value.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new JsonMappingException(p, "Invalid metadata type: " + value);
            }
        }
        return null;
    }
        }

