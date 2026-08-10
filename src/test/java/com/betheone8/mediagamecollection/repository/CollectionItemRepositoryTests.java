package com.betheone8.mediagamecollection.repository;

import com.betheone8.mediagamecollection.domain.BookDetail;
import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.GameDetail;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.ExperienceLog;
import com.betheone8.mediagamecollection.domain.ScreenDetail;
import com.betheone8.mediagamecollection.domain.Tag;
import com.betheone8.mediagamecollection.repository.TagRepository;
import com.betheone8.mediagamecollection.repository.ExperienceLogRepository;
import com.betheone8.mediagamecollection.service.CollectionItemService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.Predicate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Rollback
class CollectionItemRepositoryTests {

    @Autowired
    private CollectionItemRepository repository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private ExperienceLogRepository experienceLogRepository;

    @Autowired
    private CollectionItemService itemService;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void savesAndReloadsCollectionItemWithGeneratedValues() throws InterruptedException {
        CollectionItem item = new CollectionItem(
                "The Legend of Zelda: Breath of the Wild",
                MediaType.GAME,
                CollectionStatus.IN_PROGRESS
        );
        item.setOriginalTitle("ゼルダの伝説 ブレス オブ ザ ワイルド");
        item.setCoverUrl("https://example.com/covers/breath-of-the-wild.jpg");
        item.setDescription("An open-world action-adventure game.");
        item.setRating(new BigDecimal("9.5"));
        item.setPlatform("Nintendo Switch");
        item.setStartDate(LocalDate.of(2026, 8, 1));
        item.setFinishDate(LocalDate.of(2026, 8, 8));
        item.setNotes("Persistence test entry.");

        CollectionItem saved = repository.saveAndFlush(item);

        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());

        Long savedId = saved.getId();
        entityManager.clear();

        CollectionItem reloaded = repository.findById(savedId).orElseThrow();

        assertEquals(MediaType.GAME, reloaded.getMediaType());
        assertEquals(CollectionStatus.IN_PROGRESS, reloaded.getCollectionStatus());
        assertEquals(new BigDecimal("9.5"), reloaded.getRating());
        assertEquals("Nintendo Switch", reloaded.getPlatform());

        LocalDateTime createdAt = reloaded.getCreatedAt();
        LocalDateTime initialUpdatedAt = reloaded.getUpdatedAt();

        Thread.sleep(10);
        reloaded.setNotes("Updated persistence test entry.");
        repository.saveAndFlush(reloaded);
        entityManager.clear();

        CollectionItem updated = repository.findById(savedId).orElseThrow();

        assertEquals(createdAt, updated.getCreatedAt());
        assertTrue(updated.getUpdatedAt().isAfter(initialUpdatedAt));
    }

    @Test
    void rejectsRatingsOutsideRangeOrWithTooManyDecimalPlaces() {
        CollectionItem item = new CollectionItem("Rating validation", MediaType.BOOK, CollectionStatus.OWNED);

        assertThrows(IllegalArgumentException.class, () -> item.setRating(new BigDecimal("-0.1")));
        assertThrows(IllegalArgumentException.class, () -> item.setRating(new BigDecimal("10.1")));
        assertThrows(IllegalArgumentException.class, () -> item.setRating(new BigDecimal("8.55")));
    }

    @Test
    void findsByKeywordInTitleOrOriginalTitle() {
        repository.save(new CollectionItem("The Martian", MediaType.BOOK, CollectionStatus.WISHLIST));
        repository.save(new CollectionItem("Interstellar", MediaType.MOVIE, CollectionStatus.OWNED));
        CollectionItem withOriginalTitle = new CollectionItem(
                "Unknown title",
                MediaType.GAME,
                CollectionStatus.IN_PROGRESS
        );
        withOriginalTitle.setOriginalTitle("The Martian Game");
        repository.save(withOriginalTitle);

        Specification<CollectionItem> spec = (root, query, cb) -> {
            String pattern = "%martian%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("originalTitle")), pattern)
            );
        };

        List<CollectionItem> matches = repository.findAll(spec);

        assertEquals(2, matches.size());
    }

    @Test
    void searchesByCreatorsAcrossMediaSpecificDetails() {
        CollectionItem book = new CollectionItem("遥远星球", MediaType.BOOK, CollectionStatus.OWNED);
        BookDetail bookDetail = new BookDetail(book);
        bookDetail.setAuthor("Ursula Le Guin");
        book.setBookDetail(bookDetail);
        repository.save(book);

        CollectionItem movie = new CollectionItem("花样年华", MediaType.MOVIE, CollectionStatus.COMPLETED);
        ScreenDetail screenDetail = new ScreenDetail(movie);
        screenDetail.setDirector("Wong Kar Wai");
        screenDetail.setCast("Tony Leung, Maggie Cheung");
        movie.setScreenDetail(screenDetail);
        repository.save(movie);

        CollectionItem game = new CollectionItem("冥界冒险", MediaType.GAME, CollectionStatus.IN_PROGRESS);
        GameDetail gameDetail = new GameDetail(game);
        gameDetail.setDeveloper("Supergiant Games");
        gameDetail.setPublisher("Private Division");
        game.setGameDetail(gameDetail);
        repository.save(game);

        assertEquals("遥远星球", itemService.search("le guin", null, null, null, "titleAsc", 0).getContent().getFirst().getTitle());
        assertEquals("花样年华", itemService.search("maggie", null, null, null, "titleAsc", 0).getContent().getFirst().getTitle());
        assertEquals("冥界冒险", itemService.search("supergiant", null, null, null, "titleAsc", 0).getContent().getFirst().getTitle());
        assertEquals("冥界冒险", itemService.search("private division", null, null, null, "titleAsc", 0).getContent().getFirst().getTitle());
    }

    @Test
    void combinesFiltersSortsAndPaginates() {
        repository.save(new CollectionItem("Alpha Book", MediaType.BOOK, CollectionStatus.COMPLETED));
        repository.save(new CollectionItem("Beta Book", MediaType.BOOK, CollectionStatus.COMPLETED));
        repository.save(new CollectionItem("Gamma Book", MediaType.BOOK, CollectionStatus.IN_PROGRESS));
        repository.save(new CollectionItem("Delta Game", MediaType.GAME, CollectionStatus.COMPLETED));

        Specification<CollectionItem> spec = (root, query, cb) -> {
            Predicate type = cb.equal(root.get("mediaType"), MediaType.BOOK);
            Predicate status = cb.equal(root.get("collectionStatus"), CollectionStatus.COMPLETED);
            return cb.and(type, status);
        };

        Page<CollectionItem> firstPage = repository.findAll(
                spec,
                PageRequest.of(0, 1, Sort.by(Sort.Direction.DESC, "title"))
        );

        assertEquals(2, firstPage.getTotalElements());
        assertEquals(2, firstPage.getTotalPages());
        assertEquals("Beta Book", firstPage.getContent().get(0).getTitle());

        Page<CollectionItem> secondPage = repository.findAll(
                spec,
                PageRequest.of(1, 1, Sort.by(Sort.Direction.DESC, "title"))
        );

        assertEquals("Alpha Book", secondPage.getContent().get(0).getTitle());
    }

    @Test
    void returnsEmptyPageBeyondRange() {
        repository.save(new CollectionItem("Only Item", MediaType.BOOK, CollectionStatus.WISHLIST));

        Specification<CollectionItem> all = (root, query, cb) -> cb.conjunction();
        Page<CollectionItem> page = repository.findAll(
                all,
                PageRequest.of(5, 10)
        );

        assertEquals(0, page.getNumberOfElements());
        assertTrue(page.isEmpty());
    }

    @Test
    void persistsAndRemovesTypeDetailsWithItem() {
        CollectionItem book = new CollectionItem("Book with details", MediaType.BOOK, CollectionStatus.OWNED);
        BookDetail bookDetail = new BookDetail(book);
        bookDetail.setAuthor("J.R.R. Tolkien");
        bookDetail.setPublisher("Allen & Unwin");
        bookDetail.setIsbn("978-3-16-148410-0");
        bookDetail.setPublicationDate(LocalDate.of(1954, 7, 29));
        bookDetail.setTotalPages(423);
        book.setBookDetail(bookDetail);

        CollectionItem saved = repository.saveAndFlush(book);
        entityManager.clear();

        CollectionItem reloaded = repository.findById(saved.getId()).orElseThrow();

        assertNotNull(reloaded.getBookDetail());
        assertEquals("J.R.R. Tolkien", reloaded.getBookDetail().getAuthor());
        assertEquals(Integer.valueOf(423), reloaded.getBookDetail().getTotalPages());
        assertNull(reloaded.getScreenDetail());
        assertNull(reloaded.getGameDetail());

        reloaded.setMediaType(MediaType.GAME);
        GameDetail gameDetail = new GameDetail(reloaded);
        gameDetail.setDeveloper("FromSoftware");
        gameDetail.setPublisher("Bandai Namco");
        gameDetail.setCompleted(true);
        reloaded.setGameDetail(gameDetail);
        reloaded.setBookDetail(null);
        repository.saveAndFlush(reloaded);
        entityManager.clear();

        CollectionItem switched = repository.findById(saved.getId()).orElseThrow();

        assertNull(switched.getBookDetail());
        assertNotNull(switched.getGameDetail());
        assertEquals("FromSoftware", switched.getGameDetail().getDeveloper());
        assertEquals(Boolean.TRUE, switched.getGameDetail().getCompleted());
    }

    @Test
    void persistsTagsAndExperienceLogsAndCleansThemWithItem() {
        Tag tag = new Tag("favorite");
        tagRepository.saveAndFlush(tag);
        CollectionItem item = new CollectionItem("Tagged game", MediaType.GAME, CollectionStatus.IN_PROGRESS);
        item.addTag(tag);
        item.addExperienceLog(new ExperienceLog(item, "Great experience"));

        CollectionItem saved = repository.saveAndFlush(item);
        Long savedId = saved.getId();
        entityManager.clear();

        CollectionItem reloaded = repository.findById(savedId).orElseThrow();

        assertEquals(1, reloaded.getTags().size());
        assertEquals("favorite", reloaded.getTags().iterator().next().getName());
        assertEquals(1, reloaded.getExperienceLogs().size());
        assertEquals("Great experience", reloaded.getExperienceLogs().get(0).getContent());

        repository.delete(reloaded);
        repository.flush();
        entityManager.clear();

        assertTrue(repository.findById(savedId).isEmpty());
        Long logCount = entityManager.createQuery(
                "select count(l) from ExperienceLog l where l.collectionItem.id = :itemId",
                Long.class
        ).setParameter("itemId", savedId).getSingleResult();
        assertEquals(0L, logCount);
    }

    @Test
    void countsAndAggregatesForDashboard() {
        CollectionItem book = new CollectionItem("Count Book", MediaType.BOOK, CollectionStatus.COMPLETED);
        book.setRating(new BigDecimal("9.5"));
        book.setPlatform("PC");
        book.setFinishDate(LocalDate.of(2026, 3, 1));
        book.addExperienceLog(new ExperienceLog(book, "First log"));
        CollectionItem movie = new CollectionItem("Count Movie", MediaType.MOVIE, CollectionStatus.COMPLETED);
        movie.setRating(new BigDecimal("6.5"));
        movie.setPlatform("PC");
        movie.setFinishDate(LocalDate.of(2026, 5, 1));
        movie.addExperienceLog(new ExperienceLog(movie, "Second log"));
        CollectionItem game = new CollectionItem("Count Game", MediaType.GAME, CollectionStatus.IN_PROGRESS);
        game.setRating(new BigDecimal("4.5"));
        game.setPlatform("Steam");
        repository.saveAll(List.of(book, movie, game));

        assertEquals(1L, repository.countByMediaType(MediaType.BOOK));
        assertEquals(2L, repository.countByCollectionStatus(CollectionStatus.COMPLETED));
        assertEquals(3, repository.findAllRatings().size());
        assertEquals(2L, repository.findAllPlatforms().stream().filter("PC"::equals).count());

        List<Object[]> yearly = repository.countCompletedByYear();
        assertEquals(1, yearly.size());
        assertEquals(2026, ((Number) yearly.get(0)[0]).intValue());
        assertEquals(2L, ((Number) yearly.get(0)[1]).longValue());

        assertEquals(3, repository.findTop5ByOrderByCreatedAtDesc().size());
        assertEquals(2, repository.findTop5ByFinishDateIsNotNullOrderByFinishDateDesc().size());
        List<ExperienceLog> recentLogs = experienceLogRepository.findTop5ByOrderByRecordedAtDesc();
        assertEquals(2, recentLogs.size());
        assertTrue(recentLogs.stream()
                .map(log -> log.getCollectionItem().getTitle())
                .allMatch(title -> "Count Book".equals(title) || "Count Movie".equals(title)));
    }
}
