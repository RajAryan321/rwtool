package com.scgbs.rwtool.repository;

import com.scgbs.rwtool.model.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {
    List<Bookmark> findByUserId(Long userId);
    Optional<Bookmark> findByUserIdAndReportId(Long userId, Long reportId);
    void deleteByUserIdAndReportId(Long userId, Long reportId);
}
