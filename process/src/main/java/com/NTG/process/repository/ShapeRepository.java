package com.NTG.process.repository;

import com.NTG.process.model.Shape;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ShapeRepository extends JpaRepository<Shape, UUID> {
    List<Shape> findByWorkflowId(Long workflowId);

    void deleteByWorkflowId(Long workflowId);
    
    
}

