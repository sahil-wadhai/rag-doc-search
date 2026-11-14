package com.sahil.rag_doc_search.entitlement.internal;
import lombok.Getter;

@Getter
public enum Role{
    VIEWER(1), CONTRIBUTOR(2), OWNER(3);
    private final int level;

    Role(int level) {
        this.level = level;
    }

    public static Role fromLevel(int level) {
        for (Role role : Role.values()) {
            if (role.getLevel() == level) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown role level: " + level);
    }
}
