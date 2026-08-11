package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.domain.Tag;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ConstellationService {

    static final int MAX_NODES = 24;
    static final int MAX_EDGES = 36;
    private static final int[][] CENTERS = {{24, 28}, {72, 28}, {28, 72}, {72, 72}};

    private final CollectionItemRepository collectionItemRepository;

    public ConstellationService(CollectionItemRepository collectionItemRepository) {
        this.collectionItemRepository = collectionItemRepository;
    }

    @Transactional(readOnly = true)
    public CollectionConstellation getConstellation() {
        List<CollectionItem> allItems = collectionItemRepository.findAllWithTagsOrderByUpdatedAtDesc();
        List<CollectionItem> items = allItems.stream().limit(MAX_NODES).toList();
        List<ConstellationNode> nodes = buildNodes(items);
        return new CollectionConstellation(
                allItems.size(),
                nodes,
                buildEdges(nodes),
                buildTopTags(allItems)
        );
    }

    private List<ConstellationNode> buildNodes(List<CollectionItem> items) {
        Map<MediaType, Integer> typeIndexes = new EnumMap<>(MediaType.class);
        List<ConstellationNode> nodes = new ArrayList<>();
        for (CollectionItem item : items) {
            int index = typeIndexes.getOrDefault(item.getMediaType(), 0);
            typeIndexes.put(item.getMediaType(), index + 1);
            int[] center = CENTERS[item.getMediaType().ordinal()];
            double angle = Math.toRadians(Math.floorMod(item.getId() * 137L + index * 47L, 360));
            double radius = Math.min(20, 5 + index * 3.5);
            int x = clamp((int) Math.round(center[0] + Math.cos(angle) * radius), 7, 93);
            int y = clamp((int) Math.round(center[1] + Math.sin(angle) * radius), 8, 92);
            int size = 10 + ratingBoost(item.getRating());
            List<String> tagNames = item.getTags().stream()
                    .map(Tag::getName)
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .toList();
            nodes.add(new ConstellationNode(item, x, y, size, tagNames));
        }
        return List.copyOf(nodes);
    }

    private List<ConstellationEdge> buildEdges(List<ConstellationNode> nodes) {
        List<ConstellationEdge> sharedTagEdges = new ArrayList<>();
        Set<String> pairs = new HashSet<>();
        for (int left = 0; left < nodes.size(); left++) {
            for (int right = left + 1; right < nodes.size(); right++) {
                ConstellationNode source = nodes.get(left);
                ConstellationNode target = nodes.get(right);
                List<String> shared = source.tagNames().stream()
                        .filter(target.tagNames()::contains)
                        .limit(2)
                        .toList();
                if (!shared.isEmpty()) {
                    sharedTagEdges.add(new ConstellationEdge(
                            source.item().getId(), target.item().getId(),
                            source.x(), source.y(), target.x(), target.y(),
                            Math.min(3, shared.size()), String.join("、", shared), true
                    ));
                    pairs.add(pairKey(source.item().getId(), target.item().getId()));
                }
            }
        }
        sharedTagEdges.sort(Comparator.comparingInt(ConstellationEdge::weight).reversed()
                .thenComparingLong(ConstellationEdge::sourceId)
                .thenComparingLong(ConstellationEdge::targetId));

        List<ConstellationEdge> result = new ArrayList<>(sharedTagEdges.stream().limit(MAX_EDGES).toList());
        if (result.size() >= MAX_EDGES) {
            return List.copyOf(result);
        }

        Map<MediaType, List<ConstellationNode>> byType = nodes.stream()
                .collect(Collectors.groupingBy(
                        node -> node.item().getMediaType(),
                        () -> new EnumMap<>(MediaType.class),
                        Collectors.toList()
                ));
        for (MediaType type : MediaType.values()) {
            List<ConstellationNode> group = byType.getOrDefault(type, List.of());
            for (int index = 1; index < group.size() && result.size() < MAX_EDGES; index++) {
                long sourceId = group.get(index - 1).item().getId();
                long targetId = group.get(index).item().getId();
                if (pairs.add(pairKey(sourceId, targetId))) {
                    ConstellationNode source = group.get(index - 1);
                    ConstellationNode target = group.get(index);
                    result.add(new ConstellationEdge(
                            sourceId, targetId, source.x(), source.y(), target.x(), target.y(),
                            1, "同类媒体", false
                    ));
                }
            }
        }
        return List.copyOf(result);
    }

    private List<TagFrequency> buildTopTags(List<CollectionItem> items) {
        Map<Long, Long> counts = new LinkedHashMap<>();
        Map<Long, String> names = new LinkedHashMap<>();
        items.forEach(item -> item.getTags().forEach(tag -> {
            if (tag.getId() != null) {
                counts.merge(tag.getId(), 1L, Long::sum);
                names.putIfAbsent(tag.getId(), tag.getName());
            }
        }));
        return counts.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed()
                        .thenComparing(entry -> names.get(entry.getKey()), String.CASE_INSENSITIVE_ORDER))
                .limit(8)
                .map(entry -> new TagFrequency(entry.getKey(), names.get(entry.getKey()), entry.getValue()))
                .toList();
    }

    private static int ratingBoost(BigDecimal rating) {
        if (rating == null) {
            return 0;
        }
        return Math.min(6, Math.max(0, rating.intValue() - 4));
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String pairKey(long left, long right) {
        return Math.min(left, right) + ":" + Math.max(left, right);
    }
}
