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

package com.mct.dms.documentserver.models.filemodel;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mct.dms.documentserver.models.AbstractModel;
import com.mct.dms.documentserver.serializers.SerializerFilter;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
@Getter
@Setter
public class PermissionModel extends AbstractModel { // the permission for the document to be edited and downloaded or not
    private Boolean comment = true; // if the document can be commented or not
    private Boolean copy = true; // if the content can be copied to the clipboard or not
    private Boolean download = true; // if the document can be downloaded or only viewed or edited online
    private Boolean edit = true; // if the document can be edited or only viewed
    private Boolean print = true; // if the document can be printed or not
    private Boolean fillForms = true; // if the forms can be filled
    private Boolean modifyFilter = true; /*
                                          * if the filter can applied globally (true) affecting all the
                                          * other users, or locally (false)
                                          */
    private Boolean modifyContentControl = true; // if the content control settings can be changed
    private Boolean review = true; // if the document can be reviewed or not
    private Boolean chat = true; // if a chat can be used
    @JsonInclude(value = JsonInclude.Include.CUSTOM, valueFilter = SerializerFilter.class)
    private List<String> reviewGroups; // the groups whose changes the user can accept/reject
    @Autowired
    private CommentGroup commentGroups; // the groups whose comments the user can edit, remove and/or view
    @JsonInclude(value = JsonInclude.Include.CUSTOM, valueFilter = SerializerFilter.class)
    private List<String> userInfoGroups;
    private Boolean protect = true;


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

    public List<String> getReviewGroups() {
        return reviewGroups;
    }

    public void setReviewGroups(List<String> reviewGroups) {
        this.reviewGroups = reviewGroups;
    }

    public CommentGroup getCommentGroups() {
        return commentGroups;
    }

    public void setCommentGroups(CommentGroup commentGroups) {
        this.commentGroups = commentGroups;
    }

    public List<String> getUserInfoGroups() {
        return userInfoGroups;
    }

    public void setUserInfoGroups(List<String> userInfoGroups) {
        this.userInfoGroups = userInfoGroups;
    }

    public Boolean getProtect() {
        return protect;
    }

    public void setProtect(Boolean protect) {
        this.protect = protect;
    }
}
