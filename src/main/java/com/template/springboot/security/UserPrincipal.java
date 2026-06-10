package com.template.springboot.security;

import com.template.springboot.entity.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Immutable wrapper around a {@link User} entity that implements
 * Spring Security's {@link UserDetails} contract.
 *
 * <p>Constructed via {@link #create(User)} to keep the entity and the
 * security principal decoupled.
 */
@Getter
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String username;
    private final String email;
    private final String password;
    private final boolean enabled;
    private final Collection<? extends GrantedAuthority> authorities;

    private UserPrincipal(User user, List<GrantedAuthority> authorities) {
        this.id          = user.getId();
        this.username    = user.getUsername();
        this.email       = user.getEmail();
        this.password    = user.getPassword();
        this.enabled     = user.isEnabled();
        this.authorities = authorities;
    }

    public static UserPrincipal create(User user) {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority(user.getRole().getAuthority())
        );
        return new UserPrincipal(user, authorities);
    }

    // ── UserDetails contract ──────────────────────────────────────────────────

    @Override
    public boolean isAccountNonExpired()    { return true; }

    @Override
    public boolean isAccountNonLocked()     { return true; }

    @Override
    public boolean isCredentialsNonExpired(){ return true; }
}
