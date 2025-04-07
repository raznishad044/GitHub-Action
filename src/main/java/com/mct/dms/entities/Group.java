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

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "`group`")
public class Group extends AbstractEntity {
    @Column(unique = true)
    private String name;
    @OneToMany(mappedBy = "group")
    @JsonIgnore
    private List<User> users;

    @OneToMany(mappedBy = "group")
    @JsonIgnore
    private List<AdminRegistration> adminRegistration;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<User> getUsers() {
        return users;
    }

    public void setUsers(List<User> users) {
        this.users = users;
    }

    public List<AdminRegistration> getAdminRegistration() {
        return adminRegistration;
    }

    public void setAdminRegistration(List<AdminRegistration> adminRegistration) {
        this.adminRegistration = adminRegistration;
    }

    @Override
    public String toString() {
        return "Group{" +
                "name='" + name + '\'' +
                ", users=" + users +
                ", adminRegistration=" + adminRegistration +
                '}';
    }
}
