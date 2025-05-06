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



import java.util.List;

public class Track {
    private String filetype;
    private String url;
    private String key;
    private String changesurl;
    private History history;
    private String token;
    private Integer forcesavetype;
    private Integer status;
    private List<String> users;
    private List<Action> actions;
    private String userdata;
    private String lastsave;
    private Boolean notmodified;
    private String formsdataurl;

    public String getFiletype() {
        return filetype;
    }

    public void setFiletype(String filetype) {
        this.filetype = filetype;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getChangesurl() {
        return changesurl;
    }

    public void setChangesurl(String changesurl) {
        this.changesurl = changesurl;
    }

    public History getHistory() {
        return history;
    }

    public void setHistory(History history) {
        this.history = history;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Integer getForcesavetype() {
        return forcesavetype;
    }

    public void setForcesavetype(Integer forcesavetype) {
        this.forcesavetype = forcesavetype;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public List<String> getUsers() {
        return users;
    }

    public void setUsers(List<String> users) {
        this.users = users;
    }

    public List<Action> getActions() {
        return actions;
    }

    public void setActions(List<Action> actions) {
        this.actions = actions;
    }

    public String getUserdata() {
        return userdata;
    }

    public void setUserdata(String userdata) {
        this.userdata = userdata;
    }

    public String getLastsave() {
        return lastsave;
    }

    public void setLastsave(String lastsave) {
        this.lastsave = lastsave;
    }

    public Boolean getNotmodified() {
        return notmodified;
    }

    public void setNotmodified(Boolean notmodified) {
        this.notmodified = notmodified;
    }

    public String getFormsdataurl() {
        return formsdataurl;
    }

    public void setFormsdataurl(String formsdataurl) {
        this.formsdataurl = formsdataurl;
    }

    public Track(String filetype, String url, String key, String changesurl, History history, String token, Integer forcesavetype, Integer status, List<String> users, List<Action> actions, String userdata, String lastsave, Boolean notmodified, String formsdataurl) {
        this.filetype = filetype;
        this.url = url;
        this.key = key;
        this.changesurl = changesurl;
        this.history = history;
        this.token = token;
        this.forcesavetype = forcesavetype;
        this.status = status;
        this.users = users;
        this.actions = actions;
        this.userdata = userdata;
        this.lastsave = lastsave;
        this.notmodified = notmodified;
        this.formsdataurl = formsdataurl;
    }

    public Track() {
    }

    @Override
    public String toString() {
        return "Track{" +
                "filetype='" + filetype + '\'' +
                ", url='" + url + '\'' +
                ", key='" + key + '\'' +
                ", changesurl='" + changesurl + '\'' +
                ", history=" + history +
                ", token='" + token + '\'' +
                ", forcesavetype=" + forcesavetype +
                ", status=" + status +
                ", users=" + users +
                ", actions=" + actions +
                ", userdata='" + userdata + '\'' +
                ", lastsave='" + lastsave + '\'' +
                ", notmodified=" + notmodified +
                ", formsdataurl='" + formsdataurl + '\'' +
                '}';
    }
}
