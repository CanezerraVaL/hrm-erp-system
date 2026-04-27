package com.hrm.erp.modules.document.service;

import com.hrm.erp.modules.document.config.StorageProperties;
import com.hrm.erp.modules.document.domain.EmployeeDocument;
import com.hrm.erp.modules.document.repository.DocumentRepository;
import com.hrm.erp.modules.employee.domain.Employee;
import com.hrm.erp.modules.employee.repository.EmployeeRepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final EmployeeRepository employeeRepository;
    private final StorageProperties properties;
    private final Path rootLocation;

    public DocumentServiceImpl(DocumentRepository documentRepository, 
                               EmployeeRepository employeeRepository,
                               StorageProperties properties) {
        this.documentRepository = documentRepository;
        this.employeeRepository = employeeRepository;
        this.properties = properties;
        this.rootLocation = Paths.get(properties.getUploadDir());
    }

    @Override
    public String uploadDocument(UUID employeeId, MultipartFile file, UUID uploadedBy) {
        try {
            if (file.isEmpty()) throw new RuntimeException("Failed to store empty file.");
            if (file.getSize() > 5 * 1024 * 1024) throw new RuntimeException("File too large (Max 5MB).");

            String ext = getExtension(file.getOriginalFilename());
            if (!ext.equals("pdf") && !ext.equals("jpg") && !ext.equals("png") && !ext.equals("jpeg")) 
                throw new RuntimeException("Invalid file type. Only PDF, JPG, PNG allowed.");

            String datePath = LocalDate.now().toString().replace("-", "/");
            Path targetDir = Paths.get(rootLocation.toString(), datePath);
            if (!Files.exists(targetDir)) Files.createDirectories(targetDir);

            String storedFileName = UUID.randomUUID().toString() + "." + ext;
            Path targetFile = targetDir.resolve(storedFileName);
            
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);

            // ✅ FIX: Fetch Employee Entity first
            Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + employeeId));

            EmployeeDocument doc = EmployeeDocument.builder()
                .employee(employee) // ✅ Use Entity, not ID
                .fileNameOriginal(file.getOriginalFilename())
                .fileNameStored(storedFileName)
                .filePath(datePath)
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .uploadedBy(uploadedBy)
                .build();
            
            documentRepository.save(doc);
            return storedFileName;

        } catch (IOException e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }

    @Override
    public Resource downloadDocument(UUID documentId) {
        EmployeeDocument doc = documentRepository.findById(documentId)
            .orElseThrow(() -> new RuntimeException("File not found"));
        
        try {
            Path file = Paths.get(properties.getUploadDir(), doc.getFilePath(), doc.getFileNameStored());
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) return resource;
            else throw new RuntimeException("Could not read file");
        } catch (MalformedURLException e) {
            throw new RuntimeException("Error reading file", e);
        }
    }

    @Override
    public void deleteDocument(UUID documentId) {
        documentRepository.deleteById(documentId);
    }

    @Override
    public java.util.List<EmployeeDocument> getDocumentsByEmployee(UUID employeeId) {
        return documentRepository.findByEmployeeId(employeeId);
    }

    private String getExtension(String filename) {
        if (filename == null) return "";
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }
}