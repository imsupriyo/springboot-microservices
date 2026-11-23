package com.example.organizationservice.controller;

import com.example.organizationservice.DTO.OrganizationDTO;
import com.example.organizationservice.exception.ErrorDetails;
import com.example.organizationservice.service.OrganizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/organizations")
@AllArgsConstructor
public class OrganizationController {
    private OrganizationService organizationService;

    @Operation(
            summary = "Create an organization",
            description = "Creates an organization with the supplied code."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Http Status 201 CREATED"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Organization code is required",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDetails.class))
    )
    @PostMapping
    public ResponseEntity<OrganizationDTO> saveOrganization(@RequestBody OrganizationDTO organizationDTO) {
        return new ResponseEntity<>(organizationService.saveOrganization(organizationDTO), HttpStatus.CREATED);
    }

    @Operation(
            summary = "get organization REST API",
            description = "get organization REST API is used fetch a organization from the database"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Http Status 200 SUCCESS"
    )
    @GetMapping("{organizationCode}")
    public ResponseEntity<OrganizationDTO> getOrganization(@PathVariable String organizationCode) {
        return ResponseEntity.ok(organizationService.getOrganization(organizationCode));
    }

    @Operation(
            summary = "Update an organization",
            description = "Replaces the name and description of the organization identified by its code."
    )
    @ApiResponse(responseCode = "200", description = "Organization updated")
    @ApiResponse(
            responseCode = "404",
            description = "Organization not found",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDetails.class))
    )
    @PutMapping("{organizationCode}")
    public ResponseEntity<OrganizationDTO> updateOrganization(@PathVariable String organizationCode, @RequestBody OrganizationDTO organization) {
        return ResponseEntity.ok(organizationService.updateOrganization(organizationCode, organization));
    }

    @Operation(
            summary = "Partially update an organization",
            description = "Updates the organization's name or description when a non-null value is provided."
    )
    @ApiResponse(responseCode = "200", description = "Organization updated")
    @ApiResponse(
            responseCode = "404",
            description = "Organization not found",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDetails.class))
    )
    @PatchMapping("{organizationCode}")
    public ResponseEntity<OrganizationDTO> partialUpdateOrganization(@PathVariable String organizationCode, @RequestBody OrganizationDTO organization) {
        return ResponseEntity.ok(organizationService.patchOrganization(organizationCode, organization));
    }

    @Operation(
            summary = "Delete an organization",
            description = "Deletes an organization by its code."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Organization deleted",
            content = @Content(mediaType = MediaType.TEXT_PLAIN_VALUE, schema = @Schema(implementation = String.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Organization not found",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorDetails.class))
    )
    @DeleteMapping("{organizationCode}")
    public ResponseEntity<String> deleteOrganization(@PathVariable String organizationCode) {
        organizationService.deleteOrganization(organizationCode);
        return ResponseEntity.ok(organizationCode + " deleted");
    }
}
