package com.hrm.erp.modules.document.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

public interface DocumentService {
    String uploadDocument(UUID employeeId, MultipartFile file, UUID uploadedBy);
    Resource downloadDocument(UUID documentId);
    void deleteDocument(UUID documentId);
    java.util.List<com.hrm.erp.modules.document.domain.EmployeeDocument> getDocumentsByEmployee(UUID employeeId);
}