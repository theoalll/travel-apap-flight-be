package apap.ti._5.flight_2306165660_be.config;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import apap.ti._5.flight_2306165660_be.security.ApiKeyFilter;
import apap.ti._5.flight_2306165660_be.security.jwt.JwtAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    
    private final ApiKeyFilter apiKeyFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .cors(cors -> {})
                .csrf(AbstractHttpConfigurer::disable)
                .addFilterBefore(apiKeyFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() 
                        
                        .requestMatchers("/api").hasAnyRole("SUPERADMIN", "FLIGHT_AIRLINE")
                        .requestMatchers("/api/airplanes/**").hasAnyRole("SUPERADMIN", "FLIGHT_AIRLINE")

                        .requestMatchers("/api/flights/all").hasAnyRole("SUPERADMIN", "FLIGHT_AIRLINE", "CUSTOMER")
                        .requestMatchers("/api/flights/*").hasAnyRole("SUPERADMIN", "FLIGHT_AIRLINE", "CUSTOMER")
                        .requestMatchers("/api/flights/create").hasAnyRole("SUPERADMIN", "FLIGHT_AIRLINE")
                        .requestMatchers("/api/flights/*/update").hasAnyRole("SUPERADMIN", "FLIGHT_AIRLINE")
                        .requestMatchers("/api/flights/*/delete").hasAnyRole("SUPERADMIN", "FLIGHT_AIRLINE")

                        .requestMatchers("/api/bookings").hasAnyRole("SUPERADMIN", "FLIGHT_AIRLINE", "CUSTOMER")
                        .requestMatchers("/api/bookings/create").hasAnyRole("SUPERADMIN", "CUSTOMER")
                        .requestMatchers("/api/bookings/*").hasAnyRole("SUPERADMIN", "CUSTOMER")
                        .requestMatchers("/api/bookings/*/update").hasAnyRole("SUPERADMIN", "CUSTOMER")
                        .requestMatchers("/api/bookings/*/delete").hasAnyRole("SUPERADMIN", "CUSTOMER")
                        .requestMatchers("/api/bookings/statistics").hasAnyRole("SUPERADMIN", "FLIGHT_AIRLINE")

                        .requestMatchers("/api/bill").hasAnyRole("SUPERADMIN", "CUSTOMER", "FLIGHT_AIRLINE", "ACCOMODATION_OWNER", "RENTAL_VENDOR", "INSURANCE_PROVIDER", "TOUR_PACKAGE_VENDOR")
                        .requestMatchers("/api/bill/create").permitAll()
                        .requestMatchers("/api/bill/detail/*").permitAll()
                        .requestMatchers("/api/bill/*").hasAnyRole("FLIGHT_AIRLINE", "ACCOMODATION_OWNER", "RENTAL_VENDOR", "INSURANCE_PROVIDER", "TOUR_PACKAGE_VENDOR", "CUSTOMER")
                        .requestMatchers("/api/bill/*/pay").hasAnyRole("CUSTOMER")

                        .requestMatchers("/api/profile/customers").authenticated()

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}