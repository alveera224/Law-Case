package com.example.demo.mapper;

import org.springframework.stereotype.Component;

import com.example.demo.dto.DocumentResponseDTO;
import com.example.demo.entity.Document;

@Component
public class DocumentMapper {

    public DocumentResponseDTO toResponse(Document document) {
        DocumentResponseDTO response = new DocumentResponseDTO();
        response.setId(document.getId());
        response.setFileName(document.getFileName());
        response.setOriginalFileName(document.getOriginalFileName());
        response.setContentType(document.getContentType());
        response.setFileSize(document.getFileSize());
        response.setCaseId(document.getLegalCase().getId());
        response.setCaseNumber(document.getLegalCase().getCaseNumber());
        if (document.getCreatedAt() != null) {
            response.setCreatedAt(document.getCreatedAt().toString());
        }
        return response;
    }
}
