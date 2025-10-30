package com.example.Pong.configuration;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;


import javax.sql.DataSource;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);
    //Fetch the datasource from properties file(which is h2 right now)
    @Autowired
    DataSource dataSource;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity.authorizeHttpRequests((requests) -> requests
                //h2-console and its contained urls should be permitted and do not require authentication
                .requestMatchers("/h2-console/**").permitAll()
                .anyRequest().authenticated());
        httpSecurity.httpBasic(withDefaults());
        httpSecurity.formLogin(withDefaults());
        //disabling csrf doesn't ask for login when connecting with h2 database on localhost
        httpSecurity.csrf(csrf -> csrf.disable());
        //we don't want sessions for REST
//        httpSecurity.sessionManagement(session
//                ->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        httpSecurity.headers(headers -> headers.frameOptions(frameOptionsConfig -> frameOptionsConfig.sameOrigin()));

        return httpSecurity.build();


    }


    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user1 = User.withUsername("user1")
                .password(passwordEncoder().encode("pass"))
                .roles("USER")
                .build();
        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder().encode("adds"))
                .roles("ADMIN")
                .build();

        JdbcUserDetailsManager userDetailsManager = new JdbcUserDetailsManager(dataSource);
        userDetailsManager.createUser(user1);
        userDetailsManager.createUser(admin);
        return userDetailsManager;


    }


//    This can be used to create as many users we want with roles.
//    The users and its data is stored in RAM and doesn't persist.
//    @Bean
//    public UserDetailsService userDetailsServiceViaInMemory(){
//        UserDetails user1 = User.withUsername("user1")
//                .password("{noop}pass")
//                .roles("USER")
//                .build();
//        UserDetails admin = User.withUsername("admin")
//                .password("{noop}adds")
//                .roles("ADMIN")
//                .build();
//
//
//        return new InMemoryUserDetailsManager(user1,amin);
//    }
//
//}


    @Bean
    public PasswordEncoder passwordEncoder(){
//        if we want different encoder then we can just return different encoder below
        return new BCryptPasswordEncoder();
    }

}