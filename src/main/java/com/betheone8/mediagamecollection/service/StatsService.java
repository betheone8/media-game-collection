package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.ExperienceLog;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import com.betheone8.mediagamecollection.repository.ExperienceLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class StatsService {

    private static final List<RatingRange> RATING_RANGES = List.of(
            new RatingRange("0 – 2", new BigDecimal("0.0"), new BigDecimal("2.0")),
            new RatingRange("2 – 4", new BigDecimal("2.0"), new BigDecimal("4.0")),
            new RatingRange("4 – 6", new BigDecimal("4.0"), new BigDecimal("6.0")),
            new RatingRange("6 – 8", new BigDecimal("6.0"), new BigDecimal("8.0")),
            new RatingRange("8 – 10", new BigDecimal("8.0"), new BigDecimal("10.1"))
    );

    private final CollectionItemRepository collectionItemRepository;
    private final ExperienceLogRepository experienceLogRepository;

    public StatsService(
            CollectionItemRepository collectionItemRepository,
            ExperienceLogRepository experienceLogRepository
    ) {
        this.collectionItemRepository = collectionItemRepository;
        this.experienceLogRepository = experienceLogRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStats getDashboardStats() {
        long total = collectionItemRepository.count();
        Map<MediaType, Long> mediaTypeCounts = Arrays.stream(MediaType.values())
                .collect(Collectors.toMap(
                        Function.identity(),
                        collectionItemRepository::countByMediaType,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
        Map<CollectionStatus, Long> statusCounts = Arrays.stream(CollectionStatus.values())
                .collect(Collectors.toMap(
                        Function.identity(),
                        collectionItemRepository::countByCollectionStatus,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
        return new DashboardStats(
                total,
                mediaTypeCounts,
                statusCounts,
                bucketRatings(collectionItemRepository.findAllRatings()),
                topPlatforms(collectionItemRepository.findAllPlatforms(), 6),
                yearlyCompletions(collectionItemRepository.countCompletedByYear()),
                collectionItemRepository.findTop5ByOrderByCreatedAtDesc(),
                collectionItemRepository.findTop5ByFinishDateIsNotNullOrderByFinishDateDesc(),
                experienceLogRepository.findTop5ByOrderByRecordedAtDesc()
        );
    }

    private static List<RatingBucket> bucketRatings(List<BigDecimal> ratings) {
        long[] counts = new long[RATING_RANGES.size()];
        for (BigDecimal rating : ratings) {
            if (rating == null) {
                continue;
            }
            for (int i = 0; i < RATING_RANGES.size(); i++) {
                RatingRange range = RATING_RANGES.get(i);
                if (rating.compareTo(range.min()) >= 0 && rating.compareTo(range.maxExclusive()) < 0) {
                    counts[i]++;
                    break;
                }
            }
        }
        List<RatingBucket> buckets = new ArrayList<>();
        for (int i = 0; i < RATING_RANGES.size(); i++) {
            buckets.add(new RatingBucket(RATING_RANGES.get(i).label(), counts[i]));
        }
        return buckets;
    }

    private static List<PlatformCount> topPlatforms(List<String> platforms, int limit) {
        return platforms.stream()
                .filter(platform -> platform != null && !platform.isBlank())
                .collect(Collectors.groupingBy(String::trim, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(limit)
                .map(entry -> new PlatformCount(entry.getKey(), entry.getValue()))
                .toList();
    }

    private static List<YearlyCount> yearlyCompletions(List<Object[]> rows) {
        return rows.stream()
                .map(row -> new YearlyCount(
                        ((Number) row[0]).intValue(),
                        ((Number) row[1]).longValue()
                ))
                .sorted(Comparator.comparingInt(YearlyCount::year))
                .toList();
    }

    private record RatingRange(String label, BigDecimal min, BigDecimal maxExclusive) {
    }
}
