package com.example.demo.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.DocumentResponseDTO;
import com.example.demo.entity.Document;
import com.example.demo.entity.LegalCase;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.DocumentMapper;
import com.example.demo.repository.DocumentRepository;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final CaseService caseService;
    private final FileStorageService fileStorageService;
    private final DocumentMapper documentMapper;

    public DocumentService(DocumentRepository documentRepository, CaseService caseService,
            FileStorageService fileStorageService, DocumentMapper documentMapper) {
        this.documentRepository = documentRepository;
        this.caseService = caseService;
        this.fileStorageService = fileStorageService;
        this.documentMapper = documentMapper;
    }

    @Transactional
    public DocumentResponseDTO uploadDocument(Long caseId, MultipartFile file) {
        LegalCase legalCase = caseService.findCaseById(caseId);
        String storedFileName = fileStorageService.storeFile(file);

        Document document = new Document();
        document.setFileName(storedFileName);
        document.setOriginalFileName(file.getOriginalFilename());
        document.setContentType(file.getContentType());
        document.setFileSize(file.getSize());
        document.setFilePath(storedFileName);
        document.setLegalCase(legalCase);

        return documentMapper.toResponse(documentRepository.save(document));
    }

    @Transactional(readOnly = true)
    public List<DocumentResponseDTO> getDocumentsByCaseId(Long caseId) {
        caseService.findCaseById(caseId);
        return documentRepository.findByLegalCaseIdOrderByCreatedAtDesc(caseId).stream()
                .map(documentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Resource downloadDocument(Long documentId) {
        Document document = findDocumentById(documentId);
        try {
            return new UrlResource(fileStorageService.getFilePath(document.getFilePath()).toUri());
        } catch (Exception e) {
            throw new ResourceNotFoundException("Document file not found on disk");
        }
    }

    @Transactional(readOnly = true)
    public Document findDocumentById(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + id));
    }

    @Transactional
    public void deleteDocument(Long documentId) {
        Document document = findDocumentById(documentId);
        fileStorageService.deleteFile(document.getFilePath());
        documentRepository.delete(document);
    }
}
