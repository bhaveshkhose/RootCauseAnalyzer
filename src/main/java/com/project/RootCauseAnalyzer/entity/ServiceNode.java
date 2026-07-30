package com.project.RootCauseAnalyzer.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "services")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ServiceNode {
    @Id
    private String serviceName;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "service_dependencies",
            joinColumns = @JoinColumn(name = "parent_service"),
            inverseJoinColumns = @JoinColumn(name = "dependency_service")
    )
    private Set<ServiceNode> dependencies = new HashSet<>();
}
