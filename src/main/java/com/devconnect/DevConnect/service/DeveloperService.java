package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.DeveloperCreateRequestDto;
import com.devconnect.DevConnect.dto.DeveloperPatchRequestDto;
import com.devconnect.DevConnect.dto.DeveloperPutRequestDto;
import com.devconnect.DevConnect.dto.DeveloperResponseDto;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponseDto> getAllDevelopers();

    DeveloperResponseDto getDeveloperById(Long developerId);

    List<DeveloperResponseDto> getDevelopersBySkill(String skill);

    DeveloperResponseDto createDeveloper(DeveloperCreateRequestDto request);

    DeveloperResponseDto replaceDeveloper(Long developerId, DeveloperPutRequestDto request);

    DeveloperResponseDto updateDeveloper(Long developerId, DeveloperPatchRequestDto request);
}
