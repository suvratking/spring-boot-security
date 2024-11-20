package com.suvrat.auth.entity;

import com.suvrat.auth.token.TokenType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
@ToString
@Entity
@Builder
@Table(name = "TOKEN", schema = "admin")
@AllArgsConstructor
@NoArgsConstructor
public class Token {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "TOKEN_ID")
    private Long tokenId;

    @Column(name = "TOKEN", unique = true)
    private String token;

    @Enumerated
    @Column(name = "TOKEN_TYPE")
    private TokenType tokenType = TokenType.BEARER;

    @Column(name = "IS_EXPIRED")
    private boolean expired;

    @Column(name = "IS_REVOKED")
    private boolean revoked;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID")
    @ToString.Exclude
    private BaseUser user;

    @CreationTimestamp
    @Column(name = "LAST_UPDATES_TS")
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime lastUpdate;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        var token1 = (Token) o;
        return expired == token1.expired && revoked == token1.revoked && Objects.equals(tokenId, token1.tokenId) && Objects.equals(token, token1.token) && tokenType == token1.tokenType && Objects.equals(user, token1.user) && Objects.equals(lastUpdate, token1.lastUpdate);
    }

    @Override
    public int hashCode() {
        var result = Objects.hashCode(tokenId);
        result = 31 * result + Objects.hashCode(token);
        result = 31 * result + Objects.hashCode(tokenType);
        result = 31 * result + Boolean.hashCode(expired);
        result = 31 * result + Boolean.hashCode(revoked);
        result = 31 * result + Objects.hashCode(user);
        result = 31 * result + Objects.hashCode(lastUpdate);
        return result;
    }
}
