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

package com.mct.dms.repositories;

import com.mct.dms.entities.User;
import com.mct.dms.enumerator.ERole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email) AND u.active = true")
    Optional<User> findByEmailIgnoreCase(@Param("email") String email);

    boolean existsByEmail(String email); // No need to modify this, as it only checks existence.

    @Query("SELECT u FROM User u WHERE u.department.id = :departmentId AND u.active = true")
    List<User> findByDepartmentId(@Param("departmentId") Long departmentId);

    @Query("SELECT u FROM User u WHERE u.role IN :roles AND u.active = true")
    List<User> findUsersWithRoles(@Param("roles") List<ERole> roles);

    @Query("SELECT u FROM User u WHERE u.email = :email AND u.active = true")
    User getByEmail(@Param("email") String email);

    @Query("SELECT u FROM User u WHERE u.id IN :ids AND u.active = true")
    List<User> findByIdIn(@Param("ids") List<Long> ids);

    @Query("SELECT u FROM User u WHERE u.id = :id AND u.active = true")
    Optional<User> findUserById(@Param("id") int i);

   // @Query("SELECT u FROM User u WHERE u.token = :token AND u.active = false")
    Optional<User> findByToken(@Param("token") String token);

    @Query("SELECT u FROM User u WHERE u.department.id = :id AND u.active = true")
    Collection<Object> findAllByDepartmentId(@Param("id") Long id);

    @Query("SELECT u FROM User u WHERE u.password IS NOT NULL AND u.password <> '' AND u.active = true")
    List<User> findAllWithPasswordSet();

    Optional<User> findByAdUserPrincipalName(String adUserPrincipalName); // NEW METHOD to find users by AD username


    Optional<User> findById(Long userId);

}
