package com.digitalfix.report.repository;

import com.digitalfix.report.model.ReportEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface ReportEventRepository extends JpaRepository<ReportEvent, Long> {

    boolean existsByEventId(String eventId);

    List<ReportEvent> findByFechaEventoAfterOrderByFechaEventoAsc(LocalDateTime desde);

    List<ReportEvent> findByOrdenIdInOrderByFechaEventoAsc(Collection<Long> ordenIds);
}
