package org.project.scheduler;

import jakarta.persistence.*;

@Entity
@Table (name = "tasks")
public class Tasks {
    @Id
    private Long id;
    private String title;
    private String description;
    @Enumerated(EnumType.STRING)
    private Status status;
}
