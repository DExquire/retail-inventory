package com.portfolio.retail.config;

import org.springframework.context.annotation.Configuration;

/**
 * CORS is configured in SecurityConfig#corsConfigurationSource (driven by the
 * app.cors.allowed-origins property). The duplicate bean that used to live here
 * was removed because it clashed with that one and prevented startup.
 */
@Configuration
public class WebConfig {
}
