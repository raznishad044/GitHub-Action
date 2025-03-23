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

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);

    @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email)")
    Optional<User> findByEmailIgnoreCase(@Param("email") String email);


    boolean existsByEmail(String email);


    @Query("SELECT u FROM User u WHERE u.department.id = :departmentId")
    List<User> findByDepartmentId(@Param("departmentId") Long departmentId);

    @Query("SELECT u FROM User u WHERE u.role IN :roles")
    List<User> findUsersWithRoles(@Param("roles") List<ERole> roles);

    User getByEmail(String email);

// List<User> findUsersAllById(List<Long> ids);

    @Query("SELECT u FROM User u WHERE u.id IN :ids")
    List<User> findByIdIn( List<Long> ids);


    Optional<User> findUserById(int i);

    Optional<User> findByToken(String token);

    Collection<Object> findAllByDepartmentId(Long id);

    @Query("SELECT u FROM User u WHERE u.password IS NOT NULL AND u.password <> ''")
    List<User> findAllWithPasswordSet();




//    List<User> findAllById(List<Long> userIds);

 //   List<Long> userIds = Arrays.asList(1L, 2L, 3L);
  //  List<User> users = userRepository.findByIdIn(userIds);
}
