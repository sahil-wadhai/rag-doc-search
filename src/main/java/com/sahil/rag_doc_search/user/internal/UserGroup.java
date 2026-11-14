package com.sahil.rag_doc_search.user.internal;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class UserGroup{

    @Id
    @GeneratedValue
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name="id", nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false)
    private String name;
}
