package com.mct.dms.requestDto;

import java.util.List;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

public class FormRequest {

    private String formName;
    private List<SectionRequest> sections;

    // Nested SectionRequest class
    public static class SectionRequest {
        private String title;
        private String heading;
        private String description;
        private List<FieldRequest> fields;
        private List<ImageRequest> images;

        // Getters and setters
        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getHeading() {
            return heading;
        }

        public void setHeading(String heading) {
            this.heading = heading;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public List<FieldRequest> getFields() {
            return fields;
        }

        public void setFields(List<FieldRequest> fields) {
            this.fields = fields;
        }

        public List<ImageRequest> getImages() {
            return images;
        }

        public void setImages(List<ImageRequest> images) {
            this.images = images;
        }

        // Nested FieldRequest class
        public static class FieldRequest {
            private String question;
            private String type;
            private List<String> options;

            // Getters and setters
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
        }

        // Nested ImageRequest class
      public static class ImageRequest {
            private String imageKey;
            private String imageTitle;
            private List<MultipartFile> imageFiles; // Change from List<String> to List<MultipartFile>

            // Getters and setters
            public String getImageKey() {
                return imageKey;
            }

            public void setImageKey(String imageKey) {
                this.imageKey = imageKey;
            }

            public String getImageTitle() {
                return imageTitle;
            }

            public void setImageTitle(String imageTitle) {
                this.imageTitle = imageTitle;
            }

            public List<MultipartFile> getImageFiles() {  // Update return type to List<MultipartFile>
                return imageFiles;
            }

            public void setImageFiles(List<MultipartFile> imageFiles) {  // Update parameter type to List<MultipartFile>
                this.imageFiles = imageFiles;
            }
        }
    }
    // Getters and setters for formName and sections
    public String getFormName() {
        return formName;
    }

    public void setFormName(String formName) {
        this.formName = formName;
    }

    public List<SectionRequest> getSections() {
        return sections;
    }

    public void setSections(List<SectionRequest> sections) {
        this.sections = sections;
    }

    public FormRequest(String formName, List<SectionRequest> sections) {
        this.formName = formName;
        this.sections = sections;
    }

    public FormRequest() {
    }

    @Override
    public String toString() {
        return "FormRequest{" +
                "formName='" + formName + '\'' +
                ", sections=" + sections +
                '}';
    }
}
