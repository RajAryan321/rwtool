package com.scgbs.rwtool.repository;

import com.scgbs.rwtool.model.TransferLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransferLogRepository extends JpaRepository<TransferLog, Long> {
    List<TransferLog> findByUserId(Long userId);
    List<TransferLog> findByReportId(Long reportId);
    List<TransferLog> findByStatus(String status);
}
