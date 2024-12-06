package com.mct.dms.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.Department;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.DepartmentRepository;
import com.mct.dms.repositories.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private UserRepository userRepository;

    private final List<Department> departmentList = new ArrayList<>();

    // Add a department using DTO
   
    public Department addDepartment(Department department, Long departmentHead) {
        // Retrieve the logged-in user's email from the security context
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        department.setCreatedBy(email);

        // Retrieve the department head by ID
        if (departmentHead != null) {
            Optional<User> departmenthead = userRepository.findById(departmentHead);
            departmenthead.ifPresent(department::setDepartmentHead);
        }

        return departmentRepository.save(department);
    }

    /**
     * Get all departments.
     * @return List of all departments.
     */
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }
    @Transactional
    public void deleteDepartmentDetails(Long id) {
        // Step 1: Update the department head to null (remove the department head from the department)
        departmentRepository.updateDepartmentHeadToNull(id);
    
        // Step 2: Update the department name to null (remove the department name from the department)
        departmentRepository.updateDepartmentNameToNull(id);
    
        // Step 3: Check if departmentName is null, and if so, delete the department
        Optional<Department> department = departmentRepository.findById(id);
        if (department.isPresent() && department.get().getDepartmentName() == null) {
            // If departmentName is null, delete the department record
            departmentRepository.deleteById(id);
        }
    }

 
@Transactional
public Department updateDepartment(Long departmentId, String departmentName, Long departmentHeadId) {
    // Fetch the existing department
    Optional<Department> optionalDepartment = departmentRepository.findById(departmentId);

    if (optionalDepartment.isEmpty()) {
        throw new IllegalArgumentException("Department with ID " + departmentId + " not found.");
    }

    Department department = optionalDepartment.get();

    // Update the department name if provided
    if (departmentName != null && !departmentName.isBlank()) {
        department.setDepartmentName(departmentName);
    }

    // Update the department head if provided
    if (departmentHeadId != null) {
        Optional<User> newDepartmentHead = userRepository.findById(departmentHeadId);
        if (newDepartmentHead.isPresent()) {
            department.setDepartmentHead(newDepartmentHead.get());
        } else {
            throw new IllegalArgumentException("User with ID " + departmentHeadId + " not found.");
        }
    }

    // Save the updated department
    return departmentRepository.save(department);
}
 }
    

    


