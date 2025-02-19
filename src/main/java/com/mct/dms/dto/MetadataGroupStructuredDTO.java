package com.mct.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MetadataGroupStructuredDTO {
    private Long id;
    private String groupName;
    private String description;
    private List<LabelDTO> labels;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LabelDTO {
        private Long id;
        private String labelName;
        private List<TypeDTO> types;

        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public static class TypeDTO {
            private Long id;
            private String typeName;
            private List<ValueDTO> values;
        }
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ValueDTO {
        private Long id;
        private String value;
    }
}
