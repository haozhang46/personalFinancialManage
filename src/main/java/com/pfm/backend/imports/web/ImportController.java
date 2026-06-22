package com.pfm.backend.imports.web;

import com.pfm.backend.imports.service.ImportJobService;
import com.pfm.backend.imports.web.dto.ImportJobResponse;
import com.pfm.backend.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Imports")
@RestController
@RequestMapping("/api/imports")
public class ImportController {

    private final ImportJobService importJobService;

    public ImportController(ImportJobService importJobService) {
        this.importJobService = importJobService;
    }

    @Operation(summary = "Upload WeChat bill CSV and enqueue import job")
    @PostMapping("/wechat")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ImportJobResponse importWeChat(@CurrentUser Long userId,
                                          @RequestParam("file") MultipartFile file) {
        return importJobService.enqueueWeChatImport(userId, file);
    }

    @Operation(summary = "Get import job status")
    @GetMapping("/jobs/{id}")
    public ImportJobResponse getJob(@CurrentUser Long userId, @PathVariable Long id) {
        return importJobService.getJob(userId, id);
    }
}
