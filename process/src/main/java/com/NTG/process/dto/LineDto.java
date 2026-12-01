package com.NTG.process.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LineDto {
    private UUID id;
    private UUID startShapeId;
    private UUID endShapeId;
    private Long workflowId;

    private ShapeDto startShape;
    private ShapeDto endShape;

    public UUID resolveStartShapeId() {
        if (startShapeId != null) {
            return startShapeId;
        }
        return startShape != null ? startShape.getId() : null;
    }

    public UUID resolveEndShapeId() {
        if (endShapeId != null) {
            return endShapeId;
        }
        return endShape != null ? endShape.getId() : null;
    }
}

