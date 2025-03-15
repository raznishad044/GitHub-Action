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


public class Action {
    private String userid;
    private com.mct.dms.documentserver.models.enums.Action type;

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public com.mct.dms.documentserver.models.enums.Action getType() {
        return type;
    }

    public void setType(com.mct.dms.documentserver.models.enums.Action type) {
        this.type = type;
    }

    public Action(String userid, com.mct.dms.documentserver.models.enums.Action type) {
        this.userid = userid;
        this.type = type;
    }

    public Action() {
    }

    @Override
    public String toString() {
        return "Action{" +
                "userid='" + userid + '\'' +
                ", type=" + type +
                '}';
    }
}
