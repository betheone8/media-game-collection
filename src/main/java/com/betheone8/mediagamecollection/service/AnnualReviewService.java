package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.ExperienceLog;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import com.betheone8.mediagamecollection.repository.ExperienceLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Service
public class AnnualReviewService {

    private static final int EARLIEST_REVIEW_YEAR = 1900;
    private static final int TIMELINE_LIMIT = 24;
    private static final int HIGHLIGHT_LIMIT = 8;

    private final CollectionItemRepository collectionItemRepository;
    private final ExperienceLogRepository experienceLogRepository;

    public AnnualReviewService(
            CollectionItemRepository collectionItemRepository,
            ExperienceLogRepository experienceLogRepository
    ) {
        this.collectionItemRepository = collectionItemRepository;
        this.experienceLogRepository = experienceLogRepository;
    }

    @Transactional(readOnly = true)
    public AnnualReview getReview(Integer requestedYear) {
        int currentYear = Year.now().getValue();
        int year = normalizeYear(requestedYear, currentYear);
        LocalDate firstDay = LocalDate.of(year, 1, 1);
        LocalDate lastDay = firstDay.plusYears(1).minusDays(1);
        LocalDateTime start = firstDay.atStartOfDay();
        LocalDateTime endExclusive = firstDay.plusYears(1).atStartOfDay();

        List<CollectionItem> completed = collectionItemRepository
                .findAllByFinishDateBetweenOrderByFinishDateDesc(firstDay, lastDay);
        List<CollectionItem> added = collectionItemRepository
                .findAllByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(start, endExclusive);
        List<ExperienceLog> notes = experienceLogRepository
                .findAllByRecordedAtGreaterThanEqualAndRecordedAtLessThanOrderByRecordedAtDesc(start, endExclusive);

        return new AnnualReview(
                year,
                availableYears(year, currentYear),
                added.size(),
                completed.size(),
                notes.size(),
                averageRating(completed),
                mediaTypeCounts(completed),
                monthlyCompletions(completed),
                highlights(completed),
                moments(added, completed, notes)
        );
    }

    private static int normalizeYear(Integer requestedYear, int currentYear) {
        if (requestedYear == null) {
            return currentYear;
        }
        return Math.max(EARLIEST_REVIEW_YEAR, Math.min(requestedYear, currentYear + 1));
    }

    private List<Integer> availableYears(int selectedYear, int currentYear) {
        TreeSet<Integer> years = new TreeSet<>(Comparator.reverseOrder());
        years.add(currentYear);
        years.add(selectedYear);
        collectionItemRepository.countCompletedByYear().stream()
                .map(row -> ((Number) row[0]).intValue())
                .forEach(years::add);
        years.addAll(collectionItemRepository.findDistinctCreatedYears());
        years.addAll(experienceLogRepository.findDistinctRecordedYears());
        return List.copyOf(years);
    }

    private static BigDecimal averageRating(List<CollectionItem> completed) {
        List<BigDecimal> ratings = completed.stream()
                .map(CollectionItem::getRating)
                .filter(value -> value != null)
                .toList();
        if (ratings.isEmpty()) {
            return null;
        }
        BigDecimal total = ratings.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return total.divide(BigDecimal.valueOf(ratings.size()), 1, RoundingMode.HALF_UP);
    }

    private static Map<MediaType, Long> mediaTypeCounts(List<CollectionItem> completed) {
        Map<MediaType, Long> actual = completed.stream()
                .collect(Collectors.groupingBy(CollectionItem::getMediaType, Collectors.counting()));
        return Arrays.stream(MediaType.values()).collect(Collectors.toMap(
                type -> type,
                type -> actual.getOrDefault(type, 0L),
                (left, right) -> left,
                LinkedHashMap::new
        ));
    }

    private static List<MonthlyCount> monthlyCompletions(List<CollectionItem> completed) {
        long[] counts = new long[12];
        completed.stream()
                .map(CollectionItem::getFinishDate)
                .filter(value -> value != null)
                .forEach(value -> counts[value.getMonthValue() - 1]++);
        List<MonthlyCount> months = new ArrayList<>(12);
        for (int month = 1; month <= 12; month++) {
            months.add(new MonthlyCount(month, month + "月", counts[month - 1]));
        }
        return List.copyOf(months);
    }

    private static List<CollectionItem> highlights(List<CollectionItem> completed) {
        Comparator<CollectionItem> ratingOrder = Comparator.comparing(
                CollectionItem::getRating,
                Comparator.nullsLast(Comparator.reverseOrder())
        );
        return completed.stream()
                .sorted(ratingOrder.thenComparing(
                        CollectionItem::getFinishDate,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .limit(HIGHLIGHT_LIMIT)
                .toList();
    }

    private static List<ReviewMoment> moments(
            List<CollectionItem> added,
            List<CollectionItem> completed,
            List<ExperienceLog> notes
    ) {
        List<ReviewMoment> moments = new ArrayList<>();
        added.forEach(item -> moments.add(new ReviewMoment(
                item.getCreatedAt(),
                ReviewMomentType.ADDED,
                item,
                "加入私人档案"
        )));
        completed.forEach(item -> moments.add(new ReviewMoment(
                item.getFinishDate().atTime(12, 0),
                ReviewMomentType.COMPLETED,
                item,
                item.getRating() == null ? "完成这段体验" : "完成 · 评分 " + item.getRating()
        )));
        notes.forEach(note -> moments.add(new ReviewMoment(
                note.getRecordedAt(),
                ReviewMomentType.NOTE,
                note.getCollectionItem(),
                note.getContent()
        )));
        return moments.stream()
                .sorted(Comparator.comparing(ReviewMoment::occurredAt).reversed())
                .limit(TIMELINE_LIMIT)
                .toList();
    }
}
