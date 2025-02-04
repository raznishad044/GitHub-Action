package com.mct.dms.controller;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import com.mct.dms.responseDto.DepartmentResponseDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.dto.DepartmentDto;
import com.mct.dms.dto.DepartmentDtoList;
import com.mct.dms.entities.Department;
import com.mct.dms.services.DepartmentService;

@RestController
@RequestMapping("/department")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    /**
     * Add a new department
     */
    @PostMapping("/add")
    public ResponseEntity<DepartmentResponseDto> addDepartment(@RequestBody DepartmentDto departmentDto) {
        Department department = departmentService.addDepartment(departmentDto);
        DepartmentResponseDto responseDto = new DepartmentResponseDto(
                department.getId(),
                department.getDepartmentName(),
                "Department added successfully",
                department.getCreatedBy()
        );
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

    @GetMapping("/getAll")
    public List<DepartmentDtoList> getAllDepartments() {
        return departmentService.getAllDepartments();
    }

    /**
     * Update department
     */
    @PutMapping("/update/{departmentId}")
    public ResponseEntity<DepartmentResponseDto> updateDepartment(@PathVariable Long departmentId, @RequestBody DepartmentDto departmentDto) {
        Department updatedDepartment = departmentService.updateDepartment(departmentId, departmentDto);
        DepartmentResponseDto responseDto = new DepartmentResponseDto(
                updatedDepartment.getId(),
                updatedDepartment.getDepartmentName(),
                "Department updated successfully",
                updatedDepartment.getCreatedBy()
        );
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

    /**
     * Delete department by name
     */
    @DeleteMapping("/delete/{departmentName}")
    public ResponseEntity<String> deleteDepartment(@PathVariable String departmentName) {
        departmentService.deleteDepartmentDetails(departmentName);
        return new ResponseEntity<>("Department deleted successfully", HttpStatus.OK);
    }

    /**
     * Add multiple departments in bulk
     */
    @PostMapping("/create")
    public ResponseEntity<List<DepartmentResponseDto>> addDepartmentsInBulk(@RequestBody List<DepartmentDto> departmentDtos) {
        List<Department> departments = departmentService.addDepartmentsInBulk(departmentDtos);
        List<DepartmentResponseDto> responseDtos = departments.stream().map(department -> new DepartmentResponseDto(
                department.getId(),
                department.getDepartmentName(),
                "Department added successfully",
                department.getCreatedBy()

        )).collect(Collectors.toList());
        return new ResponseEntity<>(responseDtos, HttpStatus.OK);
    }

}
