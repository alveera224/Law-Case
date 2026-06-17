package com.example.demo.mapper;

import org.springframework.stereotype.Component;

import com.example.demo.dto.LawyerRequestDTO;
import com.example.demo.dto.LawyerResponseDTO;
import com.example.demo.entity.Lawyer;

@Component
public class LawyerMapper {

    public void updateEntity(LawyerRequestDTO request, Lawyer lawyer) {
        lawyer.setFullName(request.getFullName());
        lawyer.setEmail(request.getEmail());
        lawyer.setPhone(request.getPhone());
        lawyer.setSpecialization(request.getSpecialization());
        lawyer.setExperienceYears(request.getExperienceYears());
    }

    public Lawyer toEntity(LawyerRequestDTO request) {
        Lawyer lawyer = new Lawyer();
        updateEntity(request, lawyer);
        return lawyer;
    }

    public LawyerResponseDTO toResponse(Lawyer lawyer) {
        LawyerResponseDTO response = new LawyerResponseDTO();
        response.setId(lawyer.getId());
        response.setFullName(lawyer.getFullName());
        response.setEmail(lawyer.getEmail());
        response.setPhone(lawyer.getPhone());
        response.setSpecialization(lawyer.getSpecialization());
        response.setExperienceYears(lawyer.getExperienceYears());
        response.setCreatedAt(lawyer.getCreatedAt());
        response.setUpdatedAt(lawyer.getUpdatedAt());
        return response;
    }
}
