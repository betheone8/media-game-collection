package com.betheone8.mediagamecollection.service;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.repository.CollectionItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class DiscoveryService {

    private static final int RAIL_LIMIT = 6;
    private static final int SURPRISE_LIMIT = 8;
    private static final int MAX_SEED = 9_999;

    private final CollectionItemRepository collectionItemRepository;

    public DiscoveryService(CollectionItemRepository collectionItemRepository) {
        this.collectionItemRepository = collectionItemRepository;
    }

    @Transactional(readOnly = true)
    public DiscoveryShelf getDiscovery(Integer requestedSeed) {
        return getDiscovery(requestedSeed, LocalDate.now());
    }

    DiscoveryShelf getDiscovery(Integer requestedSeed, LocalDate today) {
        int seed = normalizeSeed(requestedSeed);
        List<CollectionItem> items = collectionItemRepository.findAllByOrderByUpdatedAtDesc();
        if (items.isEmpty()) {
            return new DiscoveryShelf(today, seed, nextSeed(seed), 0, null, "", List.of(), List.of(), List.of(), List.of());
        }

        CollectionItem featured = items.stream()
                .min(Comparator.comparingLong(item -> stableRank(item, seed, today)))
                .orElseThrow();
        List<CollectionItem> continueItems = items.stream()
                .filter(item -> item.getCollectionStatus() == CollectionStatus.IN_PROGRESS
                        || item.getCollectionStatus() == CollectionStatus.ON_HOLD)
                .limit(RAIL_LIMIT)
                .toList();
        List<CollectionItem> revisitItems = items.stream()
                .filter(item -> item.getCollectionStatus() == CollectionStatus.COMPLETED)
                .filter(item -> item.getFinishDate() != null)
                .sorted(Comparator.comparing(CollectionItem::getFinishDate))
                .limit(RAIL_LIMIT)
                .toList();
        List<CollectionItem> unratedItems = items.stream()
                .filter(item -> item.getRating() == null)
                .filter(item -> item.getCollectionStatus() != CollectionStatus.WISHLIST)
                .limit(RAIL_LIMIT)
                .toList();
        List<CollectionItem> surpriseItems = items.stream()
                .filter(item -> item != featured)
                .sorted(Comparator.comparingLong(item -> stableRank(item, seed + 31, today)))
                .limit(SURPRISE_LIMIT)
                .toList();

        return new DiscoveryShelf(
                today,
                seed,
                nextSeed(seed),
                items.size(),
                featured,
                featuredReason(featured),
                continueItems,
                revisitItems,
                unratedItems,
                surpriseItems
        );
    }

    private static int normalizeSeed(Integer requestedSeed) {
        if (requestedSeed == null) {
            return 0;
        }
        return Math.floorMod(requestedSeed, MAX_SEED + 1);
    }

    private static int nextSeed(int seed) {
        return (seed + 1) % (MAX_SEED + 1);
    }

    private static long stableRank(CollectionItem item, int seed, LocalDate today) {
        long identity = item.getId() != null ? item.getId() : item.getTitle().hashCode();
        long value = identity * 0x9E3779B97F4A7C15L;
        value ^= today.toEpochDay() * 0xC2B2AE3D27D4EB4FL;
        value ^= (long) seed * 0x165667B19E3779F9L;
        value ^= value >>> 29;
        value *= 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }

    private static String featuredReason(CollectionItem item) {
        return switch (item.getCollectionStatus()) {
            case IN_PROGRESS -> "正在进行的故事，今天也值得向前一点";
            case ON_HOLD -> "曾经停在这里，也许今天适合重新出发";
            case COMPLETED -> "已经抵达终点，仍值得带着新的目光重看";
            case WISHLIST -> "收藏已久的期待，或许今天可以正式开始";
            case OWNED -> "已经安放进书房，等待一次真正的相遇";
            case DROPPED -> "没有走到最后的作品，也可能留下新的答案";
        };
    }
}
