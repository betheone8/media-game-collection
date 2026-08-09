package com.betheone8.mediagamecollection.repository;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface CollectionItemRepository extends JpaRepository<CollectionItem, Long>,
        JpaSpecificationExecutor<CollectionItem> {

    List<CollectionItem> findAllByOrderByUpdatedAtDesc();
}
