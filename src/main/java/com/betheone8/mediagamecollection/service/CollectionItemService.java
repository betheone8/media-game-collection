package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.BookDetail;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.GameDetail;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.ScreenDetail;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import com.betheone8.mediagamecollection.web.form.CollectionItemForm;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CollectionItemService {

    private static final int PAGE_SIZE = 12;

    private final CollectionItemRepository repository;

    public CollectionItemService(CollectionItemRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CollectionItem> findAll() {
        return repository.findAllByOrderByUpdatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Page<CollectionItem> search(
            String keyword,
            MediaType mediaType,
            CollectionStatus collectionStatus,
            String sort,
            int page
    ) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE, toSort(sort));
        return repository.findAll(toSpecification(keyword, mediaType, collectionStatus), pageable);
    }

    @Transactional(readOnly = true)
    public CollectionItem getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new CollectionItemNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public CollectionItemForm getForm(Long id) {
        return CollectionItemForm.from(getById(id));
    }

    @Transactional
    public CollectionItem create(CollectionItemForm form) {
        requireValidDateRange(form);
        CollectionItem item = new CollectionItem(
                required(form.getTitle()),
                form.getMediaType(),
                form.getCollectionStatus()
        );
        applyEditableFields(item, form);
        applyTypeDetails(item, form);
        return repository.save(item);
    }

    @Transactional
    public CollectionItem update(Long id, CollectionItemForm form) {
        requireValidDateRange(form);
        CollectionItem item = repository.findById(id)
                .orElseThrow(() -> new CollectionItemNotFoundException(id));
        item.setTitle(required(form.getTitle()));
        item.setMediaType(form.getMediaType());
        item.setCollectionStatus(form.getCollectionStatus());
        applyEditableFields(item, form);
        applyTypeDetails(item, form);
        return repository.save(item);
    }

    @Transactional
    public void delete(Long id) {
        CollectionItem item = repository.findById(id)
                .orElseThrow(() -> new CollectionItemNotFoundException(id));
        repository.delete(item);
    }

    private static void applyEditableFields(CollectionItem item, CollectionItemForm form) {
        item.setOriginalTitle(optional(form.getOriginalTitle()));
        item.setCoverUrl(optional(form.getCoverUrl()));
        item.setDescription(optional(form.getDescription()));
        item.setRating(form.getRating());
        item.setPlatform(optional(form.getPlatform()));
        item.setStartDate(form.getStartDate());
        item.setFinishDate(form.getFinishDate());
        item.setNotes(optional(form.getNotes()));
    }

    private static String required(String value) {
        return value == null ? null : value.trim();
    }

    private static String optional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static void requireValidDateRange(CollectionItemForm form) {
        if (form.getStartDate() != null && form.getFinishDate() != null
                && form.getFinishDate().isBefore(form.getStartDate())) {
            throw new IllegalArgumentException("finishDate must not be before startDate");
        }
    }

    private static void applyTypeDetails(CollectionItem item, CollectionItemForm form) {
        switch (form.getMediaType()) {
            case BOOK -> applyBookDetail(item, form);
            case MOVIE, SERIES -> applyScreenDetail(item, form);
            case GAME -> applyGameDetail(item, form);
            default -> throw new IllegalArgumentException("unsupported mediaType");
        }
    }

    private static void applyBookDetail(CollectionItem item, CollectionItemForm form) {
        item.setScreenDetail(null);
        item.setGameDetail(null);
        if (isBlank(form.getBookAuthor())
                && isBlank(form.getBookPublisher())
                && isBlank(form.getBookIsbn())
                && form.getBookPublicationDate() == null
                && form.getBookTotalPages() == null) {
            item.setBookDetail(null);
            return;
        }
        BookDetail detail = item.getBookDetail();
        if (detail == null) {
            detail = new BookDetail(item);
            item.setBookDetail(detail);
        }
        detail.setAuthor(optional(form.getBookAuthor()));
        detail.setPublisher(optional(form.getBookPublisher()));
        detail.setIsbn(optional(form.getBookIsbn()));
        detail.setPublicationDate(form.getBookPublicationDate());
        detail.setTotalPages(form.getBookTotalPages());
    }

    private static void applyScreenDetail(CollectionItem item, CollectionItemForm form) {
        item.setBookDetail(null);
        item.setGameDetail(null);
        if (isBlank(form.getScreenDirector())
                && isBlank(form.getScreenCast())
                && form.getScreenReleaseDate() == null
                && form.getScreenDurationMinutes() == null
                && form.getScreenTotalEpisodes() == null) {
            item.setScreenDetail(null);
            return;
        }
        ScreenDetail detail = item.getScreenDetail();
        if (detail == null) {
            detail = new ScreenDetail(item);
            item.setScreenDetail(detail);
        }
        detail.setDirector(optional(form.getScreenDirector()));
        detail.setCast(optional(form.getScreenCast()));
        detail.setReleaseDate(form.getScreenReleaseDate());
        detail.setDurationMinutes(form.getScreenDurationMinutes());
        detail.setTotalEpisodes(form.getScreenTotalEpisodes());
    }

    private static void applyGameDetail(CollectionItem item, CollectionItemForm form) {
        item.setBookDetail(null);
        item.setScreenDetail(null);
        if (isBlank(form.getGameDeveloper())
                && isBlank(form.getGamePublisher())
                && form.getGameReleaseDate() == null
                && form.getGamePlaytimeHours() == null
                && !Boolean.TRUE.equals(form.getGameCompleted())
                && !Boolean.TRUE.equals(form.getGameAllAchievements())) {
            item.setGameDetail(null);
            return;
        }
        GameDetail detail = item.getGameDetail();
        if (detail == null) {
            detail = new GameDetail(item);
            item.setGameDetail(detail);
        }
        detail.setDeveloper(optional(form.getGameDeveloper()));
        detail.setPublisher(optional(form.getGamePublisher()));
        detail.setReleaseDate(form.getGameReleaseDate());
        detail.setPlaytimeHours(form.getGamePlaytimeHours());
        detail.setCompleted(form.getGameCompleted());
        detail.setAllAchievements(form.getGameAllAchievements());
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static Specification<CollectionItem> toSpecification(
            String keyword,
            MediaType mediaType,
            CollectionStatus collectionStatus
    ) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), pattern),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("originalTitle")), pattern)
                ));
            }
            if (mediaType != null) {
                predicates.add(criteriaBuilder.equal(root.get("mediaType"), mediaType));
            }
            if (collectionStatus != null) {
                predicates.add(criteriaBuilder.equal(root.get("collectionStatus"), collectionStatus));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static Sort toSort(String sort) {
        return switch (sort == null ? "" : sort) {
            case "titleAsc" -> Sort.by(Sort.Direction.ASC, "title");
            case "titleDesc" -> Sort.by(Sort.Direction.DESC, "title");
            case "ratingAsc" -> Sort.by(Sort.Direction.ASC, "rating");
            case "ratingDesc" -> Sort.by(Sort.Direction.DESC, "rating");
            case "createdAtAsc" -> Sort.by(Sort.Direction.ASC, "createdAt");
            case "createdAtDesc" -> Sort.by(Sort.Direction.DESC, "createdAt");
            case "finishDateAsc" -> Sort.by(Sort.Direction.ASC, "finishDate");
            case "finishDateDesc" -> Sort.by(Sort.Direction.DESC, "finishDate");
            case "updatedAtAsc" -> Sort.by(Sort.Direction.ASC, "updatedAt");
            default -> Sort.by(Sort.Direction.DESC, "updatedAt");
        };
    }
}
