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

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Reference {
    private Boolean directUrl;
    private ReferenceData referenceData;
    private String path;
    private String link;

    public Boolean getDirectUrl() {
        return directUrl;
    }

    public void setDirectUrl(Boolean directUrl) {
        this.directUrl = directUrl;
    }

    public ReferenceData getReferenceData() {
        return referenceData;
    }

    public void setReferenceData(ReferenceData referenceData) {
        this.referenceData = referenceData;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public Reference(Boolean directUrl, ReferenceData referenceData, String path, String link) {
        this.directUrl = directUrl;
        this.referenceData = referenceData;
        this.path = path;
        this.link = link;
    }

    public Reference() {
    }

    @Override
    public String toString() {
        return "Reference{" +
                "directUrl=" + directUrl +
                ", referenceData=" + referenceData +
                ", path='" + path + '\'' +
                ", link='" + link + '\'' +
                '}';
    }
}
