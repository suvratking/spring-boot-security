package com.demo.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@ToString
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "BASE_USER", schema = "admin")
public class BaseUser implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "USER_ID", nullable = false)
    private Long id;

    @Column(name = "NAME")
    private String name;

    @Column(name = "IS_ACTIVE")
    private Boolean isActive;

    @Column(name = "PASSWORD")
    private String password;

    @Column(name = "MAIL_ID", unique = true)
    private String mailId;

    @Column(name = "LAST_UPDATES_TS")
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime lastUpdate;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    @ToString.Exclude
    private Set<Token> tokens = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "USER_ROLE",
            joinColumns = @JoinColumn(name = "USER_ID"),
            inverseJoinColumns = @JoinColumn(name = "ROLE_ID")
    )
    @ToString.Exclude
    private Set<Role> roles;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream().map(role -> new SimpleGrantedAuthority(role.getRoleCode())).toList();
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.mailId;
    }

    @PrePersist
    @PreUpdate
    public void init(){
        lastUpdate = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        BaseUser baseUser = (BaseUser) o;
        return Objects.equals(id, baseUser.id) && Objects.equals(name, baseUser.name) && Objects.equals(isActive, baseUser.isActive) && Objects.equals(password, baseUser.password) && Objects.equals(mailId, baseUser.mailId) && Objects.equals(lastUpdate, baseUser.lastUpdate) && Objects.equals(tokens, baseUser.tokens) && Objects.equals(roles, baseUser.roles);
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(id);
        result = 31 * result + Objects.hashCode(name);
        result = 31 * result + Objects.hashCode(isActive);
        result = 31 * result + Objects.hashCode(password);
        result = 31 * result + Objects.hashCode(mailId);
        result = 31 * result + Objects.hashCode(lastUpdate);
        result = 31 * result + Objects.hashCode(tokens);
        result = 31 * result + Objects.hashCode(roles);
        return result;
    }
}