package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.Tag;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import com.betheone8.mediagamecollection.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ExhibitionService {

    private static final int PREVIEW_LIMIT = 4;
    private static final int SPOTLIGHT_LIMIT = 6;

    private final TagRepository tagRepository;
    private final CollectionItemRepository collectionItemRepository;

    public ExhibitionService(TagRepository tagRepository, CollectionItemRepository collectionItemRepository) {
        this.tagRepository = tagRepository;
        this.collectionItemRepository = collectionItemRepository;
    }

    @Transactional(readOnly = true)
    public ExhibitionHall getHall() {
        List<Tag> tags = tagRepository.findAllByOrderByNameAsc();
        List<CollectionItem> items = collectionItemRepository.findAllWithTagsOrderByUpdatedAtDesc();
        Map<Long, List<CollectionItem>> itemsByTag = new HashMap<>();
        Set<Long> taggedItemIds = new HashSet<>();
        long connections = 0;
        for (CollectionItem item : items) {
            if (!item.getTags().isEmpty()) {
                taggedItemIds.add(item.getId());
            }
            for (Tag tag : item.getTags()) {
                connections++;
                itemsByTag.computeIfAbsent(tag.getId(), ignored -> new ArrayList<>()).add(item);
            }
        }

        List<ExhibitionRoom> rooms = tags.stream()
                .map(tag -> toRoom(tag, itemsByTag.getOrDefault(tag.getId(), List.of())))
                .toList();
        return new ExhibitionHall(rooms, taggedItemIds.size(), connections);
    }

    @Transactional(readOnly = true)
    public TagExhibition getExhibition(Long tagId) {
        Tag tag = tagRepository.findById(tagId).orElseThrow(() -> new TagNotFoundException(tagId));
        List<CollectionItem> items = collectionItemRepository.findAllByTags_IdOrderByUpdatedAtDesc(tagId);
        List<CollectionItem> spotlight = items.stream()
                .sorted(Comparator.comparing(
                                CollectionItem::getRating,
                                Comparator.nullsLast(Comparator.reverseOrder())
                        )
                        .thenComparing(
                                CollectionItem::getUpdatedAt,
                                Comparator.nullsLast(Comparator.reverseOrder())
                        ))
                .limit(SPOTLIGHT_LIMIT)
                .toList();
        long completed = items.stream()
                .filter(item -> item.getCollectionStatus() == CollectionStatus.COMPLETED)
                .count();
        List<ExhibitionMediaCount> mediaCounts = buildMediaCounts(items);
        return new TagExhibition(
                tag, List.copyOf(items), spotlight, mediaCounts, completed,
                averageRating(items), accentFor(tag)
        );
    }

    private ExhibitionRoom toRoom(Tag tag, List<CollectionItem> items) {
        int mediaKinds = (int) items.stream().map(CollectionItem::getMediaType).distinct().count();
        return new ExhibitionRoom(
                tag, items.size(), mediaKinds, averageRating(items), accentFor(tag),
                items.stream().limit(PREVIEW_LIMIT).toList()
        );
    }

    private List<ExhibitionMediaCount> buildMediaCounts(List<CollectionItem> items) {
        long total = items.size();
        List<ExhibitionMediaCount> counts = new ArrayList<>();
        for (MediaType mediaType : MediaType.values()) {
            long count = items.stream().filter(item -> item.getMediaType() == mediaType).count();
            int percent = total == 0 ? 0 : (int) Math.round(count * 100.0 / total);
            counts.add(new ExhibitionMediaCount(mediaType, count, percent));
        }
        return List.copyOf(counts);
    }

    private BigDecimal averageRating(List<CollectionItem> items) {
        List<BigDecimal> ratings = items.stream().map(CollectionItem::getRating).filter(rating -> rating != null).toList();
        if (ratings.isEmpty()) {
            return null;
        }
        BigDecimal total = ratings.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return total.divide(BigDecimal.valueOf(ratings.size()), 1, RoundingMode.HALF_UP);
    }

    private int accentFor(Tag tag) {
        long source = tag.getId() == null ? tag.getName().hashCode() : tag.getId();
        return Math.floorMod((int) source, 4);
    }
}
