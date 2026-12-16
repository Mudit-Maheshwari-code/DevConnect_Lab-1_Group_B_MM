package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.ProjectCreateRequestDto;
import com.devconnect.DevConnect.dto.ProjectPatchRequestDto;
import com.devconnect.DevConnect.dto.ProjectPutRequestDto;
import com.devconnect.DevConnect.dto.ProjectResponseDto;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController extends BaseApiController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    public ResponseEntity<ProjectResponseDto> createProject(@RequestBody ProjectCreateRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(request));
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponseDto>> getAllProjects() {
        return listResponse(projectService.getAllProjects());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDto> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDto> replaceProject(
            @PathVariable Long id,
            @RequestBody ProjectPutRequestDto request) {
        return ResponseEntity.ok(projectService.replaceProject(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponseDto> updateProject(
            @PathVariable Long id,
            @RequestBody ProjectPatchRequestDto request) {
        return ResponseEntity.ok(projectService.updateProject(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponseDto>> getProjectsBySkill(@RequestParam String skill) {
        return listResponse(projectService.getProjectsBySkill(skill));
    }

    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectResponseDto>> getProjectsByDeveloperId(@PathVariable Long developerId) {
        return listResponse(projectService.getProjectsByDeveloperId(developerId));
    }
}
