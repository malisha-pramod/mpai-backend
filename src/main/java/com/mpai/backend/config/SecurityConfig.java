package com.mpai.backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.core.userdetails.UserDetails;

import com.mpai.backend.service.EmailService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private EmailService emailService;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // CSRF protection for Stripe
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/create-checkout-session")
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/static/**", "/css/**", "/js/**", "/images/**", "/forgot-password", "/create-checkout-session").permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler((request, response, authentication) -> {
                    String email = authentication.getName(); 
                    emailService.sendLoginEmail(email);
                    response.sendRedirect("/dashboard");
                })
                .permitAll()
            )
            .oauth2Login(oauth -> oauth
                .loginPage("/login")
                .successHandler((request, response, authentication) -> {
                    OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
                    String email = oAuth2User.getAttribute("email");
                    emailService.sendLoginEmail(email);
                    response.sendRedirect("/dashboard");
                })
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                // Logout එක සාර්ථක වූ පසු ක්‍රියාත්මක වන කොටස
                .logoutSuccessHandler((request, response, authentication) -> {
                    if (authentication != null && authentication.getPrincipal() != null) {
                        String email = "";
                        Object principal = authentication.getPrincipal();

                        if (principal instanceof OAuth2User) {
                            email = ((OAuth2User) principal).getAttribute("email");
                        } else if (principal instanceof UserDetails) {
                            email = ((UserDetails) principal).getUsername();
                        } else {
                            email = principal.toString();
                        }

                        // Email එකක් බව තහවුරු කරගෙන පමණක් යවන්න
                        if (email != null && !email.isEmpty() && email.contains("@")) {
                            emailService.sendLogoutEmail(email);
                        }
                    }
                    // ඊමේල් එක යැවූ පසු ලොගින් පේජ් එකට යොමු කරන්න
                    response.sendRedirect("/login?logout");
                })
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}