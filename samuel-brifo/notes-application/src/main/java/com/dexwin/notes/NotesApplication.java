package com.dexwin.notes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@SpringBootApplication
public class NotesApplication {

	public static void main(String[] args) {
		SpringApplication.run(NotesApplication.class, args);
	}
	
	
	@Bean
    public OpenAPI openApiUserInfo() {
        return new OpenAPI()
                .info(new Info()
                        .title("Notes-Application API")
                        .version("1.0")
                        .description("exposed REST APIs for notes")
                        .contact(new Contact()
                            .name("Samuel Brifo")
                             .email("samuel.brifo@yahoo.com")));
    }

}


