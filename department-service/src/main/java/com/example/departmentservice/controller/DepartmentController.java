package com.example.departmentservice.controller;

import com.example.departmentservice.DTO.DepartmentDTO;
import com.example.departmentservice.exception.ErrorDetails;
import com.example.departmentservice.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@Tag(name = "Department Service Controller")
@RestController
@RequestMapping(value = "/api/departments")

@AllArgsConstructor
public class DepartmentController {
    private DepartmentService departmentService;

    @Operation(
            summary = "save department REST API",
            description = "save department REST API is used save an Department to database"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 CREATED"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Department code is required",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDetails.class))
    )
    @PostMapping
    public ResponseEntity<DepartmentDTO> saveDepartment(@RequestBody DepartmentDTO departmentDTO) {
        return new ResponseEntity<>(departmentService.saveDepartment(departmentDTO), HttpStatus.CREATED);
    }

    @Operation(
            summary = "get department REST API",
            description = "get department REST API is used fetch a department from the database"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Http Status 200 SUCCESS"
    )
    @GetMapping("{departmentCode}")
    public ResponseEntity<DepartmentDTO> getDepartment(@PathVariable("departmentCode") String departmentCode) {
        return ResponseEntity.ok(departmentService.getDepartment(departmentCode));
    }

    @Operation(
            summary = "Update a department",
            description = "Replaces the name and description of the department identified by its code."
    )
    @ApiResponse(responseCode = "200", description = "Department updated")
    @ApiResponse(
            responseCode = "404",
            description = "Department not found",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDetails.class))
    )
    @PutMapping("{departmentCode}")
    public ResponseEntity<DepartmentDTO> updateDepartment(@PathVariable String departmentCode, @RequestBody DepartmentDTO department) {
        return ResponseEntity.ok(departmentService.updateDepartment(departmentCode, department));
    }

    @Operation(
            summary = "Partially update a department",
            description = "Updates the non-null name and description fields of the department identified by its code."
    )
    @ApiResponse(responseCode = "200", description = "Department updated")
    @ApiResponse(
            responseCode = "404",
            description = "Department not found",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDetails.class))
    )
    @PatchMapping("{departmentCode}")
    public ResponseEntity<DepartmentDTO> partialUpdateDepartment(@PathVariable String departmentCode, @RequestBody DepartmentDTO department) {
        return ResponseEntity.ok(departmentService.patchDepartment(departmentCode, department));
    }

    @Operation(
            summary = "Delete a department",
            description = "Deletes the department identified by its code."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Department deleted",
            content = @Content(mediaType = MediaType.TEXT_PLAIN_VALUE, schema = @Schema(implementation = String.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Department not found",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDetails.class))
    )
    @DeleteMapping("{departmentCode}")
    public ResponseEntity<String> deleteDepartment(@PathVariable String departmentCode) {
        departmentService.deleteDepartment(departmentCode);
        return ResponseEntity.ok(departmentCode + " deleted");
    }
}
