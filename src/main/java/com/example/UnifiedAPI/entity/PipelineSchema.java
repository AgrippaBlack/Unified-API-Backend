package com.example.UnifiedAPI.entity;

import com.example.UnifiedAPI.util.DiscoveryMethod;
import com.example.UnifiedAPI.util.SchemaSide;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name="pipeline_schemas")
public class PipelineSchema {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id ;

    @ManyToOne
    @JoinColumn(name = "pipeline_id" , nullable = false)
    private Pipeline pipeline ;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false , columnDefinition = "VARCHAR(50)")
    private SchemaSide side ;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false , columnDefinition = "VARCHAR(50)")
    private DiscoveryMethod discoveryMethod ;

    @Column(columnDefinition = "TEXT" , nullable = false)
    private String parsedFields ;

    private String rawSamplePath ;

    @CreationTimestamp
    private LocalDateTime discoveredAt ;

    public PipelineSchema()
    {

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Pipeline getPipeline() {
        return pipeline;
    }

    public void setPipeline(Pipeline pipeline) {
        this.pipeline = pipeline;
    }

    public SchemaSide getSide() {
        return side;
    }

    public void setSide(SchemaSide side) {
        this.side = side;
    }

    public DiscoveryMethod getDiscoveryMethod() {
        return discoveryMethod;
    }

    public void setDiscoveryMethod(DiscoveryMethod discoveryMethod) {
        this.discoveryMethod = discoveryMethod;
    }

    public String getParsedFields() {
        return parsedFields;
    }

    public void setParsedFields(String parsedFields) {
        this.parsedFields = parsedFields;
    }

    public String getRawSamplePath() {
        return rawSamplePath;
    }

    public void setRawSamplePath(String rawSamplePath) {
        this.rawSamplePath = rawSamplePath;
    }

    public LocalDateTime getDiscoveredAt() {
        return discoveredAt;
    }

    public void setDiscoveredAt(LocalDateTime discoveredAt) {
        this.discoveredAt = discoveredAt;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PipelineSchema that = (PipelineSchema) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "PipelineSchema{" +
                "id=" + id +
                ", pipeline=" + pipeline +
                ", side=" + side +
                ", discoveryMethod=" + discoveryMethod +
                ", parsedFields='" + parsedFields + '\'' +
                ", rawSamplePath='" + rawSamplePath + '\'' +
                ", discoveredAt=" + discoveredAt +
                '}';
    }
}
