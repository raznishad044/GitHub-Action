/**
 *
 * (c) Copyright Ascensio System SIA 2024
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package com.mct.dms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;


public class Converter {
    @JsonProperty("filename")
    private String fileName;
    @JsonProperty("filePass")
    private String filePass;
    @JsonProperty("lang")
    private String lang;

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePass() {
        return filePass;
    }

    public void setFilePass(String filePass) {
        this.filePass = filePass;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public Converter(String fileName, String filePass, String lang) {
        this.fileName = fileName;
        this.filePass = filePass;
        this.lang = lang;
    }

    public Converter() {
    }

    @Override
    public String toString() {
        return "Converter{" +
                "fileName='" + fileName + '\'' +
                ", filePass='" + filePass + '\'' +
                ", lang='" + lang + '\'' +
                '}';
    }
}
