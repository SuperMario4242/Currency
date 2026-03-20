package com.javamastery.currency.dto;

import lombok.Builder;

@Builder
public record UserSignUpDto(String username,
                            String password) {

}
