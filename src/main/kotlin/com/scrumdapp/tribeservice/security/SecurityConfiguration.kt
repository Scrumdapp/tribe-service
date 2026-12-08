package com.scrumdapp.tribeservice.security

import com.scrumdapp.passportplugin.filters.PassportAuthFilter
import com.scrumdapp.passportplugin.filters.usePassport
import com.scrumdapp.pkgs.errorhandling.security.CustomAccessDeniedHandler
import com.scrumdapp.pkgs.errorhandling.security.CustomAuthenticationEntrypoint
import com.scrumdapp.pkgs.errorhandling.security.useExceptionHandling
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
@EnableWebSecurity
class SecurityConfiguration(
    private val passportFilter: PassportAuthFilter,
    private val authenticationEntrypoint: CustomAuthenticationEntrypoint,
    private val accessDeniedHandler: CustomAccessDeniedHandler,
) {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .usePassport(passportFilter)
            .useExceptionHandling(authenticationEntrypoint, accessDeniedHandler)

            .authorizeHttpRequests {
                it.requestMatchers("/tribes").hasAuthority("COACH")
                it.requestMatchers("/tribes/{tribeId}").hasAuthority("COACH")
                it.requestMatchers("/tribes/{tribeId}/users").hasAuthority("COACH")
                it.requestMatchers("/tribes/{tribeId}/groups/*").hasAuthority("COACH")
                it.requestMatchers("/tribes/{tribeId}/sessions/*").hasAuthority("COACH")
                it.anyRequest().denyAll()
            }

        return http.build()
    }
}