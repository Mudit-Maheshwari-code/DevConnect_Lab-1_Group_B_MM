package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.DeveloperCreateRequestDto;
import com.devconnect.DevConnect.dto.DeveloperPatchRequestDto;
import com.devconnect.DevConnect.dto.DeveloperPutRequestDto;
import com.devconnect.DevConnect.dto.DeveloperResponseDto;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController extends BaseApiController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping
    public ResponseEntity<List<DeveloperResponseDto>> getAllDevelopers() {
        return listResponse(developerService.getAllDevelopers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDto> getDeveloperById(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponseDto>> getDevelopersBySkill(@RequestParam String skill) {
        return listResponse(developerService.getDevelopersBySkill(skill));
    }

    @PostMapping
    public ResponseEntity<DeveloperResponseDto> createDeveloper(@RequestBody DeveloperCreateRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(developerService.createDeveloper(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDto> replaceDeveloper(
            @PathVariable Long id,
            @RequestBody DeveloperPutRequestDto request) {
        return ResponseEntity.ok(developerService.replaceDeveloper(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDto> updateDeveloper(
            @PathVariable Long id,
            @RequestBody DeveloperPatchRequestDto request) {
        return ResponseEntity.ok(developerService.updateDeveloper(id, request));
    }
}
