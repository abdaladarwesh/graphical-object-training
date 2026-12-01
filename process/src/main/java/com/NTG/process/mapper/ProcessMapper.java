package com.NTG.process.mapper;

import com.NTG.process.dto.LineDto;
import com.NTG.process.dto.ShapeDto;
import com.NTG.process.dto.WorkflowDto;
import com.NTG.process.model.Line;
import com.NTG.process.model.Shape;
import com.NTG.process.model.Workflow;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.stream.Collectors;

@Component
public class ProcessMapper {

    public ShapeDto toShapeDto(Shape shape) {
        if (shape == null) {
            return null;
        }
        return ShapeDto.builder()
                .id(shape.getId())
                .width(shape.getWidth())
                .height(shape.getHeight())
                .color(shape.getColor())
                .strokeWidth(shape.getStrokeWidth())
                .strokeColor(shape.getStrokeColor())
                .borderRadius(shape.getBorderRadius())
                .text(shape.getText())
                .x(shape.getX())
                .y(shape.getY())
                .workflowId(shape.getWorkflow() != null ? shape.getWorkflow().getId() : null)
                .build();
    }

    public Shape toShapeEntity(ShapeDto dto) {
        if (dto == null) {
            return null;
        }
        Shape shape = new Shape();
        updateShapeFromDto(shape, dto);
        return shape;
    }

    public void updateShapeFromDto(Shape shape, ShapeDto dto) {
        if (dto.getWidth() != null) {
            shape.setWidth(dto.getWidth());
        } else if (shape.getWidth() == null) {
            shape.setWidth(200);
        }

        if (dto.getHeight() != null) {
            shape.setHeight(dto.getHeight());
        } else if (shape.getHeight() == null) {
            shape.setHeight(100);
        }

        if (dto.getColor() != null) {
            shape.setColor(dto.getColor());
        } else if (shape.getColor() == null) {
            shape.setColor("#065540");
        }

        if (dto.getStrokeWidth() != null) {
            shape.setStrokeWidth(dto.getStrokeWidth());
        } else if (shape.getStrokeWidth() == null) {
            shape.setStrokeWidth(5);
        }

        if (dto.getStrokeColor() != null) {
            shape.setStrokeColor(dto.getStrokeColor());
        } else if (shape.getStrokeColor() == null) {
            shape.setStrokeColor("#fa1a92");
        }

        if (dto.getBorderRadius() != null) {
            shape.setBorderRadius(dto.getBorderRadius());
        } else if (shape.getBorderRadius() == null) {
            shape.setBorderRadius(20);
        }

        if (dto.getText() != null) {
            shape.setText(dto.getText());
        } else if (shape.getText() == null) {
            shape.setText("Shape");
        }

        if (dto.getX() != null) {
            shape.setX(dto.getX());
        } else if (shape.getX() == null) {
            shape.setX(0.0);
        }

        if (dto.getY() != null) {
            shape.setY(dto.getY());
        } else if (shape.getY() == null) {
            shape.setY(0.0);
        }
    }

    public LineDto toLineDto(Line line) {
        if (line == null) {
            return null;
        }
        return LineDto.builder()
                .id(line.getId())
                .startShapeId(line.getStartShape() != null ? line.getStartShape().getId() : null)
                .endShapeId(line.getEndShape() != null ? line.getEndShape().getId() : null)
                .workflowId(line.getWorkflow() != null ? line.getWorkflow().getId() : null)
                .build();
    }

    public WorkflowDto toWorkflowDto(Workflow workflow) {
        if (workflow == null) {
            return null;
        }
        return WorkflowDto.builder()
                .id(workflow.getId())
                .name(workflow.getName())
                .shapes(workflow.getShapes() != null
                        ? workflow.getShapes().stream().map(this::toShapeDto).collect(Collectors.toList())
                        : Collections.emptyList())
                .lines(workflow.getLines() != null
                        ? workflow.getLines().stream().map(this::toLineDto).collect(Collectors.toList())
                        : Collections.emptyList())
                .build();
    }
}

