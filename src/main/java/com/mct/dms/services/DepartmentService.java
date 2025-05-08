package com.mct.dms.services;

import com.mct.dms.dto.DepartmentDto;
import com.mct.dms.dto.DepartmentDtoList;
import com.mct.dms.dto.UserDto;
import com.mct.dms.entities.Department;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.PermissionForDocument;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.DepartmentRepository;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.PermissionRepo;
import com.mct.dms.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
public class DepartmentService {

    private static final Logger log = LoggerFactory.getLogger(DepartmentService.class);

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private PermissionRepo permissionRepo;

    @Autowired
    private AuditLogService auditLogService;

    public Department addDepartment(DepartmentDto departmentDto) {
        // Create a new Department instance
        Department department = new Department();
        department.setDepartmentName(departmentDto.getDepartmentName());

        // Retrieve the logged-in user's email and set it as createdBy
      //  String email = SecurityContextHolder.getContext().getAuthentication().getName();
        department.setCreatedBy(getLoggedInUserEmail());

        // Retrieve the department head by ID
        if (departmentDto.getDepartmentHead() != null) {
            User departmentHeadUser = userRepository.findById(Math.toIntExact(departmentDto.getDepartmentHead()))
                    .orElseThrow(() -> new IllegalArgumentException("User with ID " + departmentDto.getDepartmentHead() + " not found."));
            department.setDepartmentHead(departmentHeadUser);
        }

        Department savedDepartment = departmentRepository.save(department);
        auditLogService.logAction("Department added", "Department", savedDepartment.getId(), getLoggedInUserEmail());
        return savedDepartment;
    }

    public List<DepartmentDtoList> getAllDepartments() {
        log.info("Fetching all departments from the database.");

        List<DepartmentDtoList> departmentDtos = departmentRepository.findAll().stream().map(department -> {
            log.info("Processing department: ID={}, Name={}", department.getId(), department.getDepartmentName());

            DepartmentDtoList dto = new DepartmentDtoList();
            dto.setId(department.getId());
            dto.setDepartmentName(department.getDepartmentName());

            // Set only departmentHeadId instead of entire departmentHead
            if (department.getDepartmentHead() != null) {
                dto.setDepartmentHeadId(department.getDepartmentHead().getId());
                dto.setDepartmentHeadFullName(department.getDepartmentHead().getFullName());
                dto.setDepartmentHeadEmail(department.getDepartmentHead().getEmail());
            }

            dto.setCreatedBy(department.getCreatedBy());
            dto.setDepartmentEmail(department.getDepartmentEmail());

            // Map users
            List<UserDto> userDtos = department.getUsers() != null
                    ? department.getUsers().stream().map(user -> {
                log.info("Mapping user: ID={}, Name={}, Email={}", user.getId(), user.getFullName(), user.getEmail());
                UserDto userDto = new UserDto();
                userDto.setId(user.getId());
                userDto.setFullName(user.getFullName());
                userDto.setEmail(user.getEmail());
                return userDto;
            }).collect(Collectors.toList())
                    : List.of();

            dto.setUsers(userDtos);

            log.info("Mapped {} users for department ID={}", userDtos.size(), department.getId());

            return dto;
        }).collect(Collectors.toList());

        log.info("Successfully retrieved {} departments.", departmentDtos.size());

        return departmentDtos;
    }


    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }
  
    @Transactional
    public void deleteDepartmentDetails(String departmentName) {
        Optional<Department> departmentOpt = departmentRepository.findByDepartmentName(departmentName);

        if (departmentOpt.isPresent()) {
            Department department = departmentOpt.get();

            // Handle documents associated with the department
            List<DocumentEntity> documents = documentRepository.findByAssignToDepartments(department);
            for (DocumentEntity document : documents) {
                // Remove the department from the document's assigned departments
                document.getAssignToDepartments().remove(department);
                documentRepository.save(document);
                log.info("Removed department from document ID {}", document.getId());
            }

            // Handle permissions associated with the department
            List<PermissionForDocument> permissions = permissionRepo.findByDepartment(department);
            for (PermissionForDocument permission : permissions) {
                // Remove the department from the permissions
                permission.setDepartment(null);
                permissionRepo.save(permission);
                log.info("Removed department from permission ID {}", permission.getId());
            }

            // Now, update the department head and name to null before deleting
            departmentRepository.updateDepartmentHeadToNull(department.getId());
            departmentRepository.updateDepartmentNameToNull(department.getId());

            // Finally, delete the department
            departmentRepository.deleteById(department.getId());
            log.info("Department with name {} has been successfully deleted.", departmentName);
            auditLogService.logAction("Department deleted", "Department", department.getId(), getLoggedInUserEmail());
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
            Optional<User> newDepartmentHead = userRepository.findById(Math.toIntExact(departmentDto.getDepartmentHead()));
            if (newDepartmentHead.isPresent()) {
                department.setDepartmentHead(newDepartmentHead.get());
            } else {
                throw new IllegalArgumentException("User with ID " + departmentDto.getDepartmentHead() + " not found.");
            }
        }
        // Retrieve the logged-in user's email and set it as modifiedBy
        String loggedInUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        department.setDepartmentEmail(departmentDto.getDepartmentEmail());
        department.setModifiedBy(loggedInUserEmail);
        department.setModifiedDate(LocalDateTime.now());


        Department updatedDepartment = departmentRepository.save(department);
        auditLogService.logAction("Department updated", "Department", updatedDepartment.getId(), loggedInUserEmail);
        return updatedDepartment;
    }

    /**
     * Add multiple departments in bulk
     */
    @Transactional
    public List<Department> addDepartmentsInBulk(List<DepartmentDto> departmentDtos) {
        List<Department> departments = departmentDtos.stream().map(departmentDto -> {
            Department department = new Department();
            department.setDepartmentName(departmentDto.getDepartmentName());
            department.setCreateDate(LocalDateTime.now());
            department.setDepartmentEmail(departmentDto.getDepartmentEmail());
            department.setCreatedBy(getLoggedInUserEmail());

            if (departmentDto.getDepartmentHead() != null) {
                User departmentHeadUser = userRepository.findById(Math.toIntExact(departmentDto.getDepartmentHead()))
                        .orElseThrow(() -> new IllegalArgumentException("User with ID " + departmentDto.getDepartmentHead() + " not found."));
                department.setDepartmentHead(departmentHeadUser);
            }

            return department;
        }).collect(Collectors.toList());

        List<Department> savedDepartments = departmentRepository.saveAll(departments);
        savedDepartments.forEach(department -> auditLogService.logAction("Department added in bulk", "Department", department.getId(), getLoggedInUserEmail()));
        return savedDepartments;
    }

}
