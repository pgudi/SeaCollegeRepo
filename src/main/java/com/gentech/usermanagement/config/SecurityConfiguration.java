package com.gentech.usermanagement.config;

import static org.springframework.security.config.Customizer.withDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractAuthenticationFilterConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.gentech.usermanagement.service.MyUserDetailsService;
import com.gentech.usermanagement.webtoken.JwtAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
	
	@Autowired
	private MyUserDetailsService userDetailsService;
	
	@Autowired
	private JwtAuthenticationFilter jwtAuthenticationFilter;

    private final CustomAccessDeniedHandler accessDeniedHandler;

    public SecurityConfiguration(CustomAccessDeniedHandler accessDeniedHandler) {
        this.accessDeniedHandler = accessDeniedHandler;
    }

	@Bean
	public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable());
		http.authorizeHttpRequests((requests) -> 
		requests.requestMatchers("/api/v1/home/**","/api/v1/register/**","/api/v1/authenticate","/swagger-ui/**","/v3/api-docs/**","/swagger-ui.html","/api/v1/login").permitAll()
		.requestMatchers("/api/v1/user/**","/api/v1/customers/**","/api/v1/projects/**","/api/v1/employees/**").hasRole("USER")
		.requestMatchers("/api/v1/admin/**","/api/v1/admin/approve/**","/api/v1/customers/**","/api/v1/projects/**","/api/v1/employees/**").hasRole("ADMIN")
		.anyRequest().authenticated()).exceptionHandling(ex -> ex
                .accessDeniedHandler(accessDeniedHandler)
        );
//		http.formLogin(AbstractAuthenticationFilterConfigurer::permitAll);
		http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
		http.httpBasic(withDefaults());
//        http.httpBasic(httpBasic -> httpBasic.disable());
//        http.formLogin(form -> form.disable());
		return http.build();
	}

/*	
	@Bean
	public UserDetailsService userDetailsService()
	{
		UserDetails normalUser=User.builder()
				.username("user1")
				.password(passwordEncoder().encode("welcome1"))
				.roles("USER")
				.build();
		UserDetails adminUser=User.builder()
				.username("admin")
				.password(passwordEncoder().encode("welcome1"))
				.roles("ADMIN")
				.build();
		return new InMemoryUserDetailsManager(normalUser, adminUser);
	}
*/	
	@Bean
	public PasswordEncoder passwordEncoder()
	{
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	public UserDetailsService userDetailsService()
	{
		return userDetailsService;
	}
	
	@Bean 
	public AuthenticationManager authenticationManager()
	{
		return new ProviderManager(authenticationProvider());
	}
	@Bean
	public AuthenticationProvider authenticationProvider()
	{
		DaoAuthenticationProvider provider=new DaoAuthenticationProvider();
		provider.setUserDetailsService(userDetailsService);
		provider.setPasswordEncoder(passwordEncoder());
		return provider;
	}

//    @Bean
//    public AuthenticationManager authenticationManager(
//            AuthenticationConfiguration config) throws Exception {
//        return config.getAuthenticationManager();
//    }
}
