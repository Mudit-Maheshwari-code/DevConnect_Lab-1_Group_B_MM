package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.DeveloperCreateRequestDto;
import com.devconnect.DevConnect.dto.DeveloperPatchRequestDto;
import com.devconnect.DevConnect.dto.DeveloperPutRequestDto;
import com.devconnect.DevConnect.dto.DeveloperResponseDto;
import com.devconnect.DevConnect.dto.SkillInputDto;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.EntityDtoMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final EntityDtoMapper mapper;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository,
                                EntityDtoMapper mapper) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDto> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(mapper::toDeveloperResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDto getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return mapper.toDeveloperResponseDto(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDto> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Query parameter 'skill' must not be blank.");
        }
        return developerRepository.findDevelopersBySkill(skill.trim()).stream()
                .map(mapper::toDeveloperResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDto createDeveloper(DeveloperCreateRequestDto request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        String name = requireNonBlank(request.getName(), "name");
        String email = requireNonBlank(request.getEmail(), "email");
        String phoneNumber = requireNonBlank(request.getPhoneNumber(), "phoneNumber");
        String bio = requireNonBlank(request.getBio(), "bio");
        String linkedInURL = normalizeNullable(request.getLinkedInURL());
        String githubInURL = normalizeNullable(request.getGithubInURL());

        validateUniquenessForCreate(email, phoneNumber, linkedInURL, githubInURL);

        Developer developer = new Developer();
        developer.setName(name);
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio(bio);
        developer.setCity(normalizeNullable(request.getCity()));
        developer.setLinkedInURL(linkedInURL);
        developer.setGithubInURL(githubInURL);
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkills()));

        Developer saved = developerRepository.save(developer);
        return mapper.toDeveloperResponseDto(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDto replaceDeveloper(Long developerId, DeveloperPutRequestDto request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        Developer existing = findDeveloperOrThrow(developerId);

        String name = requireNonBlank(request.getName(), "name");
        String email = requireNonBlank(request.getEmail(), "email");
        String phoneNumber = requireNonBlank(request.getPhoneNumber(), "phoneNumber");
        String bio = requireNonBlank(request.getBio(), "bio");
        String linkedInURL = normalizeNullable(request.getLinkedInURL());
        String githubInURL = normalizeNullable(request.getGithubInURL());

        validateUniquenessForUpdate(developerId, email, phoneNumber, linkedInURL, githubInURL);

        existing.setName(name);
        existing.setEmail(email);
        existing.setPhoneNumber(phoneNumber);
        existing.setBio(bio);
        existing.setCity(normalizeNullable(request.getCity()));
        existing.setLinkedInURL(linkedInURL);
        existing.setGithubInURL(githubInURL);
        existing.setYearsOfExperience(request.getYearsOfExperience());
        existing.setSkills(resolveSkills(request.getSkills()));

        Developer saved = developerRepository.saveAndFlush(existing);
        return mapper.toDeveloperResponseDto(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDto updateDeveloper(Long developerId, DeveloperPatchRequestDto request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        Developer existing = findDeveloperOrThrow(developerId);

        if (request.hasName()) {
            existing.setName(requireNonBlank(request.getName(), "name"));
        }
        if (request.hasEmail()) {
            String email = requireNonBlank(request.getEmail(), "email");
            if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
                throw new ConflictException("A developer with this email already exists: " + email);
            }
            existing.setEmail(email);
        }
        if (request.hasPhoneNumber()) {
            String phone = requireNonBlank(request.getPhoneNumber(), "phoneNumber");
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
                throw new ConflictException("A developer with this phoneNumber already exists: " + phone);
            }
            existing.setPhoneNumber(phone);
        }
        if (request.hasBio()) {
            existing.setBio(requireNonBlank(request.getBio(), "bio"));
        }
        if (request.hasCity()) {
            existing.setCity(normalizeNullable(request.getCity()));
        }
        if (request.hasLinkedInURL()) {
            String linkedIn = normalizeNullable(request.getLinkedInURL());
            if (linkedIn != null && developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedIn, developerId)) {
                throw new ConflictException("A developer with this linkedInURL already exists.");
            }
            existing.setLinkedInURL(linkedIn);
        }
        if (request.hasGithubInURL()) {
            String github = normalizeNullable(request.getGithubInURL());
            if (github != null && developerRepository.existsByGithubInURLAndDeveloperIdNot(github, developerId)) {
                throw new ConflictException("A developer with this githubInURL already exists.");
            }
            existing.setGithubInURL(github);
        }
        if (request.hasYearsOfExperience()) {
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.hasSkills()) {
            existing.setSkills(resolveSkills(request.getSkills()));
        }

        Developer saved = developerRepository.saveAndFlush(existing);
        return mapper.toDeveloperResponseDto(saved);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));
    }

    private void validateUniquenessForCreate(String email, String phoneNumber,
                                             String linkedInURL, String githubInURL) {
        if (developerRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("A developer with this email already exists: " + email);
        }
        if (developerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ConflictException("A developer with this phoneNumber already exists: " + phoneNumber);
        }
        if (linkedInURL != null && developerRepository.existsByLinkedInURL(linkedInURL)) {
            throw new ConflictException("A developer with this linkedInURL already exists.");
        }
        if (githubInURL != null && developerRepository.existsByGithubInURL(githubInURL)) {
            throw new ConflictException("A developer with this githubInURL already exists.");
        }
    }

    private void validateUniquenessForUpdate(Long developerId, String email, String phoneNumber,
                                             String linkedInURL, String githubInURL) {
        if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
            throw new ConflictException("A developer with this email already exists: " + email);
        }
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new ConflictException("A developer with this phoneNumber already exists: " + phoneNumber);
        }
        if (linkedInURL != null && developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedInURL, developerId)) {
            throw new ConflictException("A developer with this linkedInURL already exists.");
        }
        if (githubInURL != null && developerRepository.existsByGithubInURLAndDeveloperIdNot(githubInURL, developerId)) {
            throw new ConflictException("A developer with this githubInURL already exists.");
        }
    }

    private List<Skill> resolveSkills(List<SkillInputDto> skillInputs) {
        if (skillInputs == null || skillInputs.isEmpty()) {
            return new ArrayList<>();
        }
        // Preserve insertion order while deduplicating skills by ID
        Map<Long, Skill> resolvedById = new LinkedHashMap<>();
        for (SkillInputDto input : skillInputs) {
            if (input == null) {
                throw new BadRequestException("Skill entries must not be null.");
            }
            Skill skill;
            if (input.getSkillId() != null) {
                skill = skillRepository.findById(input.getSkillId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Skill not found with id: " + input.getSkillId()));
            } else if (input.getName() != null && !input.getName().isBlank()) {
                String skillName = input.getName().trim();
                skill = skillRepository.findByNameIgnoreCase(skillName)
                        .orElseGet(() -> {
                            String category = (input.getCategory() != null && !input.getCategory().isBlank())
                                    ? input.getCategory().trim()
                                    : "General";
                            return skillRepository.save(new Skill(skillName, category));
                        });
            } else {
                throw new BadRequestException("Each skill must specify either skillId or name.");
            }
            resolvedById.put(skill.getSkillId(), skill);
        }
        return new ArrayList<>(resolvedById.values());
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Field '" + fieldName + "' must not be null or blank.");
        }
        return value.trim();
    }

    private String normalizeNullable(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
