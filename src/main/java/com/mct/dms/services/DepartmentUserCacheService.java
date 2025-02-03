//package com.mct.dms.services;
//
//import java.util.List;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.stereotype.Service;
//
//@Service
//public class DepartmentUserCacheService {
//
//    @Autowired
//    private RedisTemplate<String, Object> redisTemplate;
//
//    private static final String DEPARTMENT_USER_CACHE_KEY = "department_users";
//
//    public void cacheDepartmentUsers(Long departmentId, List<Long> userIds) {
//        redisTemplate.opsForHash().put(DEPARTMENT_USER_CACHE_KEY, departmentId.toString(), userIds);
//    }
//
//    @SuppressWarnings("unchecked")
//    public List<Long> getCachedUsersForDepartment(Long departmentId) {
//        return (List<Long>) redisTemplate.opsForHash().get(DEPARTMENT_USER_CACHE_KEY, departmentId.toString());
//    }
//
//}
