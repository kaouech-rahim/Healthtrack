package com.healthtrack.security;

import com.healthtrack.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UserDetailsImpl implements UserDetails {

    private final Integer userId;
    private final String email;
    private final String password;
    private final String role;
    private final String fullName;

    public UserDetailsImpl(User user) {
        this.userId   = user.getUserID();
        this.email    = user.getEmail();
        this.password = user.getMotDePasse();
        this.role     = user.getRole();
        this.fullName = user.getPrenom() + " " + user.getNom();
    }

    // ─── UserDetails contract ──────────────────────────────────────────────────
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override public String getPassword()             { return password; }
    @Override public String getUsername()             { return email;    }
    @Override public boolean isAccountNonExpired()    { return true;     }
    @Override public boolean isAccountNonLocked()     { return true;     }
    @Override public boolean isCredentialsNonExpired(){ return true;     }
    @Override public boolean isEnabled()              { return true;     }

    // ─── Extra accessors used in controllers ──────────────────────────────────
    public Integer getUserId()   { return userId;   }
    public String  getRole()     { return role;     }
    public String  getFullName() { return fullName; }
}
