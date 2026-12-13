
package com.stockloop.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.stockloop.enums.Role;

public record RegisterRequest(

    @NotBlank(message = "Name is required")
    String name,

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    String email,

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must contain at least 8 characters")
    String password,

    @NotBlank(message = "Phone number is required")
    String phone,

    @NotBlank(message = "Shop name is required")
    String shopName,

    @NotBlank(message = "Shop address is required")
    String address,

    @NotNull(message = "Account role is required")
    Role role

) {}
