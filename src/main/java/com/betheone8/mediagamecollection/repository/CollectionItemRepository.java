package com.betheone8.mediagamecollection.repository;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CollectionItemRepository extends JpaRepository<CollectionItem, Long> {
}
