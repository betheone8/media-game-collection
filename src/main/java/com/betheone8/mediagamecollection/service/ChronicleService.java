package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.ExperienceLog;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import com.betheone8.mediagamecollection.repository.ExperienceLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ChronicleService {

    static final int MOMENT_LIMIT = 96;

    private final CollectionItemRepository collectionItemRepository;
    private final ExperienceLogRepository experienceLogRepository;

    public ChronicleService(
            CollectionItemRepository collectionItemRepository,
            ExperienceLogRepository experienceLogRepository
    ) {
        this.collectionItemRepository = collectionItemRepository;
        this.experienceLogRepository = experienceLogRepository;
    }

    @Transactional(readOnly = true)
    public CollectionChronicle getChronicle() {
        List<CollectionItem> items = collectionItemRepository.findAllByOrderByUpdatedAtDesc();
        List<ExperienceLog> logs = experienceLogRepository.findAllByOrderByRecordedAtDesc();
        List<ReviewMoment> allMoments = buildMoments(items, logs);
        List<ChronicleYear> years = buildYears(allMoments);

        return new CollectionChronicle(
                items.size(),
                items.stream().filter(item -> item.getFinishDate() != null).count(),
                logs.size(),
                allMoments.size(),
                mediaTypeCounts(items),
                years,
                allMoments.stream().limit(MOMENT_LIMIT).toList(),
                allMoments.isEmpty() ? null : allMoments.getLast().occurredAt(),
                allMoments.isEmpty() ? null : allMoments.getFirst().occurredAt()
        );
    }

    private static List<ReviewMoment> buildMoments(List<CollectionItem> items, List<ExperienceLog> logs) {
        List<ReviewMoment> moments = new ArrayList<>();
        items.stream().filter(item -> item.getCreatedAt() != null).forEach(item -> moments.add(new ReviewMoment(
                item.getCreatedAt(), ReviewMomentType.ADDED, item, "加入私人档案"
        )));
        items.stream().filter(item -> item.getFinishDate() != null).forEach(item -> moments.add(new ReviewMoment(
                item.getFinishDate().atTime(12, 0), ReviewMomentType.COMPLETED, item,
                item.getRating() == null ? "完成这段体验" : "完成 · 评分 " + item.getRating()
        )));
        logs.stream()
                .filter(log -> log.getRecordedAt() != null && log.getCollectionItem() != null)
                .forEach(log -> moments.add(new ReviewMoment(
                        log.getRecordedAt(), ReviewMomentType.NOTE, log.getCollectionItem(), log.getContent()
                )));
        return moments.stream()
                .sorted(Comparator.comparing(ReviewMoment::occurredAt).reversed())
                .toList();
    }

    private static List<ChronicleYear> buildYears(List<ReviewMoment> moments) {
        Map<Integer, List<ReviewMoment>> byYear = moments.stream().collect(Collectors.groupingBy(
                moment -> moment.occurredAt().getYear(),
                LinkedHashMap::new,
                Collectors.toList()
        ));
        long max = byYear.values().stream().mapToLong(List::size).max().orElse(0);
        return byYear.entrySet().stream().map(entry -> {
            List<ReviewMoment> yearMoments = entry.getValue();
            return new ChronicleYear(
                    entry.getKey(),
                    countType(yearMoments, ReviewMomentType.ADDED),
                    countType(yearMoments, ReviewMomentType.COMPLETED),
                    countType(yearMoments, ReviewMomentType.NOTE),
                    yearMoments.size(),
                    max == 0 ? 0 : (int) Math.round(yearMoments.size() * 100.0 / max),
                    representative(yearMoments)
            );
        }).toList();
    }

    private static long countType(List<ReviewMoment> moments, ReviewMomentType type) {
        return moments.stream().filter(moment -> moment.type() == type).count();
    }

    private static CollectionItem representative(List<ReviewMoment> moments) {
        Comparator<CollectionItem> ratingOrder = Comparator.comparing(
                CollectionItem::getRating,
                Comparator.nullsLast(Comparator.reverseOrder())
        );
        return moments.stream()
                .map(ReviewMoment::item)
                .filter(item -> item != null)
                .distinct()
                .sorted(ratingOrder.thenComparing(
                        CollectionItem::getUpdatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .findFirst()
                .orElse(null);
    }

    private static Map<MediaType, Long> mediaTypeCounts(List<CollectionItem> items) {
        Map<MediaType, Long> actual = items.stream().collect(Collectors.groupingBy(
                CollectionItem::getMediaType,
                Collectors.counting()
        ));
        return Arrays.stream(MediaType.values()).collect(Collectors.toMap(
                type -> type,
                type -> actual.getOrDefault(type, 0L),
                (left, right) -> left,
                LinkedHashMap::new
        ));
    }
}
