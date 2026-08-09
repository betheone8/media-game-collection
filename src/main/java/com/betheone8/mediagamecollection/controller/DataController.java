package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.service.BackupService;
import com.betheone8.mediagamecollection.service.ImportResult;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@Controller
@RequestMapping("/data")
public class DataController {

    private final BackupService backupService;

    public DataController(BackupService backupService) {
        this.backupService = backupService;
    }

    @GetMapping
    public String manage() {
        return "data/manage";
    }

    @GetMapping("/export/json")
    public ResponseEntity<byte[]> exportJson() {
        return download(
                backupService.exportJson(),
                "mediashelf-backup-" + LocalDate.now() + ".json",
                "application/json; charset=UTF-8"
        );
    }

    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportCsv() {
        return download(
                backupService.exportCsv(),
                "mediashelf-backup-" + LocalDate.now() + ".csv",
                "text/csv; charset=UTF-8"
        );
    }

    @PostMapping("/import")
    public String importFile(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
        if (file == null || file.isEmpty()) {
            redirectAttributes.addFlashAttribute("importError", "请先选择要导入的 JSON 或 CSV 文件。");
            return "redirect:/data";
        }
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        boolean json = name.endsWith(".json") || "application/json".equalsIgnoreCase(file.getContentType());
        boolean csv = name.endsWith(".csv")
                || "text/csv".equalsIgnoreCase(file.getContentType())
                || "application/csv".equalsIgnoreCase(file.getContentType());
        if (!json && !csv) {
            redirectAttributes.addFlashAttribute("importError", "仅支持 .json 或 .csv 文件。");
            return "redirect:/data";
        }
        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            ImportResult result = json
                    ? backupService.importJson(content)
                    : backupService.importCsv(content);
            redirectAttributes.addFlashAttribute("importResult", result);
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("importError", exception.getMessage());
        } catch (IOException exception) {
            redirectAttributes.addFlashAttribute("importError", "文件读取失败，请重试。");
        }
        return "redirect:/data";
    }

    private static ResponseEntity<byte[]> download(String content, String filename, String mediaType) {
        byte[] body = content.getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType(mediaType))
                .body(body);
    }
}
