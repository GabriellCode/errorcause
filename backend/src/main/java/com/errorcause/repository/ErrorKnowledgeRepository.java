package com.errorcause.repository;

import com.errorcause.model.ErrorKnowledgeEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ErrorKnowledgeRepository extends JpaRepository<ErrorKnowledgeEntry, UUID> {
    List<ErrorKnowledgeEntry> findAllByOrderByCreatedAtDesc();
}
