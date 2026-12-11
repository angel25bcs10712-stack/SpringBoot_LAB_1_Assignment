package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream().map(DeveloperResponseDTO::from).toList();
    }

    @Override
    public Optional<DeveloperResponseDTO> getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId).map(DeveloperResponseDTO::from);
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream().map(DeveloperResponseDTO::from).toList();
    }

    @Override
    public DeveloperResponseDTO createDeveloper(
            CreateDeveloperRequestDTO createDeveloperRequestDTO
    ) {

        if(developerRepository.existsByEmailOrPhoneNumber(
                createDeveloperRequestDTO.getEmail(), createDeveloperRequestDTO.getPhoneNumber())) {
            return null;
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(createDeveloperRequestDTO.getName());
        newDeveloper.setEmail(createDeveloperRequestDTO.getEmail());
        newDeveloper.setPhoneNumber(createDeveloperRequestDTO.getPhoneNumber());
        newDeveloper.setBio(createDeveloperRequestDTO.getBio());
        newDeveloper.setLinkedInURL(createDeveloperRequestDTO.getLinkedInUrl());
        newDeveloper.setGitHubURL(createDeveloperRequestDTO.getGithubUrl());
        newDeveloper.setYearsOfExperience(createDeveloperRequestDTO.getYearsOfExperience());
        newDeveloper.setSkills(resolveSkills(createDeveloperRequestDTO.getSkills()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);

        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long id, UpdateDeveloperRequestDTO request) {
        Optional<Developer> existing = developerRepository.findById(id);
        if (existing.isEmpty()) return null;
        if (duplicateContact(request.getEmail(), request.getPhoneNumber(), id)) return null;

        Developer developer = existing.get();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkills()));
        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long id, PatchDeveloperRequestDTO request) {
        Optional<Developer> existing = developerRepository.findById(id);
        if (existing.isEmpty()) return null;

        String email = request.getEmail() == null ? existing.get().getEmail() : request.getEmail();
        String phone = request.getPhoneNumber() == null ? existing.get().getPhoneNumber() : request.getPhoneNumber();
        if (duplicateContact(email, phone, id)) return null;

        Developer developer = existing.get();
        if (request.getName() != null) developer.setName(request.getName());
        if (request.getEmail() != null) developer.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) developer.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getLinkedInUrl() != null) developer.setLinkedInURL(request.getLinkedInUrl());
        if (request.getGithubUrl() != null) developer.setGitHubURL(request.getGithubUrl());
        if (request.getYearsOfExperience() != null) developer.setYearsOfExperience(request.getYearsOfExperience());
        if (request.getSkills() != null) developer.setSkills(resolveSkills(request.getSkills()));
        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    private boolean duplicateContact(String email, String phoneNumber, Long excludedId) {
        Optional<Developer> byEmail = developerRepository.findByEmail(email);
        if (byEmail.isPresent() && !byEmail.get().getDeveloperId().equals(excludedId)) return true;
        return developerRepository.findAll().stream()
                .anyMatch(d -> d.getPhoneNumber().equals(phoneNumber) && !d.getDeveloperId().equals(excludedId));
    }

    private List<Skill> resolveSkills(List<String> names) {
        if (names == null) return new ArrayList<>();
        List<Skill> result = new ArrayList<>();
        for (String name : names) {
            if (name == null || name.isBlank()) continue;
            Skill skill = skillRepository.findByNameIgnoreCase(name.trim())
                    .orElseGet(() -> skillRepository.save(new Skill(name.trim(), "General")));
            if (!result.contains(skill)) result.add(skill);
        }
        return result;
    }

}
