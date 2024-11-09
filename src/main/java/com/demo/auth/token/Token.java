package com.demo.auth.token;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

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
    @GeneratedValue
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

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "USER_ID")
    @ToString.Exclude
    private BaseUser user;

    @CreationTimestamp
    @Column(name = "LAST_UPDATES_TS")
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime lastUpdate;

}
