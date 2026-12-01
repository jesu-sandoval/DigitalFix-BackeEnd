package com.digitalfix.audit.repository;

import com.digitalfix.audit.model.AuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;


public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {

    boolean existsByEventId(String eventId);

    List<AuditEvent> findAllByOrderByIdDesc();

    List<AuditEvent> findByOrdenIdOrderByIdDesc(Long ordenId);

    List<AuditEvent> findByActorEmailOrderByIdDesc(String actorEmail);
}
