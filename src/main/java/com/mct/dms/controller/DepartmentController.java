package com.mct.dms.controller;

import java.util.List;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.entities.Department;
import com.mct.dms.services.DepartmentService;



@RestController
@RequestMapping("/department")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    // Endpoint to add a department
   @PostMapping("/add")
    public Department addDepartment(
            @RequestBody Department department,
            @RequestParam(required = false) Long departmentHead) {
        return departmentService.addDepartment(department, departmentHead);
    }


     /**
     * Get all departments.
     * @return List of all departments.
     */
    @GetMapping("/getAll")
    public List<Department> getAllDepartments() {
        return departmentService.getAllDepartments();
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteDepartmentDetails(@RequestParam String departmentName) {
        try {
            // Call the service method to delete department details
            departmentService.deleteDepartmentDetails(departmentName);
            return ResponseEntity.ok("Department details deleted successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Error deleting department details: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting department details: " + e.getMessage());
        }
    }
    



     @PutMapping("/{id}")
    public ResponseEntity<Department> updateDepartment(
            @PathVariable Long id,
            @RequestParam(required = false) String departmentName,
            @RequestParam(required = false) Long departmentHeadId) {

        try {
            Department updatedDepartment = departmentService.updateDepartment(id, departmentName, departmentHeadId);
            return new ResponseEntity<>(updatedDepartment, HttpStatus.OK);
        } catch (IllegalArgumentException ex) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND); // Department or User not found
        }
    }
    
    }





