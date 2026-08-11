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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExhibitionServiceTests {

    @Mock
    private TagRepository tagRepository;

    @Mock
    private CollectionItemRepository collectionItemRepository;

    @InjectMocks
    private ExhibitionService exhibitionService;

    @Test
    void buildsRoomsIncludingEmptyTagsAndConnectionTotals() {
        Tag science = tag(3L, "科幻");
        Tag journey = tag(4L, "旅程");
        Tag empty = tag(5L, "待策展");
        CollectionItem book = item(21L, MediaType.BOOK, CollectionStatus.COMPLETED, "9.0", science, journey);
        CollectionItem movie = item(22L, MediaType.MOVIE, CollectionStatus.IN_PROGRESS, "8.0", science);
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of(science, journey, empty));
        when(collectionItemRepository.findAllWithTagsOrderByUpdatedAtDesc()).thenReturn(List.of(book, movie));

        ExhibitionHall hall = exhibitionService.getHall();

        assertTrue(hall.hasRooms());
        assertEquals(3, hall.rooms().size());
        assertEquals(2, hall.taggedItems());
        assertEquals(3, hall.tagConnections());
        ExhibitionRoom scienceRoom = hall.rooms().getFirst();
        assertEquals(2, scienceRoom.itemCount());
        assertEquals(2, scienceRoom.mediaKinds());
        assertEquals(new BigDecimal("8.5"), scienceRoom.averageRating());
        assertFalse(hall.rooms().getLast().hasItems());
        assertNull(hall.rooms().getLast().averageRating());
    }

    @Test
    void buildsExhibitionCompositionAndRatingFirstSpotlight() {
        Tag science = tag(7L, "科幻");
        CollectionItem book = item(31L, MediaType.BOOK, CollectionStatus.COMPLETED, "8.0", science);
        CollectionItem game = item(32L, MediaType.GAME, CollectionStatus.IN_PROGRESS, "9.0", science);
        when(tagRepository.findById(7L)).thenReturn(Optional.of(science));
        when(collectionItemRepository.findAllByTags_IdOrderByUpdatedAtDesc(7L)).thenReturn(List.of(book, game));

        TagExhibition exhibition = exhibitionService.getExhibition(7L);

        assertTrue(exhibition.hasItems());
        assertEquals(1, exhibition.completedCount());
        assertEquals(new BigDecimal("8.5"), exhibition.averageRating());
        assertEquals(game, exhibition.spotlightItems().getFirst());
        assertEquals(50, exhibition.mediaCounts().get(MediaType.BOOK.ordinal()).percent());
        assertEquals(50, exhibition.mediaCounts().get(MediaType.GAME.ordinal()).percent());
    }

    private static Tag tag(long id, String name) {
        Tag tag = mock(Tag.class);
        lenient().when(tag.getId()).thenReturn(id);
        lenient().when(tag.getName()).thenReturn(name);
        return tag;
    }

    private static CollectionItem item(
            long id,
            MediaType mediaType,
            CollectionStatus status,
            String rating,
            Tag... tags
    ) {
        CollectionItem item = mock(CollectionItem.class);
        lenient().when(item.getId()).thenReturn(id);
        lenient().when(item.getMediaType()).thenReturn(mediaType);
        lenient().when(item.getCollectionStatus()).thenReturn(status);
        lenient().when(item.getRating()).thenReturn(rating == null ? null : new BigDecimal(rating));
        lenient().when(item.getUpdatedAt()).thenReturn(LocalDateTime.of(2026, 8, 11, 10, (int) id % 60));
        lenient().when(item.getTags()).thenReturn(new LinkedHashSet<>(List.of(tags)));
        return item;
    }
}
