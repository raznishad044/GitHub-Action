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

package com.mct.dms.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "`permission`")
public class Permission extends AbstractEntity {
    private Boolean comment = true;
    private Boolean copy = true;
    private Boolean download = true;
    private Boolean edit = true;
    private Boolean print = true;
    private Boolean fillForms = true;
    private Boolean modifyFilter = true;
    private Boolean modifyContentControl = true;
    private Boolean review = true;
    private Boolean chat = true;
    private Boolean templates = false;
    @ManyToMany(fetch = FetchType.EAGER)
    private List<Group> reviewGroups;
    @ManyToMany(fetch = FetchType.EAGER)
    private List<Group> commentsViewGroups;
    @ManyToMany(fetch = FetchType.EAGER)
    private List<Group> commentsEditGroups;
    @ManyToMany(fetch = FetchType.EAGER)
    private List<Group> commentsRemoveGroups;
    @ManyToMany(fetch = FetchType.EAGER)
    private List<Group> userInfoGroups;
    private Boolean protect = true;

    @ManyToMany(mappedBy = "permissionForEditor")
    private Set<User> users = new HashSet<>();


    public Set<User> getUsers() {
        return users;
    }

    public void setUsers(Set<User> users) {
        this.users = users;
    }

    public Boolean getComment() {
        return comment;
    }

    public void setComment(Boolean comment) {
        this.comment = comment;
    }

    public Boolean getCopy() {
        return copy;
    }

    public void setCopy(Boolean copy) {
        this.copy = copy;
    }

    public Boolean getDownload() {
        return download;
    }

    public void setDownload(Boolean download) {
        this.download = download;
    }

    public Boolean getEdit() {
        return edit;
    }

    public void setEdit(Boolean edit) {
        this.edit = edit;
    }

    public Boolean getPrint() {
        return print;
    }

    public void setPrint(Boolean print) {
        this.print = print;
    }

    public Boolean getFillForms() {
        return fillForms;
    }

    public void setFillForms(Boolean fillForms) {
        this.fillForms = fillForms;
    }

    public Boolean getModifyFilter() {
        return modifyFilter;
    }

    public void setModifyFilter(Boolean modifyFilter) {
        this.modifyFilter = modifyFilter;
    }

    public Boolean getModifyContentControl() {
        return modifyContentControl;
    }

    public void setModifyContentControl(Boolean modifyContentControl) {
        this.modifyContentControl = modifyContentControl;
    }

    public Boolean getReview() {
        return review;
    }

    public void setReview(Boolean review) {
        this.review = review;
    }

    public Boolean getChat() {
        return chat;
    }

    public void setChat(Boolean chat) {
        this.chat = chat;
    }

    public Boolean getTemplates() {
        return templates;
    }

    public void setTemplates(Boolean templates) {
        this.templates = templates;
    }

    public List<Group> getReviewGroups() {
        return reviewGroups;
    }

    public void setReviewGroups(List<Group> reviewGroups) {
        this.reviewGroups = reviewGroups;
    }

    public List<Group> getCommentsViewGroups() {
        return commentsViewGroups;
    }

    public void setCommentsViewGroups(List<Group> commentsViewGroups) {
        this.commentsViewGroups = commentsViewGroups;
    }

    public List<Group> getCommentsEditGroups() {
        return commentsEditGroups;
    }

    public void setCommentsEditGroups(List<Group> commentsEditGroups) {
        this.commentsEditGroups = commentsEditGroups;
    }

    public List<Group> getCommentsRemoveGroups() {
        return commentsRemoveGroups;
    }

    public void setCommentsRemoveGroups(List<Group> commentsRemoveGroups) {
        this.commentsRemoveGroups = commentsRemoveGroups;
    }

    public List<Group> getUserInfoGroups() {
        return userInfoGroups;
    }

    public void setUserInfoGroups(List<Group> userInfoGroups) {
        this.userInfoGroups = userInfoGroups;
    }

    public Boolean getProtect() {
        return protect;
    }

    public void setProtect(Boolean protect) {
        this.protect = protect;
    }

    @Override
    public String toString() {
        return "Permission{" +
                "comment=" + comment +
                ", copy=" + copy +
                ", download=" + download +
                ", edit=" + edit +
                ", print=" + print +
                ", fillForms=" + fillForms +
                ", modifyFilter=" + modifyFilter +
                ", modifyContentControl=" + modifyContentControl +
                ", review=" + review +
                ", chat=" + chat +
                ", templates=" + templates +
                ", reviewGroups=" + reviewGroups +
                ", commentsViewGroups=" + commentsViewGroups +
                ", commentsEditGroups=" + commentsEditGroups +
                ", commentsRemoveGroups=" + commentsRemoveGroups +
                ", userInfoGroups=" + userInfoGroups +
                ", protect=" + protect +
                '}';
    }
}
