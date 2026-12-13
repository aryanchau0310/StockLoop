
package com.stockloop.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.authentication.BadCredentialsException;

import com.stockloop.dto.request.LoginRequest;
import com.stockloop.dto.request.RegisterRequest;
import com.stockloop.dto.response.AuthResponse;
import com.stockloop.entity.AppUser;
import com.stockloop.entity.Shop;
import com.stockloop.enums.Role;
import com.stockloop.exception.BadRequestException;
import com.stockloop.exception.ConflictException;
import com.stockloop.repository.AppUserRepository;
import com.stockloop.repository.ShopRepository;
import com.stockloop.security.CustomUserDetailsService;
import com.stockloop.security.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final ShopRepository shopRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthService(
            AppUserRepository appUserRepository,
            ShopRepository shopRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService,
            JwtService jwtService) {

        this.appUserRepository = appUserRepository;
        this.shopRepository = shopRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        if (request.role() == null ||
                (request.role() != Role.SELLER &&
                 request.role() != Role.BUYER)) {
            throw new BadRequestException(
                    "Only SELLER and BUYER registration is allowed");
        }

        String email = request.email().trim().toLowerCase();

        if (appUserRepository.existsByEmail(email)) {
            throw new ConflictException(
                    "An account with this email already exists");
        }

        AppUser user = new AppUser();
        user.setName(request.name());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setActive(true);

        AppUser savedUser = appUserRepository.save(user);

        Shop shop = new Shop();
        shop.setOwner(savedUser);
        shop.setShopName(request.shopName());
        shop.setPhone(request.phone());
        shop.setAddress(request.address());

        Shop savedShop = shopRepository.save(shop);

        UserDetails userDetails =
                userDetailsService.loadUserByUsername(savedUser.getEmail());

        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(
                token,
                "Bearer",
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                savedShop.getId(),
                savedShop.getShopName()
        );
    }


@Transactional(readOnly = true)
public AuthResponse login(LoginRequest request) {

    String email = request.email().trim().toLowerCase();

    try {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.password()
                )
        );

    } catch (BadCredentialsException ex) {
        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
        );
    }

    AppUser user = appUserRepository
            .findByEmail(email)
            .orElseThrow(() ->
                    new ResponseStatusException(
                            HttpStatus.UNAUTHORIZED,
                            "Invalid email or password"
                    ));

    Long shopId = null;
    String shopName = null;

    // Admin accounts do not require a shop.
    if (user.getRole() != Role.ADMIN) {

        Shop shop = shopRepository
                .findByOwner_Id(user.getId())
                .orElseThrow(() ->
                        new BadRequestException("Shop profile not found"));

        shopId = shop.getId();
        shopName = shop.getShopName();
    }

    UserDetails userDetails =
            userDetailsService.loadUserByUsername(user.getEmail());

    String token = jwtService.generateToken(userDetails);

    return new AuthResponse(
            token,
            "Bearer",
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getRole().name(),
            shopId,
            shopName
    );
}

}
