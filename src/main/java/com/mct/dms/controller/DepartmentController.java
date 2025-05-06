package com.mct.dms.controller;

import com.mct.dms.dto.DepartmentDto;
import com.mct.dms.dto.DepartmentDtoList;
import com.mct.dms.entities.Department;
import com.mct.dms.responseDto.DepartmentResponseDto;
import com.mct.dms.services.DepartmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;
@Slf4j
@RestController
@RequestMapping("/department")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @PostMapping("/create")
    public ResponseEntity<List<DepartmentResponseDto>> addDepartmentsInBulk(@RequestBody List<DepartmentDto> departmentDtos) {
        try {
            List<Department> departments = departmentService.addDepartmentsInBulk(departmentDtos);
            List<DepartmentResponseDto> responseDtos = departments.stream().map(department -> new DepartmentResponseDto(
                    department.getId(),
                    department.getDepartmentName(),
                    "Department added successfully",
                    department.getCreatedBy()
            )).collect(Collectors.toList());
            return ResponseEntity.ok(responseDtos);
        } catch (Exception e) {
            log.error("Error adding departments in bulk: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<DepartmentDtoList>> getAllDepartments() {
        log.info("Received request to fetch all departments.");
        try {
            List<DepartmentDtoList> departments = departmentService.getAllDepartments();
            log.info("Successfully fetched {} departments.", departments.size());
            return ResponseEntity.ok(departments);
        } catch (Exception e) {
            log.error("Error fetching departments: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * Update department
     */
    @PutMapping("/update/{departmentId}")
    public ResponseEntity<DepartmentResponseDto> updateDepartment(@PathVariable Long departmentId, @RequestBody DepartmentDto departmentDto) {
        try {
            Department updatedDepartment = departmentService.updateDepartment(departmentId, departmentDto);
            DepartmentResponseDto responseDto = new DepartmentResponseDto(
                    updatedDepartment.getId(),
                    updatedDepartment.getDepartmentName(),
                    "Department updated successfully",
                    updatedDepartment.getCreatedBy()
            );
            return ResponseEntity.ok(responseDto);
        } catch (Exception e) {
            log.error("Error updating department: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new DepartmentResponseDto(null, null, "Error: " + e.getMessage(), null));
        }
    }

    /**
     * Delete department by name
     */
    @DeleteMapping("/delete/{departmentName}")
    public ResponseEntity<String> deleteDepartment(@PathVariable String departmentName) {
        try {
            departmentService.deleteDepartmentDetails(departmentName);
            return ResponseEntity.ok("Department deleted successfully");
        } catch (Exception e) {
            log.error("Error deleting department: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
}
