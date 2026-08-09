package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.Tag;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import com.betheone8.mediagamecollection.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TagService {

    private final TagRepository tagRepository;
    private final CollectionItemRepository collectionItemRepository;

    public TagService(TagRepository tagRepository, CollectionItemRepository collectionItemRepository) {
        this.tagRepository = tagRepository;
        this.collectionItemRepository = collectionItemRepository;
    }

    @Transactional(readOnly = true)
    public List<Tag> findAll() {
        return tagRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Tag getById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new TagNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public boolean nameExists(String name, Long excludeId) {
        if (name == null || name.isBlank()) {
            return false;
        }
        return tagRepository.findByNameIgnoreCase(name.trim())
                .map(tag -> excludeId == null || !tag.getId().equals(excludeId))
                .orElse(false);
    }

    @Transactional
    public Tag create(String name) {
        return tagRepository.save(new Tag(name));
    }

    @Transactional
    public Tag update(Long id, String name) {
        Tag tag = getById(id);
        tag.setName(name);
        return tagRepository.save(tag);
    }

    @Transactional
    public void delete(Long id) {
        Tag tag = getById(id);
        for (CollectionItem item : collectionItemRepository.findAllByTags_Id(id)) {
            item.removeTag(tag);
            collectionItemRepository.save(item);
        }
        tagRepository.delete(tag);
    }
}
