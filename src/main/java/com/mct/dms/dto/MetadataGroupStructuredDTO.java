package com.mct.dms.dto;


import java.util.List;


public class MetadataGroupStructuredDTO {
    private Long id;
    private String groupName;
    private String description;
    private List<LabelDTO> labels;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<LabelDTO> getLabels() {
        return labels;
    }

    public void setLabels(List<LabelDTO> labels) {
        this.labels = labels;
    }

    @Override
    public String toString() {
        return "MetadataGroupStructuredDTO{" +
                "id=" + id +
                ", groupName='" + groupName + '\'' +
                ", description='" + description + '\'' +
                ", labels=" + labels +
                '}';
    }

    public MetadataGroupStructuredDTO(Long id, String groupName, String description, List<LabelDTO> labels) {
        this.id = id;
        this.groupName = groupName;
        this.description = description;
        this.labels = labels;
    }

    public MetadataGroupStructuredDTO() {
    }


    public static class LabelDTO {
        private Long id;
        private String labelName;
        private List<TypeDTO> types;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getLabelName() {
            return labelName;
        }

        public void setLabelName(String labelName) {
            this.labelName = labelName;
        }

        public List<TypeDTO> getTypes() {
            return types;
        }

        public void setTypes(List<TypeDTO> types) {
            this.types = types;
        }

        public LabelDTO(Long id, String labelName, List<TypeDTO> types) {
            this.id = id;
            this.labelName = labelName;
            this.types = types;
        }

        @Override
        public String toString() {
            return "LabelDTO{" +
                    "id=" + id +
                    ", labelName='" + labelName + '\'' +
                    ", types=" + types +
                    '}';
        }

        public LabelDTO() {
        }


        public static class TypeDTO {
            private Long id;
            private String typeName;
            private List<ValueDTO> values;

            public Long getId() {
                return id;
            }

            public void setId(Long id) {
                this.id = id;
            }

            public String getTypeName() {
                return typeName;
            }

            public void setTypeName(String typeName) {
                this.typeName = typeName;
            }

            public List<ValueDTO> getValues() {
                return values;
            }

            public void setValues(List<ValueDTO> values) {
                this.values = values;
            }

            @Override
            public String toString() {
                return "TypeDTO{" +
                        "id=" + id +
                        ", typeName='" + typeName + '\'' +
                        ", values=" + values +
                        '}';
            }

            public TypeDTO() {
            }

            public TypeDTO(Long id, String typeName, List<ValueDTO> values) {
                this.id = id;
                this.typeName = typeName;
                this.values = values;
            }
        }
    }


    public static class ValueDTO {
        private Long id;
        private String value;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        public ValueDTO(Long id, String value) {
            this.id = id;
            this.value = value;
        }

        @Override
        public String toString() {
            return "ValueDTO{" +
                    "id=" + id +
                    ", value='" + value + '\'' +
                    '}';
        }

        public ValueDTO() {
        }
    }
}
