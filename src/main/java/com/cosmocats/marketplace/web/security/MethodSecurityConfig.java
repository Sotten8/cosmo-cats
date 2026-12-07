package com.cosmocats.marketplace.web.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@Profile("!no-auth")
@EnableMethodSecurity
public class MethodSecurityConfig {
}
