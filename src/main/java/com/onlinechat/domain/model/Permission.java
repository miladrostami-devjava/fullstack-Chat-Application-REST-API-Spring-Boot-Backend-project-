package com.onlinechat.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
@Table(name = "permissions")
public class Permission {
    @Id
    @GeneratedValue
    private UUID id;

    private String name;
    private String description;
}
