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

import java.util.List;

import com.mct.dms.documentserver.converters.CommentGroupConverter;
import com.mct.dms.documentserver.models.filemodel.CommentGroup;
import jakarta.persistence.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "`permission`", schema = "dmsStream")
@Getter
@Setter
public class Permission extends AbstractEntity {

    private static final Logger log = LoggerFactory.getLogger(Permission.class);
//    private Boolean comment = true;
//    private Boolean copy = true;
//    private Boolean download = true;
//    private Boolean edit = true;
//    private Boolean print = true;
//    private Boolean fillForms = true;
//    private Boolean modifyFilter = true;
//    private Boolean modifyContentControl = true;
//    private Boolean review = true;
//    private Boolean chat = true;
//    private Boolean templates = true;
//    @ManyToMany
//    private List<Group> reviewGroups;
//    @ManyToMany
//    private List<Group> commentsViewGroups;
//    @ManyToMany
//    private List<Group> commentsEditGroups;
//    @ManyToMany
//    private List<Group> commentsRemoveGroups;
//    @ManyToMany
//    private List<Group> userInfoGroups;
//    private Boolean protect = true;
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

        @ElementCollection
        @CollectionTable(name="permission_review_groups", schema = "dmsStream")
        @Column(name = "group_name")
        private List<String> reviewGroups;
        @Convert(converter = CommentGroupConverter.class)
        @Column(columnDefinition = "TEXT")
        private CommentGroup commentGroups;  // Using CommentGroup instead of separate lists
        @ElementCollection
        @CollectionTable(name = "permission_user_info_groups", schema = "dmsStream")
        @Column(name = "group_name")
        private List<String> userInfoGroups;
        private Boolean protect = true;

        public void setCommentsViewGroups(List<Group> commentViewGroups) {
        }

        public void setCommentsEditGroups(List<Group> commentEditGroups) {
        }

        public void setCommentsRemoveGroups(List<Group> commentRemoveGroups) {
        }
}


