package com.shobakaBarabaka.infSys3.controller;

import com.shobakaBarabaka.infSys3.dto.ImportOperationResponse;
import com.shobakaBarabaka.infSys3.dto.ImportResultResponse;
import com.shobakaBarabaka.infSys3.dto.PageResponse;
import com.shobakaBarabaka.infSys3.service.ImportHistoryService;
import com.shobakaBarabaka.infSys3.service.ImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
public class ImportController {

    private final ImportService importService;
    private final ImportHistoryService history;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportResultResponse upload(@RequestParam("file") MultipartFile file,
                                       Authentication auth) {
        return importService.importFile(file, auth.getName());
    }

    @GetMapping("/history")
    public PageResponse<ImportOperationResponse> history(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication auth) {
        return history.history(auth.getName(), isAdmin(auth), page, size);
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<byte[]> file(@PathVariable Long id, Authentication auth) {
        ImportService.StoredFile f = importService.download(id, auth.getName(), isAdmin(auth));
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(f.fileName(), StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.APPLICATION_JSON)
                .contentLength(f.content().length)
                .body(f.content());
    }

    private static boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}