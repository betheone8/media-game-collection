package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.Tag;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConstellationServiceTests {

    @Mock
    private CollectionItemRepository collectionItemRepository;

    @InjectMocks
    private ConstellationService constellationService;

    @Test
    void buildsStableNodesSharedTagEdgesAndTopSignals() {
        Tag classic = tag(1L, "经典");
        Tag journey = tag(2L, "旅程");
        CollectionItem book = item(11L, MediaType.BOOK, "9.0", classic, journey);
        CollectionItem movie = item(12L, MediaType.MOVIE, "8.0", classic);
        CollectionItem game = item(13L, MediaType.GAME, null, journey);
        when(collectionItemRepository.findAllWithTagsOrderByUpdatedAtDesc())
                .thenReturn(List.of(book, movie, game));

        CollectionConstellation first = constellationService.getConstellation();
        CollectionConstellation repeated = constellationService.getConstellation();

        assertTrue(first.hasItems());
        assertEquals(3, first.totalCount());
        assertEquals(first.nodes(), repeated.nodes());
        assertTrue(first.nodes().stream().allMatch(node -> node.x() >= 7 && node.x() <= 93));
        assertTrue(first.nodes().stream().allMatch(node -> node.y() >= 8 && node.y() <= 92));
        assertTrue(first.edges().stream().anyMatch(edge -> edge.sharedTag() && edge.label().equals("经典")));
        assertTrue(first.edges().stream().anyMatch(edge -> edge.sharedTag() && edge.label().equals("旅程")));
        assertEquals(List.of(new TagFrequency(2L, "旅程", 2), new TagFrequency(1L, "经典", 2)), first.topTags());
    }

    @Test
    void limitsMapSizeAndReturnsEmptyUniverse() {
        when(collectionItemRepository.findAllWithTagsOrderByUpdatedAtDesc()).thenReturn(List.of());

        CollectionConstellation constellation = constellationService.getConstellation();

        assertFalse(constellation.hasItems());
        assertTrue(constellation.nodes().isEmpty());
        assertTrue(constellation.edges().isEmpty());
        assertTrue(constellation.topTags().isEmpty());
    }

    private static Tag tag(long id, String name) {
        Tag tag = mock(Tag.class);
        when(tag.getId()).thenReturn(id);
        when(tag.getName()).thenReturn(name);
        return tag;
    }

    private static CollectionItem item(long id, MediaType mediaType, String rating, Tag... tags) {
        CollectionItem item = mock(CollectionItem.class);
        when(item.getId()).thenReturn(id);
        when(item.getMediaType()).thenReturn(mediaType);
        when(item.getRating()).thenReturn(rating == null ? null : new BigDecimal(rating));
        when(item.getTags()).thenReturn(new LinkedHashSet<>(List.of(tags)));
        return item;
    }
}
