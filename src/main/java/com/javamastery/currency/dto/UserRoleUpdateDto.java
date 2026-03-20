package com.javamastery.currency.dto;

import com.javamastery.currency.model.UserRole;
import lombok.Builder;

@Builder
public record UserRoleUpdateDto(String username, UserRole role) {

}
