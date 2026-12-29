package com.invoice.config;
import com.invoice.entity.User; import com.invoice.repository.UserRepository;
import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.*;
@Configuration
public class AppConfig {
 @Bean CommandLineRunner createDemoClerk(UserRepository users){return args->{if(users.count()==0){User u=new User();u.setName("Demo Clerk");u.setEmail("clerk@local.test");u.setPassword("development-only");u.setRole("CLERK");users.save(u);}};}
}
