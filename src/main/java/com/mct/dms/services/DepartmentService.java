package com.mct.dms.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.mct.dms.dto.DepartmentDto;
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

    /**
     * Add a new department
     */
    public Department addDepartment(DepartmentDto departmentDto) {
        // Create a new Department instance
        Department department = new Department();
        department.setDepartmentName(departmentDto.getDepartmentName());

        // Retrieve the logged-in user's email and set it as createdBy
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        department.setCreatedBy(email);

        // Retrieve the department head by ID
        if (departmentDto.getDepartmentHead() != null) {
            User departmentHeadUser = userRepository.findById(departmentDto.getDepartmentHead())
                .orElseThrow(() -> new IllegalArgumentException("User with ID " + departmentDto.getDepartmentHead() + " not found."));
            department.setDepartmentHead(departmentHeadUser);
        }

        // Save the department and return
        return departmentRepository.save(department);
    }

    public List<DepartmentDto> getAllDepartments() {
        return departmentRepository.findAll().stream().map(department -> {
            DepartmentDto dto = new DepartmentDto();
            dto.setId(department.getId());
            dto.setDepartmentName(department.getDepartmentName());
            dto.setDepartmentHead(department.getDepartmentHead() != null ? department.getDepartmentHead().getId() : null);
          //  dto.setUserNames(department.getUsers().stream().map(User::getFullName).collect(Collectors.toList()));
            dto.setCreatedBy(department.getCreatedBy());
            return dto;
        }).collect(Collectors.toList());
    }


    /**
     * Delete a department by department name
     */
    @Transactional
    public void deleteDepartmentDetails(String departmentName) {
        Optional<Department> departmentOpt = departmentRepository.findByDepartmentName(departmentName);
        if (departmentOpt.isPresent()) {
            Department department = departmentOpt.get();
            departmentRepository.updateDepartmentHeadToNull(department.getId());
            departmentRepository.updateDepartmentNameToNull(department.getId());
            departmentRepository.deleteById(department.getId());
        } else {
            throw new IllegalArgumentException("Department with name " + departmentName + " not found.");
        }
    }

    /**
     * Update department details
     */
    @Transactional
    public Department updateDepartment(Long departmentId, DepartmentDto departmentDto) {
        Optional<Department> optionalDepartment = departmentRepository.findById(departmentId);

        if (optionalDepartment.isEmpty()) {
            throw new IllegalArgumentException("Department with ID " + departmentId + " not found.");
        }

        Department department = optionalDepartment.get();

        // Update the department name if provided
        if (departmentDto.getDepartmentName() != null && !departmentDto.getDepartmentName().isBlank()) {
            department.setDepartmentName(departmentDto.getDepartmentName());
        }

        // Update the department head if provided
        if (departmentDto.getDepartmentHead() != null) {
            Optional<User> newDepartmentHead = userRepository.findById(departmentDto.getDepartmentHead());
            if (newDepartmentHead.isPresent()) {
                department.setDepartmentHead(newDepartmentHead.get());
            } else {
                throw new IllegalArgumentException("User with ID " + departmentDto.getDepartmentHead() + " not found.");
            }
        }

        // Save the updated department
        return departmentRepository.save(department);
    }
}

