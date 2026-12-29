package com.invoice.controller;
import java.nio.file.Path;
import java.util.List;

import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.invoice.dto.UpdateInvoiceRequest;
import com.invoice.entity.Invoice;
import com.invoice.entity.VerificationResult;
import com.invoice.service.InvoiceService;

import jakarta.validation.Valid;
@RestController @RequestMapping("/api/invoices") @CrossOrigin(origins="http://localhost:5173")
public class InvoiceController {
 private final InvoiceService service;public InvoiceController(InvoiceService s){service=s;}
 @PostMapping("/upload") public ResponseEntity<Invoice> upload(@RequestParam("file") MultipartFile file){return ResponseEntity.status(HttpStatus.CREATED).body(service.upload(file));}
 @GetMapping public List<Invoice> all(){return service.all();}
 @GetMapping("/{id}") public Invoice one(@PathVariable Long id){return service.get(id);}

@GetMapping("/{id}/file")
public ResponseEntity<FileSystemResource> file(@PathVariable Long id) {
    Path p = service.file(id);

    return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "inline; filename=\"" + p.getFileName() + "\""
            )
            .body(new FileSystemResource(p));
}

 @PostMapping("/{id}/extract") public Invoice extract(@PathVariable Long id){return service.extract(id);}
 @PutMapping("/{id}") public Invoice update(@PathVariable Long id,@Valid @RequestBody UpdateInvoiceRequest d){return service.update(id,d);}
 @PostMapping("/{id}/verify") public VerificationResult verify(@PathVariable Long id){return service.verify(id);}
 @PostMapping("/{id}/approve") public Invoice approve(@PathVariable Long id){return service.approve(id);}
 @PostMapping("/{id}/reject") public Invoice reject(@PathVariable Long id){return service.reject(id);}
}
