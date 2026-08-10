package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.BookDetail;
import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.ExperienceLog;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.Tag;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import com.betheone8.mediagamecollection.repository.TagRepository;
import com.betheone8.mediagamecollection.web.form.CollectionItemForm;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CollectionItemServiceTests {

    @Mock
    private CollectionItemRepository repository;

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private CollectionItemService service;

    @Test
    void findsItemsInMostRecentlyUpdatedOrder() {
        List<CollectionItem> items = List.of(
                new CollectionItem("Recently updated", MediaType.GAME, CollectionStatus.IN_PROGRESS),
                new CollectionItem("Older item", MediaType.BOOK, CollectionStatus.COMPLETED)
        );
        when(repository.findAllByOrderByUpdatedAtDesc()).thenReturn(items);

        List<CollectionItem> result = service.findAll();

        assertSame(items, result);
        verify(repository).findAllByOrderByUpdatedAtDesc();
    }

    @Test
    void searchesWithCombinedCriteriaAndPageable() {
        Page<CollectionItem> page = new PageImpl<>(List.of());
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        Page<CollectionItem> result = service.search(
                "ring",
                MediaType.GAME,
                CollectionStatus.IN_PROGRESS,
                "ratingDesc",
                1
        );

        assertSame(page, result);
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findAll(any(Specification.class), captor.capture());
        assertEquals(1, captor.getValue().getPageNumber());
        assertEquals(12, captor.getValue().getPageSize());
        assertEquals("rating", captor.getValue().getSort().getOrderFor("rating").getProperty());
        assertEquals(Sort.Direction.DESC, captor.getValue().getSort().getOrderFor("rating").getDirection());
    }

    @Test
    void clampsNegativePageAndFallsBackToDefaultSort() {
        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        service.search(null, null, null, "bogus", -5);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findAll(any(Specification.class), captor.capture());
        assertEquals(0, captor.getValue().getPageNumber());
        assertEquals("updatedAt", captor.getValue().getSort().getOrderFor("updatedAt").getProperty());
        assertEquals(Sort.Direction.DESC, captor.getValue().getSort().getOrderFor("updatedAt").getDirection());
    }

    @Test
    void createsBookItemWithBookDetailFields() {
        CollectionItemForm form = completeForm("Book title");
        form.setMediaType(MediaType.BOOK);
        form.setBookAuthor("J.R.R. Tolkien");
        form.setBookPublisher("Allen & Unwin");
        form.setBookIsbn("978-3-16-148410-0");
        form.setBookPublicationDate(LocalDate.of(1954, 7, 29));
        form.setBookTotalPages(423);
        when(repository.save(org.mockito.ArgumentMatchers.any(CollectionItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.create(form);

        ArgumentCaptor<CollectionItem> captor = ArgumentCaptor.forClass(CollectionItem.class);
        verify(repository).save(captor.capture());
        CollectionItem saved = captor.getValue();
        assertNotNull(saved.getBookDetail());
        assertEquals("J.R.R. Tolkien", saved.getBookDetail().getAuthor());
        assertEquals(Integer.valueOf(423), saved.getBookDetail().getTotalPages());
        assertNull(saved.getScreenDetail());
        assertNull(saved.getGameDetail());
    }

    @Test
    void createsMovieItemWithScreenDetailFields() {
        CollectionItemForm form = completeForm("Movie title");
        form.setMediaType(MediaType.MOVIE);
        form.setScreenDirector("Christopher Nolan");
        form.setScreenCast("Cillian Murphy, Emily Blunt");
        form.setScreenReleaseDate(LocalDate.of(2023, 7, 21));
        form.setScreenDurationMinutes(180);
        when(repository.save(org.mockito.ArgumentMatchers.any(CollectionItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.create(form);

        ArgumentCaptor<CollectionItem> captor = ArgumentCaptor.forClass(CollectionItem.class);
        verify(repository).save(captor.capture());
        CollectionItem saved = captor.getValue();
        assertNotNull(saved.getScreenDetail());
        assertEquals("Christopher Nolan", saved.getScreenDetail().getDirector());
        assertEquals(Integer.valueOf(180), saved.getScreenDetail().getDurationMinutes());
        assertNull(saved.getBookDetail());
        assertNull(saved.getGameDetail());
    }

    @Test
    void createsGameItemWithGameDetailFields() {
        CollectionItemForm form = completeForm("Game title");
        form.setGameDeveloper("FromSoftware");
        form.setGamePublisher("Bandai Namco");
        form.setGameReleaseDate(LocalDate.of(2022, 2, 25));
        form.setGamePlaytimeHours(new BigDecimal("85.5"));
        form.setGameCompleted(true);
        form.setGameAllAchievements(false);
        when(repository.save(org.mockito.ArgumentMatchers.any(CollectionItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.create(form);

        ArgumentCaptor<CollectionItem> captor = ArgumentCaptor.forClass(CollectionItem.class);
        verify(repository).save(captor.capture());
        CollectionItem saved = captor.getValue();
        assertNotNull(saved.getGameDetail());
        assertEquals("FromSoftware", saved.getGameDetail().getDeveloper());
        assertEquals(new BigDecimal("85.5"), saved.getGameDetail().getPlaytimeHours());
        assertEquals(Boolean.TRUE, saved.getGameDetail().getCompleted());
        assertNull(saved.getBookDetail());
        assertNull(saved.getScreenDetail());
    }

    @Test
    void clearsUnrelatedDetailsWhenMediaTypeChanges() {
        CollectionItem existing = new CollectionItem("Old book", MediaType.BOOK, CollectionStatus.OWNED);
        BookDetail bookDetail = new BookDetail(existing);
        bookDetail.setAuthor("Old author");
        existing.setBookDetail(bookDetail);

        CollectionItemForm form = completeForm("New game");
        form.setGameDeveloper("FromSoftware");
        when(repository.findWithDetailsById(8L)).thenReturn(Optional.of(existing));
        when(repository.save(same(existing))).thenReturn(existing);

        CollectionItem result = service.update(8L, form);

        assertNull(result.getBookDetail());
        assertNotNull(result.getGameDetail());
        assertEquals("FromSoftware", result.getGameDetail().getDeveloper());
    }

    @Test
    void skipsDetailWhenAllTypeFieldsBlank() {
        CollectionItemForm form = completeForm("Blank details");
        form.setMediaType(MediaType.BOOK);
        form.setBookAuthor("   ");
        form.setBookPublisher(null);
        form.setBookIsbn("");
        form.setBookPublicationDate(null);
        form.setBookTotalPages(null);
        when(repository.save(org.mockito.ArgumentMatchers.any(CollectionItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.create(form);

        ArgumentCaptor<CollectionItem> captor = ArgumentCaptor.forClass(CollectionItem.class);
        verify(repository).save(captor.capture());
        assertNull(captor.getValue().getBookDetail());
    }

    @Test
    void appliesSelectedTagsWhenCreating() {
        Tag first = new Tag("favorite");
        Tag second = new Tag("to-read");
        CollectionItemForm form = completeForm("Tagged item");
        form.setSelectedTagIds(Set.of(1L, 2L));
        when(tagRepository.findAllById(Set.of(1L, 2L))).thenReturn(List.of(first, second));
        when(repository.save(org.mockito.ArgumentMatchers.any(CollectionItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.create(form);

        ArgumentCaptor<CollectionItem> captor = ArgumentCaptor.forClass(CollectionItem.class);
        verify(repository).save(captor.capture());
        assertEquals(2, captor.getValue().getTags().size());
    }

    @Test
    void clearsTagsWhenNoneSelectedOnUpdate() {
        CollectionItem existing = new CollectionItem("Existing", MediaType.BOOK, CollectionStatus.OWNED);
        existing.addTag(new Tag("old"));
        CollectionItemForm form = completeForm("Updated");
        form.setSelectedTagIds(Set.of());
        when(repository.findWithDetailsById(8L)).thenReturn(Optional.of(existing));
        when(repository.save(same(existing))).thenReturn(existing);

        CollectionItem result = service.update(8L, form);

        assertEquals(0, result.getTags().size());
    }

    @Test
    void addsExperienceLogToExistingItem() {
        CollectionItem item = new CollectionItem("Item", MediaType.GAME, CollectionStatus.IN_PROGRESS);
        when(repository.findWithDetailsById(7L)).thenReturn(Optional.of(item));
        when(repository.save(same(item))).thenReturn(item);

        service.addExperienceLog(7L, "Great experience");

        assertEquals(1, item.getExperienceLogs().size());
        assertEquals("Great experience", item.getExperienceLogs().get(0).getContent());
        verify(repository).save(same(item));
    }

    @Test
    void rejectsBlankExperienceLog() {
        assertThrows(IllegalArgumentException.class, () -> service.addExperienceLog(7L, "   "));

        verify(repository, never()).save(any());
    }

    @Test
    void rejectsExperienceLogLongerThanDatabaseByteLimit() {
        CollectionItem item = new CollectionItem("Item", MediaType.BOOK, CollectionStatus.IN_PROGRESS);
        when(repository.findWithDetailsById(7L)).thenReturn(Optional.of(item));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.addExperienceLog(7L, "中".repeat(86))
        );

        assertTrue(exception.getMessage().contains("255 字节"));
        verify(repository, never()).save(any());
        assertTrue(item.getExperienceLogs().isEmpty());
    }

    @Test
    void rejectsBookProgressBeyondTotalPages() {
        CollectionItemForm form = completeForm("Bad book progress");
        form.setMediaType(MediaType.BOOK);
        form.setBookTotalPages(100);
        form.setBookCurrentPages(101);

        assertThrows(IllegalArgumentException.class, () -> service.create(form));

        verify(repository, never()).save(any());
    }

    @Test
    void rejectsScreenProgressBeyondTotalEpisodes() {
        CollectionItemForm form = completeForm("Bad screen progress");
        form.setMediaType(MediaType.SERIES);
        form.setScreenTotalEpisodes(10);
        form.setScreenCurrentEpisode(11);

        assertThrows(IllegalArgumentException.class, () -> service.create(form));

        verify(repository, never()).save(any());
    }

    @Test
    void rejectsGameProgressOutOfRange() {
        CollectionItemForm form = completeForm("Bad game progress");
        form.setGameProgressPercent(101);

        assertThrows(IllegalArgumentException.class, () -> service.create(form));

        verify(repository, never()).save(any());
    }

    @Test
    void getsExistingItemAndMapsItToAnEditForm() {
        CollectionItem item = completeItem("Existing title");
        when(repository.findWithDetailsById(7L)).thenReturn(Optional.of(item));

        assertSame(item, service.getById(7L));

        CollectionItemForm form = service.getForm(7L);
        assertEquals("Existing title", form.getTitle());
        assertEquals("Original title", form.getOriginalTitle());
        assertEquals(MediaType.MOVIE, form.getMediaType());
        assertEquals(CollectionStatus.COMPLETED, form.getCollectionStatus());
        assertEquals("https://example.com/cover.jpg", form.getCoverUrl());
        assertEquals("Description", form.getDescription());
        assertEquals(new BigDecimal("8.5"), form.getRating());
        assertEquals("Blu-ray", form.getPlatform());
        assertEquals(LocalDate.of(2026, 1, 2), form.getStartDate());
        assertEquals(LocalDate.of(2026, 1, 3), form.getFinishDate());
        assertEquals("Notes", form.getNotes());
        verify(repository, org.mockito.Mockito.times(2)).findWithDetailsById(7L);
    }

    @Test
    void createsItemFromAllEditableFormFields() {
        CollectionItemForm form = completeForm("New title");
        when(repository.save(org.mockito.ArgumentMatchers.any(CollectionItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CollectionItem result = service.create(form);

        ArgumentCaptor<CollectionItem> captor = ArgumentCaptor.forClass(CollectionItem.class);
        verify(repository).save(captor.capture());
        CollectionItem saved = captor.getValue();
        assertSame(saved, result);
        assertItemMatchesForm(saved, form);
    }

    @Test
    void updatesTheExistingManagedItemInsteadOfReplacingIt() {
        CollectionItem existing = new CollectionItem(
                "Old title",
                MediaType.BOOK,
                CollectionStatus.WISHLIST
        );
        CollectionItemForm form = completeForm("Updated title");
        when(repository.findWithDetailsById(8L)).thenReturn(Optional.of(existing));
        when(repository.save(same(existing))).thenReturn(existing);

        CollectionItem result = service.update(8L, form);

        assertSame(existing, result);
        assertItemMatchesForm(existing, form);
        verify(repository).save(same(existing));
    }

    @Test
    void deletesTheExistingItem() {
        CollectionItem item = new CollectionItem("Delete me", MediaType.SERIES, CollectionStatus.DROPPED);
        when(repository.findWithDetailsById(9L)).thenReturn(Optional.of(item));

        service.delete(9L);

        verify(repository).delete(same(item));
    }

    @Test
    void rejectsCreateWhenFinishDateIsBeforeStartDate() {
        CollectionItemForm form = completeForm("Bad dates");
        form.setStartDate(LocalDate.of(2026, 5, 2));
        form.setFinishDate(LocalDate.of(2026, 5, 1));

        assertThrows(IllegalArgumentException.class, () -> service.create(form));

        verify(repository, never()).save(any());
    }

    @Test
    void rejectsUpdateWhenFinishDateIsBeforeStartDate() {
        CollectionItemForm form = completeForm("Bad dates");
        form.setStartDate(LocalDate.of(2026, 5, 2));
        form.setFinishDate(LocalDate.of(2026, 5, 1));

        assertThrows(IllegalArgumentException.class, () -> service.update(8L, form));

        verify(repository, never()).save(any());
    }

    @Test
    void throwsDomainExceptionWhenItemDoesNotExist() {
        when(repository.findWithDetailsById(404L)).thenReturn(Optional.empty());

        CollectionItemNotFoundException exception = assertThrows(
                CollectionItemNotFoundException.class,
                () -> service.getById(404L)
        );

        assertTrue(exception.getMessage().contains("404"));
    }

    private static CollectionItem completeItem(String title) {
        CollectionItem item = new CollectionItem(title, MediaType.MOVIE, CollectionStatus.COMPLETED);
        item.setOriginalTitle("Original title");
        item.setCoverUrl("https://example.com/cover.jpg");
        item.setDescription("Description");
        item.setRating(new BigDecimal("8.5"));
        item.setPlatform("Blu-ray");
        item.setStartDate(LocalDate.of(2026, 1, 2));
        item.setFinishDate(LocalDate.of(2026, 1, 3));
        item.setNotes("Notes");
        return item;
    }

    private static CollectionItemForm completeForm(String title) {
        CollectionItemForm form = new CollectionItemForm();
        form.setTitle(title);
        form.setOriginalTitle("Original form title");
        form.setMediaType(MediaType.GAME);
        form.setCollectionStatus(CollectionStatus.IN_PROGRESS);
        form.setCoverUrl("https://example.com/form-cover.jpg");
        form.setDescription("Form description");
        form.setRating(new BigDecimal("9.0"));
        form.setPlatform("PC");
        form.setStartDate(LocalDate.of(2026, 2, 3));
        form.setFinishDate(LocalDate.of(2026, 2, 5));
        form.setNotes("Form notes");
        return form;
    }

    private static void assertItemMatchesForm(CollectionItem item, CollectionItemForm form) {
        assertEquals(form.getTitle(), item.getTitle());
        assertEquals(form.getOriginalTitle(), item.getOriginalTitle());
        assertEquals(form.getMediaType(), item.getMediaType());
        assertEquals(form.getCollectionStatus(), item.getCollectionStatus());
        assertEquals(form.getCoverUrl(), item.getCoverUrl());
        assertEquals(form.getDescription(), item.getDescription());
        assertEquals(form.getRating(), item.getRating());
        assertEquals(form.getPlatform(), item.getPlatform());
        assertEquals(form.getStartDate(), item.getStartDate());
        assertEquals(form.getFinishDate(), item.getFinishDate());
        assertEquals(form.getNotes(), item.getNotes());
    }
}
