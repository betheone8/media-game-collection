package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.BookDetail;
import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.GameDetail;
import com.betheone8.mediagamecollection.domain.ScreenDetail;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class JourneyService {

    private static final int NEAR_FINISH_PERCENT = 75;
    private static final int RECENT_COMPLETED_LIMIT = 6;

    private final CollectionItemRepository collectionItemRepository;

    public JourneyService(CollectionItemRepository collectionItemRepository) {
        this.collectionItemRepository = collectionItemRepository;
    }

    @Transactional(readOnly = true)
    public JourneyDashboard getDashboard() {
        List<CollectionItem> items = collectionItemRepository.findAllByOrderByUpdatedAtDesc();
        List<JourneyItem> activeItems = items.stream()
                .filter(JourneyService::isActive)
                .map(this::toJourneyItem)
                .toList();
        List<JourneyItem> measured = activeItems.stream()
                .filter(JourneyItem::hasMeasuredProgress)
                .toList();
        JourneyItem focus = measured.stream()
                .max(Comparator.comparingInt(JourneyItem::progressPercent))
                .orElse(activeItems.isEmpty() ? null : activeItems.getFirst());
        int averageProgress = measured.isEmpty() ? 0 : (int) Math.round(measured.stream()
                .mapToInt(JourneyItem::progressPercent)
                .average()
                .orElse(0));
        List<JourneyItem> recentCompleted = items.stream()
                .filter(item -> item.getCollectionStatus() == CollectionStatus.COMPLETED)
                .sorted(Comparator.comparing(
                        CollectionItem::getFinishDate,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .limit(RECENT_COMPLETED_LIMIT)
                .map(this::toJourneyItem)
                .toList();

        return new JourneyDashboard(
                items.size(),
                activeItems.stream().filter(item -> item.item().getCollectionStatus() == CollectionStatus.IN_PROGRESS).count(),
                activeItems.stream().filter(item -> item.item().getCollectionStatus() == CollectionStatus.ON_HOLD).count(),
                measured.size(),
                (int) activeItems.stream().filter(JourneyItem::nearFinish).count(),
                averageProgress,
                focus,
                activeItems,
                recentCompleted
        );
    }

    private static boolean isActive(CollectionItem item) {
        return item.getCollectionStatus() == CollectionStatus.IN_PROGRESS
                || item.getCollectionStatus() == CollectionStatus.ON_HOLD;
    }

    private JourneyItem toJourneyItem(CollectionItem item) {
        ProgressReading reading = switch (item.getMediaType()) {
            case BOOK -> readBook(item.getBookDetail());
            case SERIES -> readSeries(item.getScreenDetail());
            case GAME -> readGame(item.getGameDetail());
            case MOVIE -> new ProgressReading(null, "以完成状态记录抵达", "电影航程");
        };
        return new JourneyItem(
                item,
                reading.percent(),
                reading.label(),
                reading.kind(),
                reading.percent() != null && reading.percent() >= NEAR_FINISH_PERCENT && reading.percent() < 100
        );
    }

    private static ProgressReading readBook(BookDetail detail) {
        if (detail == null) {
            return new ProgressReading(null, "尚未记录页数", "阅读航标");
        }
        Integer current = detail.getCurrentPages();
        Integer total = detail.getTotalPages();
        if (current != null && total != null && total > 0) {
            return new ProgressReading(percent(current, total), current + " / " + total + " 页", "阅读航标");
        }
        if (current != null) {
            return new ProgressReading(null, "已读 " + current + " 页", "阅读航标");
        }
        if (total != null) {
            return new ProgressReading(null, "全书 " + total + " 页，尚未记录进度", "阅读航标");
        }
        return new ProgressReading(null, "尚未记录页数", "阅读航标");
    }

    private static ProgressReading readSeries(ScreenDetail detail) {
        if (detail == null) {
            return new ProgressReading(null, "尚未记录集数", "剧集航标");
        }
        Integer current = detail.getCurrentEpisode();
        Integer total = detail.getTotalEpisodes();
        if (current != null && total != null && total > 0) {
            return new ProgressReading(percent(current, total), current + " / " + total + " 集", "剧集航标");
        }
        if (current != null) {
            return new ProgressReading(null, "看到第 " + current + " 集", "剧集航标");
        }
        if (total != null) {
            return new ProgressReading(null, "全季 " + total + " 集，尚未记录进度", "剧集航标");
        }
        return new ProgressReading(null, "尚未记录集数", "剧集航标");
    }

    private static ProgressReading readGame(GameDetail detail) {
        if (detail == null) {
            return new ProgressReading(null, "尚未记录游戏进度", "游戏航标");
        }
        if (detail.getProgressPercent() != null) {
            int normalized = Math.max(0, Math.min(100, detail.getProgressPercent()));
            return new ProgressReading(normalized, normalized + "%", "游戏航标");
        }
        if (detail.getPlaytimeHours() != null) {
            return new ProgressReading(null, "已记录 " + formatHours(detail.getPlaytimeHours()) + " 小时", "游戏航标");
        }
        return new ProgressReading(null, "尚未记录游戏进度", "游戏航标");
    }

    private static int percent(int current, int total) {
        return BigDecimal.valueOf(current)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 0, RoundingMode.HALF_UP)
                .max(BigDecimal.ZERO)
                .min(BigDecimal.valueOf(100))
                .intValue();
    }

    private static String formatHours(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private record ProgressReading(Integer percent, String label, String kind) {
    }
}
