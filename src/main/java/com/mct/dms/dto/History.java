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
import com.mct.dms.controller.UserController;
import com.mct.dms.documentserver.models.filemodel.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class History {

    private static final Logger log = LoggerFactory.getLogger(History.class);
    @JsonProperty("serverVersion")
    private String serverVersion;
    private String key;
    private Integer version;
    private String created;
    private User user;
    private List<ChangesHistory> changes;
}
