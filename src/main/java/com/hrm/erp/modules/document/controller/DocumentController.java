package com.hrm.erp.modules.document.controller;

import com.hrm.erp.modules.document.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
@Tag(name = "Document Management", description = "Upload and download employee documents")
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping("/upload/{employeeId}")
    @Operation(summary = "Upload Employee Document")
    public ResponseEntity<String> uploadDocument(
            @PathVariable UUID employeeId,
            @RequestParam("file") MultipartFile file,
            @RequestHeader("X-User-Id") UUID uploadedBy) {
        
        String fileName = documentService.uploadDocument(employeeId, file, uploadedBy);
        return ResponseEntity.ok("File uploaded successfully: " + fileName);
    }

    @GetMapping("/download/{documentId}")
    @Operation(summary = "Download Employee Document")
    public ResponseEntity<Resource> downloadDocument(@PathVariable UUID documentId) {
        Resource resource = documentService.downloadDocument(documentId);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @DeleteMapping("/{documentId}")
    @Operation(summary = "Delete Employee Document")
    public ResponseEntity<String> deleteDocument(@PathVariable UUID documentId) {
        documentService.deleteDocument(documentId);
        return ResponseEntity.ok("Document deleted successfully");
    }

    @GetMapping("/employee/{employeeId}")
    @Operation(summary = "Get All Documents for Employee")
    public ResponseEntity<java.util.List<com.hrm.erp.modules.document.domain.EmployeeDocument>> getEmployeeDocuments(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(documentService.getDocumentsByEmployee(employeeId));
    }
}