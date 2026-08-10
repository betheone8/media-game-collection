package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.Tag;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import com.betheone8.mediagamecollection.repository.TagRepository;
import com.betheone8.mediagamecollection.web.form.CollectionItemForm;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Rollback
class BackupServiceTests {

    @Autowired
    private BackupService backupService;

    @Autowired
    private CollectionItemService itemService;

    @Autowired
    private CollectionItemRepository repository;

    @Autowired
    private TagRepository tagRepository;

    @Test
    void jsonRoundTripRestoresItemsAndSkipsDuplicates() {
        Tag tag = tagRepository.save(new Tag("科幻"));
        CollectionItem book = itemService.create(bookForm("JSON 书籍", tag));
        itemService.addExperienceLog(book.getId(), "第一次读完");
        itemService.create(gameForm("JSON 游戏"));

        String json = backupService.exportJson();
        assertTrue(json.contains("\"format\":\"mediashelf-backup\""));
        assertTrue(json.contains("\"version\":1"));
        assertTrue(json.contains("第一次读完"));

        repository.deleteAll();

        ImportResult result = backupService.importJson(json);
        assertEquals(2, result.total());
        assertEquals(2, result.importedCount());
        assertEquals(0, result.failedCount());
        assertEquals(2, repository.count());

        CollectionItem restored = findById("JSON 书籍");
        assertEquals(new BigDecimal("8.5"), restored.getRating());
        assertEquals(320, restored.getBookDetail().getTotalPages());
        assertEquals(320, restored.getBookDetail().getCurrentPages());
        assertEquals("科幻", restored.getTags().iterator().next().getName());
        assertEquals(1, restored.getExperienceLogs().size());
        assertEquals("第一次读完", restored.getExperienceLogs().get(0).getContent());

        ImportResult duplicate = backupService.importJson(json);
        assertEquals(2, duplicate.skippedDuplicatesCount());
        assertEquals(0, duplicate.importedCount());
        assertEquals(2, repository.count());
    }

    @Test
    void csvRoundTripRestoresItems() {
        Tag tag = tagRepository.save(new Tag("冒险"));
        CollectionItem book = itemService.create(bookForm("CSV 书籍", tag));
        itemService.addExperienceLog(book.getId(), "CSV 体验记录");

        String csv = backupService.exportCsv();
        assertTrue(csv.startsWith("title,originalTitle,mediaType,collectionStatus"));

        repository.deleteAll();

        ImportResult result = backupService.importCsv(csv);
        assertEquals(1, result.total());
        assertEquals(1, result.importedCount());
        assertEquals(0, result.failedCount());

        CollectionItem restored = findById("CSV 书籍");
        assertEquals("冒险", restored.getTags().iterator().next().getName());
        assertEquals("CSV 体验记录", restored.getExperienceLogs().get(0).getContent());
        assertEquals(320, restored.getBookDetail().getTotalPages());
    }

    @Test
    void rejectsUnsupportedJsonVersion() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> backupService.importJson("{\"format\":\"mediashelf-backup\",\"version\":99,\"items\":[]}")
        );
        assertTrue(exception.getMessage().contains("版本"));
    }

    @Test
    void rejectsNonBackupJson() {
        assertThrows(
                IllegalArgumentException.class,
                () -> backupService.importJson("{\"foo\":1}")
        );
    }

    @Test
    void csvImportReportsFailedRowWithoutStopping() {
        String csv = """
                title,mediaType,collectionStatus
                ,BOOK,COMPLETED
                合法条目,MOVIE,COMPLETED
                """;

        ImportResult result = backupService.importCsv(csv);
        assertEquals(2, result.total());
        assertEquals(1, result.importedCount());
        assertEquals(1, result.failedCount());
    }

    @Test
    void duplicateImportWithUnknownTagDoesNotCreateOrphanTag() {
        itemService.create(bookForm("重复条目", null));
        long tagCountBefore = tagRepository.count();
        String json = """
                {
                  "format": "mediashelf-backup",
                  "version": 1,
                  "items": [
                    {
                      "title": "重复条目",
                      "mediaType": "BOOK",
                      "collectionStatus": "OWNED",
                      "tags": ["不应创建的标签"]
                    }
                  ]
                }
                """;

        ImportResult result = backupService.importJson(json);

        assertEquals(1, result.skippedDuplicatesCount());
        assertEquals(tagCountBefore, tagRepository.count());
        assertTrue(tagRepository.findByNameIgnoreCase("不应创建的标签").isEmpty());
    }

    private CollectionItem findById(String title) {
        return repository.findAllByOrderByUpdatedAtDesc().stream()
                .filter(item -> item.getTitle().equals(title))
                .findFirst()
                .orElseThrow();
    }

    private static CollectionItemForm bookForm(String title, Tag tag) {
        CollectionItemForm form = new CollectionItemForm();
        form.setTitle(title);
        form.setMediaType(MediaType.BOOK);
        form.setCollectionStatus(CollectionStatus.COMPLETED);
        form.setRating(new BigDecimal("8.5"));
        form.setPlatform("纸质书");
        form.setStartDate(LocalDate.of(2026, 1, 1));
        form.setFinishDate(LocalDate.of(2026, 2, 1));
        form.setBookAuthor("作者甲");
        form.setBookPublisher("出版社乙");
        form.setBookIsbn("978-7-0000-0000-0");
        form.setBookTotalPages(320);
        form.setBookCurrentPages(320);
        if (tag != null) {
            form.setSelectedTagIds(Set.of(tag.getId()));
        }
        return form;
    }

    private static CollectionItemForm gameForm(String title) {
        CollectionItemForm form = new CollectionItemForm();
        form.setTitle(title);
        form.setMediaType(MediaType.GAME);
        form.setCollectionStatus(CollectionStatus.IN_PROGRESS);
        form.setRating(new BigDecimal("9.0"));
        form.setPlatform("Steam");
        form.setGameDeveloper("开发商丙");
        form.setGamePublisher("发行商丁");
        form.setGamePlaytimeHours(new BigDecimal("12.5"));
        form.setGameProgressPercent(60);
        return form;
    }
}
