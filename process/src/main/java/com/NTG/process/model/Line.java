package com.NTG.process.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Setter
@Getter
@Entity
@Table(name = "lines")
public class Line {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "start_shape_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Shape startShape;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "end_shape_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Shape endShape;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id")
    @JsonIgnore
    private Workflow workflow;

    @JsonProperty("startShapeId")
    public UUID getStartShapeId() {
        return startShape != null ? startShape.getId() : null;
    }

    @JsonProperty("endShapeId")
    public UUID getEndShapeId() {
        return endShape != null ? endShape.getId() : null;
    }
}
