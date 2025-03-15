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



public class Convert {
    private String url;
    private String outputtype;
    private String filetype;
    private String title;
    private String key;
    private String filePass;
    private Boolean async;
    private String token;
    private String lang;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getOutputtype() {
        return outputtype;
    }

    public void setOutputtype(String outputtype) {
        this.outputtype = outputtype;
    }

    public String getFiletype() {
        return filetype;
    }

    public void setFiletype(String filetype) {
        this.filetype = filetype;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getFilePass() {
        return filePass;
    }

    public void setFilePass(String filePass) {
        this.filePass = filePass;
    }

    public Boolean getAsync() {
        return async;
    }

    public void setAsync(Boolean async) {
        this.async = async;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public Convert(String url, String outputtype, String filetype, String title, String key, String filePass, Boolean async, String token, String lang) {
        this.url = url;
        this.outputtype = outputtype;
        this.filetype = filetype;
        this.title = title;
        this.key = key;
        this.filePass = filePass;
        this.async = async;
        this.token = token;
        this.lang = lang;
    }

    public Convert() {
    }

    @Override
    public String toString() {
        return "Convert{" +
                "url='" + url + '\'' +
                ", outputtype='" + outputtype + '\'' +
                ", filetype='" + filetype + '\'' +
                ", title='" + title + '\'' +
                ", key='" + key + '\'' +
                ", filePass='" + filePass + '\'' +
                ", async=" + async +
                ", token='" + token + '\'' +
                ", lang='" + lang + '\'' +
                '}';
    }
}
