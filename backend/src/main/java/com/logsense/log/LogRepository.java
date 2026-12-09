package com.logsense.log;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface LogRepository extends JpaRepository<LogEntry, Long> {
    List<LogEntry> findAllByOrderByTimestampDesc(Pageable pageable);
    List<LogEntry> findByLevelOrderByTimestampDesc(String level, Pageable pageable);

    @Query("select l.level, count(l) from LogEntry l group by l.level")
    List<Object[]> countByLevel();
}
