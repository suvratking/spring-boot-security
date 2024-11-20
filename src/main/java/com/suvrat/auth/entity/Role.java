package com.suvrat.auth.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@ToString
@Entity
@Builder
@Table(name = "ROLE", schema = "admin")
@AllArgsConstructor
@NoArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ROLE_ID")
    private Long id;

    @Column(name = "ROLE_CODE", unique = true)
    private String roleCode;

    @ManyToMany(mappedBy = "roles")
    @ToString.Exclude
    private Set<BaseUser> users;
}
