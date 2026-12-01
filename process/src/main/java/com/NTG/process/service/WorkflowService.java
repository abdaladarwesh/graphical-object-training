package com.NTG.process.service;

import com.NTG.process.dto.LineDto;
import com.NTG.process.dto.ShapeDto;
import com.NTG.process.dto.WorkflowDto;
import com.NTG.process.exception.BadRequestException;
import com.NTG.process.exception.ResourceNotFoundException;
import com.NTG.process.mapper.ProcessMapper;
import com.NTG.process.model.Line;
import com.NTG.process.model.Shape;
import com.NTG.process.model.Workflow;
import com.NTG.process.repository.LineRepository;
import com.NTG.process.repository.ShapeRepository;
import com.NTG.process.repository.WorkflowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final ShapeRepository shapeRepository;
    private final LineRepository lineRepository;
    private final ProcessMapper mapper;

    public List<WorkflowDto> getAllWorkflows() {
        return workflowRepository.findAll().stream()
                .map(mapper::toWorkflowDto)
                .collect(Collectors.toList());
    }

    public WorkflowDto getWorkflowById(Long id) {
        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow not found with id: " + id));
        return mapper.toWorkflowDto(workflow);
    }

    public WorkflowDto createWorkflow(WorkflowDto dto) {
        Workflow workflow = new Workflow();
        workflow.setName(dto != null && dto.getName() != null ? dto.getName() : "Workflow");
        workflow = workflowRepository.save(workflow);

        if (dto != null) {
            syncShapesAndLines(workflow, dto.getShapes(), dto.getLines());
        }

        return mapper.toWorkflowDto(workflow);
    }

    public WorkflowDto updateWorkflow(Long id, WorkflowDto dto) {
        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow not found with id: " + id));

        if (dto.getName() != null) {
            workflow.setName(dto.getName());
        }

        syncShapesAndLines(workflow, dto.getShapes(), dto.getLines());
        Workflow saved = workflowRepository.save(workflow);
        return mapper.toWorkflowDto(saved);
    }

    public WorkflowDto clearWorkflow(Long id) {
        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow not found with id: " + id));

        workflow.getLines().clear();
        workflow.getShapes().clear();
        Workflow saved = workflowRepository.save(workflow);
        return mapper.toWorkflowDto(saved);
    }

    public void deleteWorkflow(Long id) {
        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow not found with id: " + id));
        workflowRepository.delete(workflow);
    }

    private void syncShapesAndLines(Workflow workflow, List<ShapeDto> shapeDtos, List<LineDto> lineDtos) {
        Map<UUID, Shape> existingShapesById = new HashMap<>();
        for (Shape existingShape : workflow.getShapes()) {
            if (existingShape.getId() != null) {
                existingShapesById.put(existingShape.getId(), existingShape);
            }
        }

        workflow.getLines().clear();
        lineRepository.flush();

        Map<UUID, Shape> resolvedShapeMap = new HashMap<>();
        List<Shape> updatedShapes = new ArrayList<>();

        if (shapeDtos != null) {
            for (ShapeDto shapeDto : shapeDtos) {
                UUID incomingId = shapeDto.getId();
                Shape shape;
                if (incomingId != null && existingShapesById.containsKey(incomingId)) {
                    shape = existingShapesById.get(incomingId);
                    mapper.updateShapeFromDto(shape, shapeDto);
                } else {
                    shape = mapper.toShapeEntity(shapeDto);
                    shape.setWorkflow(workflow);
                    shape = shapeRepository.save(shape);
                }

                updatedShapes.add(shape);
                if (incomingId != null) {
                    resolvedShapeMap.put(incomingId, shape);
                }
                if (shape.getId() != null) {
                    resolvedShapeMap.put(shape.getId(), shape);
                }
            }
        }

        workflow.getShapes().clear();
        for (Shape shape : updatedShapes) {
            workflow.addShape(shape);
        }
        shapeRepository.flush();

        if (lineDtos != null) {
            for (LineDto lineDto : lineDtos) {
                UUID startId = lineDto.resolveStartShapeId();
                UUID endId = lineDto.resolveEndShapeId();
                if (startId == null || endId == null) {
                    continue;
                }

                Shape startShape = resolvedShapeMap.get(startId);
                if (startShape == null) {
                    startShape = shapeRepository.findById(startId)
                            .orElseThrow(() -> new ResourceNotFoundException("Start shape not found with id: " + startId));
                }

                Shape endShape = resolvedShapeMap.get(endId);
                if (endShape == null) {
                    endShape = shapeRepository.findById(endId)
                            .orElseThrow(() -> new ResourceNotFoundException("End shape not found with id: " + endId));
                }

                Line line = new Line();
                line.setStartShape(startShape);
                line.setEndShape(endShape);
                workflow.addLine(line);
                lineRepository.save(line);
            }
        }
    }
}

