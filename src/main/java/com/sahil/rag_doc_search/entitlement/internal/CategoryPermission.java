package com.sahil.rag_doc_search.entitlement.internal;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(
        name = "category_permission",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_category_usergroup_role",
                        columnNames = {"category_id", "userGroupId", "role"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryPermission{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private UUID userGroupId;

    @JoinColumn(name = "category_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private Category category;

    @Column(nullable = false)
    private Role role;
}
