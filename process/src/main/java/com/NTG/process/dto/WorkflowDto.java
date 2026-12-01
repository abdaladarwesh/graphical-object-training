package com.NTG.process.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkflowDto {
    private Long id;
    private String name;

    private List<ShapeDto> shapes = new ArrayList<>();

    private List<LineDto> lines = new ArrayList<>();
}

