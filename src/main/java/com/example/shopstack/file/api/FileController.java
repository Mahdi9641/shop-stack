package com.example.shopstack.file.api;

import com.example.shopstack.file.application.FileService;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController @RequestMapping("/api/files")
public class FileController {
  private final FileService fileService;
  public FileController(FileService fileService){ this.fileService = fileService; }

  @PostMapping(value="/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @PreAuthorize("hasRole('ADMIN')")
  public Map<String,String> upload(@RequestParam("file") MultipartFile file) throws IOException {
    var key = "uploads/" + file.getOriginalFilename();
    fileService.put(key, file.getBytes(), file.getContentType());
    String url = fileService.presignGet(key, 30);
    return Map.of("key", key, "url", url);
  }
}
