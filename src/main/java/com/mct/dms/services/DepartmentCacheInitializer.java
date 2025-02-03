//package com.mct.dms.services;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import com.mct.dms.entities.Department;
//import com.mct.dms.entities.User;
//import com.mct.dms.repositories.DepartmentRepository;
//import com.mct.dms.repositories.UserRepository;
//
//import jakarta.annotation.PostConstruct;
//
//@Component
//public class DepartmentCacheInitializer {
//
//    @Autowired
//    private DepartmentRepository departmentRepository;
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private DepartmentUserCacheService cacheService;
//
//    @PostConstruct
//    public void initializeCache() {
//        List<Department> departments = departmentRepository.findAll();
//        for (Department department : departments) {
//            List<Long> userIds = userRepository.findAllByDepartmentId(department.getId())
//                    .stream()
//                    .map(User::getId)
//                    .collect(Collectors.toList());
//            cacheService.cacheDepartmentUsers(department.getId(), userIds);
//        }
//    }
//
//}
