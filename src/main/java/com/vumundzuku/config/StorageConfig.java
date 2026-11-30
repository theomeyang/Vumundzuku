package com.vumundzuku.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "app")
public class StorageConfig {

    private String fileUploadDir = "./uploads";

    @PostConstruct
    public void init() {
        try{
            Path path = Paths.get(fileUploadDir).toAbsolutePath().normalize();
            Files.createDirectories(path);
            log.info("File upload directory initialized at: {}", path);
        }catch(IOException ex){
            log.error("Could not initialize file upload directory!", ex);
            throw new RuntimeException("Could not initialize storage directory!", ex);
        }
    }
}
