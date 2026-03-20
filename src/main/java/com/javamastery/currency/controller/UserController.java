package com.javamastery.currency.controller;

import com.javamastery.currency.dto.UserRoleUpdateDto;
import com.javamastery.currency.dto.UserSignUpDto;
import com.javamastery.currency.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class UserController {

  private final UserService userService;

  @Operation(summary = "Sign up new user",
      description = "Get username and password and save user in database",
      tags = {"User"}
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "201", description = "User signed up"),
      @ApiResponse(responseCode = "409", description = "User with username already exist")
  })
  @PostMapping
  public ResponseEntity<Void> signup(@RequestBody UserSignUpDto userSignUpDto) {
    userService.signup(userSignUpDto);
    return ResponseEntity.status(HttpStatus.CREATED).build();
  }

  @Operation(summary = "Update user's role",
      description = "Update user's role by username, only admin can do that",
      tags = {"User"}
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "User role updated successfully"),
      @ApiResponse(responseCode = "401", description = "Unauthorized"),
      @ApiResponse(responseCode = "403", description = "Forbidden if role not admin"),
      @ApiResponse(responseCode = "404", description = "User with that username do not exist")
  })
  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping
  public ResponseEntity<Void> updateUserRole(@RequestBody UserRoleUpdateDto userRoleUpdateDto) {
    userService.updateUserRole(userRoleUpdateDto);
    return ResponseEntity.status(HttpStatus.OK).build();
  }

  @Operation(summary = "Delete user",
      description = "Delete user by username, only admin can do that",
      tags = {"User"}
  )
  @ApiResponses(value = {
      @ApiResponse(responseCode = "204", description = "User deleted successfully"),
      @ApiResponse(responseCode = "401", description = "Unauthorized"),
      @ApiResponse(responseCode = "403", description = "Forbidden if role not admin"),
      @ApiResponse(responseCode = "404", description = "User with that username do not exist")
  })
  @DeleteMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Void> deleteUserRole(@RequestParam String username) {
    userService.deleteUser(username);
    return ResponseEntity.noContent().build();
  }
}
