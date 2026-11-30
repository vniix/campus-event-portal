package com.uqu.eventportal.repository;

import com.uqu.eventportal.entity.Workshop;
import com.uqu.eventportal.entity.WorkshopStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {
    List<Workshop> findByStatusOrderByStartTimeAsc(WorkshopStatus status);
    List<Workshop> findByCoordinatorIdOrderByStartTimeDesc(Long coordinatorId);
    // TODO (Durar): add search/filter query for the catalog (title keyword, department, date)
}
