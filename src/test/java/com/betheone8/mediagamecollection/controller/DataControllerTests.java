package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.service.BackupService;
import com.betheone8.mediagamecollection.service.ImportOutcome;
import com.betheone8.mediagamecollection.service.ImportResult;
import com.betheone8.mediagamecollection.service.ImportRowResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(DataController.class)
class DataControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BackupService backupService;

    @Test
    void showsManagePage() throws Exception {
        mockMvc.perform(get("/data"))
                .andExpect(status().isOk())
                .andExpect(view().name("data/manage"));
    }

    @Test
    void exportsJsonAsAttachment() throws Exception {
        when(backupService.exportJson()).thenReturn("{\"format\":\"mediashelf-backup\"}");

        mockMvc.perform(get("/data/export/json"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andExpect(content().string(containsString("mediashelf-backup")));
    }

    @Test
    void exportsCsvAsAttachment() throws Exception {
        when(backupService.exportCsv()).thenReturn("title,mediaType,collectionStatus\n");

        mockMvc.perform(get("/data/export/csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andExpect(content().string(containsString("collectionStatus")));
    }

    @Test
    void importsJsonAndRedirectsWithResult() throws Exception {
        ImportResult result = new ImportResult(List.of(
                new ImportRowResult(1, "书", ImportOutcome.IMPORTED, "已导入")
        ));
        when(backupService.importJson(anyString())).thenReturn(result);
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "backup.json",
                "application/json",
                "{\"items\":[]}".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/data/import").file(file))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/data"))
                .andExpect(flash().attribute("importResult", result));
        verify(backupService).importJson("{\"items\":[]}");
    }

    @Test
    void importsCsvAndRedirectsWithResult() throws Exception {
        ImportResult result = new ImportResult(List.of());
        when(backupService.importCsv(anyString())).thenReturn(result);
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "backup.csv",
                "text/csv",
                "title,mediaType,collectionStatus\n".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/data/import").file(file))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/data"))
                .andExpect(flash().attribute("importResult", result));
        verify(backupService).importCsv("title,mediaType,collectionStatus\n");
    }

    @Test
    void rejectsUnsupportedFileType() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "backup.txt",
                "text/plain",
                "x".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/data/import").file(file))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/data"))
                .andExpect(flash().attribute("importError", containsString("仅支持")));
        verifyNoInteractions(backupService);
    }

    @Test
    void rejectsEmptyFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "backup.json",
                "application/json",
                new byte[0]
        );

        mockMvc.perform(multipart("/data/import").file(file))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/data"))
                .andExpect(flash().attribute("importError", containsString("请先选择")));
        verifyNoInteractions(backupService);
    }

    @Test
    void showsImportErrorWhenServiceRejectsPayload() throws Exception {
        when(backupService.importJson(anyString()))
                .thenThrow(new IllegalArgumentException("不支持的备份版本：99"));
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "backup.json",
                "application/json",
                "{\"version\":99}".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/data/import").file(file))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/data"))
                .andExpect(flash().attribute("importError", containsString("不支持的备份版本")));
    }
}
