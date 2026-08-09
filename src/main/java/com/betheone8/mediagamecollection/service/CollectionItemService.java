package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import com.betheone8.mediagamecollection.web.form.CollectionItemForm;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CollectionItemService {

    private final CollectionItemRepository repository;

    public CollectionItemService(CollectionItemRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CollectionItem> findAll() {
        return repository.findAllByOrderByUpdatedAtDesc();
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
}
