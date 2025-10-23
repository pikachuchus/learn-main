package com.ape.apeframework.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.*;
import java.util.Optional;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private Optional<Path> findTarget(String start, String targetDirName) {
        Path startPath = Paths.get(start);
        try {
            return Files.walk(startPath, 4) // 搜索深度 4（根据需要调整）
                    .filter(Files::isDirectory)
                    .filter(p -> p.getFileName().toString().equals(targetDirName))
                    .findFirst();
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry){
        String cwd = System.getProperty("user.dir");
        Optional<Path> opt = findTarget(cwd, "learn_server-master");
        Path base = opt.orElse(Paths.get(cwd));

        // 把各个目录映射为静态资源
        String baseUri = base.toAbsolutePath().toUri().toString(); // file:/...
        String imgLocation = base.resolve("img").toAbsolutePath().toUri().toString();
        String videoLocation = base.resolve("video").toAbsolutePath().toUri().toString();
        String fileLocation = base.resolve("file").toAbsolutePath().toUri().toString();
        String logsLocation = base.resolve("logs").toAbsolutePath().toUri().toString();

        registry.addResourceHandler("/img/**").addResourceLocations(imgLocation);
        registry.addResourceHandler("/video/**").addResourceLocations(videoLocation);
        registry.addResourceHandler("/file/**").addResourceLocations(fileLocation);
        registry.addResourceHandler("/logs/**").addResourceLocations(logsLocation);

        System.out.println("Auto-detected base: " + base.toAbsolutePath());
        System.out.println("Auto-detected img location: " + imgLocation);
        System.out.println("Auto-detected video location: " + videoLocation);
        System.out.println("Auto-detected file location: " + fileLocation);
        System.out.println("Auto-detected logs location: " + logsLocation);
    }
}
