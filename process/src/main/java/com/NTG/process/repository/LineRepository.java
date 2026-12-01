package com.NTG.process.repository;

import com.NTG.process.model.Line;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LineRepository extends JpaRepository<Line, UUID> {
    List<Line> findByWorkflowId(Long workflowId);

    List<Line> findByStartShapeIdOrEndShapeId(UUID startShapeId, UUID endShapeId);

    boolean existsByStartShapeIdAndEndShapeId(UUID startShapeId, UUID endShapeId);

    void deleteByStartShapeIdOrEndShapeId(UUID startShapeId, UUID endShapeId);

    void deleteByWorkflowId(Long workflowId);
}

