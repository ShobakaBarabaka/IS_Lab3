package com.shobakaBarabaka.infSys3;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
public class Is3Application extends SpringBootServletInitializer {
   protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
      return application.sources(new Class[]{Is3Application.class});
   }

   public static void main(String[] args) {
      SpringApplication.run(Is3Application.class, args);
   }
}
