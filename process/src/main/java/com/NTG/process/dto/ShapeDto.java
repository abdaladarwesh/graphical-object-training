package com.NTG.process.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ShapeDto {
    private UUID id;
    private Integer width;
    private Integer height;
    private String color;
    private Integer strokeWidth;
    private String strokeColor;
    private Integer borderRadius;
    private String text;
    private Double x;
    private Double y;
    private Long workflowId;
}

