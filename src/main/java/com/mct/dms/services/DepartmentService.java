package com.mct.dms.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.mct.dms.dto.DepartmentDto;
import com.mct.dms.dto.DepartmentDtoList;
import com.mct.dms.dto.DocumentGetDto;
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

    
       public List<DepartmentDtoList> getAllDepartments() {
    return departmentRepository.findAll().stream().map(department -> {
        DepartmentDtoList dto = new DepartmentDtoList();
        dto.setId(department.getId());
        dto.setDepartmentName(department.getDepartmentName());
        
        // Set the departmentHead as the User entity, which is associated with the department
        dto.setDepartmentHead(department.getDepartmentHead());
        
        // Set the createdBy field
        dto.setCreatedBy(department.getCreatedBy());

        // Here, we will populate the `DocumentGetDto` details (based on the department).
        // For example, we assume there’s a relation between Document and Department
        List<Long> departmentIds = department.getUsers().stream()
            .map(user -> user.getDepartment().getId()) // Assuming there's a relationship with departments
            .distinct()
            .collect(Collectors.toList());

        // Create DocumentGetDto and set the values
         DocumentGetDto documentGetDto = new DocumentGetDto();
        // documentGetDto.setId(department.getId());  // Assuming department has a document ID
        // documentGetDto.setAssignToDepartmentIds(departmentIds);  // Mapping department IDs
        // documentGetDto.setCreatedBy(department.getCreatedBy());
        // documentGetDto.setCreatedDate(new Date(System.currentTimeMillis()));  // Assuming current date for creation
        // documentGetDto.setKeyword("sample keyword");  // Update based on your logic
        // documentGetDto.setDescription("Department related document");
        // documentGetDto.setVersion(1.0);  // Set the document version as required

        // Populate users as a list of UserDto
        List<User> users = department.getUsers();  // Assuming the department has a list of users
        documentGetDto.setUsers(users);

        // Optionally, if you need to include the `documentGetDto` in `DepartmentDtoList`:
        // dto.setDocumentGetDto(documentGetDto);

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

