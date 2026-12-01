package com.NTG.process.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Setter
@Getter
@Entity
@Table(name = "workflows")
public class Workflow {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    private String name;

    @Builder.Default
    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Shape> shapes = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Line> lines = new ArrayList<>();

    public void addShape(Shape shape) {
        shapes.add(shape);
        shape.setWorkflow(this);
    }

    public void removeShape(Shape shape) {
        shapes.remove(shape);
        shape.setWorkflow(null);
    }

    public void addLine(Line line) {
        lines.add(line);
        line.setWorkflow(this);
    }

    public void removeLine(Line line) {
        lines.remove(line);
        line.setWorkflow(null);
    }
}
