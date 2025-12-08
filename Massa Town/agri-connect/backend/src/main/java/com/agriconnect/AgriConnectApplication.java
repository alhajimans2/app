package com.agriconnect;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.agriconnect.entity.User;
import com.agriconnect.entity.UserType;
import com.agriconnect.repository.UserRepository;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class AgriConnectApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgriConnectApplication.class, args);
    }

    // Startup seeder disabled; use /auth/register endpoint to create test users
    // @Bean
    // CommandLineRunner seedTestUser(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    //     return args -> {
    //         String phone = "+23210000051";
    //         String email = "test.buyer@example.com";
    //         if (userRepository.findByPhoneNumber(phone).isEmpty() && userRepository.findByEmail(email).isEmpty()) {
    //             User user = User.builder()
    //                     .firstName("Test")
    //                     .lastName("Buyer")
    //                     .phoneNumber(phone)
    //                     .email(email)
    //                     .password(passwordEncoder.encode("TestPass123"))
    //                     .userType(UserType.BUYER)
    //                     .location("Freetown")
    //                     .bio("Seeded test buyer account")
    //                     .active(true)
    //                     .verified(true)
    //                     .build();
    //             userRepository.save(user);
    //         }
    //     };
    // }

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration()
            .setSkipNullEnabled(true)
            .setAmbiguityIgnored(true);
        return mapper;
    }

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Agri-Connect API")
                .version("1.0.0")
                .description("Digital Marketplace and Supply Chain Platform for Local Farmers in Sierra Leone")
                .contact(new Contact()
                    .name("Agri-Connect Support")
                    .email("support@agriconnect.sl")));
    }
}
