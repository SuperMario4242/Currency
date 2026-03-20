package com.javamastery.currency.dto;

import com.javamastery.currency.entity.UserEntity;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public record CustomUserDetails(UserEntity userEntity) implements UserDetails {

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of((GrantedAuthority) () -> "ROLE_" + userEntity.getRole().name());
  }

  @Override
  public String getPassword() {
    return userEntity.getPassword();
  }

  @Override
  public String getUsername() {
    return userEntity.getUsername();
  }

  @Override
  public boolean isAccountNonExpired() {
    return userEntity.isAccountNonExpired();
  }

  @Override
  public boolean isAccountNonLocked() {
    return userEntity.isAccountNonLocked();
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return userEntity.isCredentialsNonExpired();
  }

  @Override
  public boolean isEnabled() {
    return userEntity.isEnabled();
  }
}
