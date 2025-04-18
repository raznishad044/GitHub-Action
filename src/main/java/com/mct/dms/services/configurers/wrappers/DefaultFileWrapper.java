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

package com.mct.dms.services.configurers.wrappers;

import com.mct.dms.documentserver.models.enums.Mode;
import com.mct.dms.entities.User;
import com.mct.dms.documentserver.models.enums.Action;
import com.mct.dms.documentserver.models.enums.Type;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Builder
@Setter
public class DefaultFileWrapper {
    private String fileName;
    private Type type;
    private User user;
    private String lang;
    private Action action;
    private String actionData;
    private Boolean canEdit;
    private Boolean isEnableDirectUrl;
    private Mode mode; // ✅ Add this line
    private Boolean directUrl;
    private String filePath; // Add this line
}
