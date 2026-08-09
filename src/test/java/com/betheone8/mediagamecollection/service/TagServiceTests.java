package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.Tag;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import com.betheone8.mediagamecollection.repository.TagRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TagServiceTests {

    @Mock
    private TagRepository tagRepository;

    @Mock
    private CollectionItemRepository collectionItemRepository;

    @InjectMocks
    private TagService tagService;

    @Test
    void findsAllTagsOrderedByName() {
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of(new Tag("a")));

        assertEquals(1, tagService.findAll().size());
    }

    @Test
    void createsTag() {
        when(tagRepository.save(any(Tag.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Tag tag = tagService.create("favorite");

        assertEquals("favorite", tag.getName());
    }

    @Test
    void updatesTagName() {
        Tag tag = new Tag("old");
        when(tagRepository.findById(1L)).thenReturn(Optional.of(tag));
        when(tagRepository.save(tag)).thenReturn(tag);

        tagService.update(1L, "new");

        assertEquals("new", tag.getName());
    }

    @Test
    void deleteRemovesTagFromAllItems() {
        Tag tag = new Tag("favorite");
        CollectionItem item = new CollectionItem("Item", MediaType.GAME, CollectionStatus.IN_PROGRESS);
        item.addTag(tag);
        when(tagRepository.findById(1L)).thenReturn(Optional.of(tag));
        when(collectionItemRepository.findAllByTags_Id(1L)).thenReturn(List.of(item));

        tagService.delete(1L);

        assertEquals(0, item.getTags().size());
        verify(collectionItemRepository).save(item);
        verify(tagRepository).delete(tag);
    }
}
