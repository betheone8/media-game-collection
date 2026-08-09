package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.MediaType;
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
