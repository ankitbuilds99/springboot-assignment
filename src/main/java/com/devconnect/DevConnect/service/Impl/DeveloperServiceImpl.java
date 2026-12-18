package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    public PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(
            int page,
            int size,
            String sortBy,
            String order
    ) {

        Sort sort;
        if (order == null || order.equalsIgnoreCase("ASC")) {
            sort = Sort.by(sortBy).ascending();
        } else {
            sort = Sort.by(sortBy).descending();
        }

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be non-negative and size must be between 1 and 100");
        }
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Developer> developerPage = developerRepository.findAll(pageable);

        PageResponseDTO<DeveloperResponseDTO> response = new PageResponseDTO<>();
        response.setContent(developerPage.getContent().stream().map(DeveloperResponseDTO::from).toList());
        response.setTotalElements(developerPage.getTotalElements());
        response.setTotalPages(developerPage.getTotalPages());
        response.setPage(developerPage.getNumber());
        response.setSize(developerPage.getSize());
        response.setFirst(developerPage.isFirst());
        response.setLast(developerPage.isLast());
        response.setEmpty(developerPage.isEmpty());
        return response;
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer =  developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", developerId
                ));

        return DeveloperResponseDTO.from(developer);
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if(skill == null || skill.isEmpty()){
            throw new IllegalArgumentException("Skill cannot be null or empty");
        }

        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(DeveloperResponseDTO::from).toList();
    }

    @Override
    public DeveloperResponseDTO createDeveloper(
            CreateDeveloperRequestDTO createDeveloperRequestDTO
    ) {

        Optional<Developer> developerSearchByEmail = developerRepository.findByEmail(
                createDeveloperRequestDTO.getEmail());

        if(developerSearchByEmail.isPresent()){
            throw new DuplicateResourceException(
                    "Developer", "email", createDeveloperRequestDTO.getEmail());
        }

        Optional<Developer> developerSearchByPhoneNumber = developerRepository.findByPhoneNumber(
                createDeveloperRequestDTO.getPhoneNumber());

        if(developerSearchByPhoneNumber.isPresent()){
            throw new DuplicateResourceException(
                    "Developer", "PhoneNumber", createDeveloperRequestDTO.getPhoneNumber());
        }


        Developer newDeveloper = new Developer();
        newDeveloper.setName(createDeveloperRequestDTO.getName());
        newDeveloper.setEmail(createDeveloperRequestDTO.getEmail());
        newDeveloper.setPhoneNumber(createDeveloperRequestDTO.getPhoneNumber());
        newDeveloper.setBio(createDeveloperRequestDTO.getBio());
        newDeveloper.setLinkedInURL(createDeveloperRequestDTO.getLinkedInUrl());
        newDeveloper.setGitHubURL(createDeveloperRequestDTO.getGithubUrl());
        newDeveloper.setYearsOfExperience(createDeveloperRequestDTO.getYearsOfExperience());

        Developer savedDeveloper = developerRepository.save(newDeveloper);

        return DeveloperResponseDTO.from(savedDeveloper);
    }

}
