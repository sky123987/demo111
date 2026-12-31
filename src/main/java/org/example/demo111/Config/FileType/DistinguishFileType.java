package org.example.demo111.Config.FileType;

import org.apache.tika.Tika;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Configuration
public class DistinguishFileType {
    public static final Tika tika = new Tika();
    public String detectByTika(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            return tika.detect(in); // 返回真实 MIME，如 application/pdf
        } catch (IOException e) {
            return "application/octet-stream";
        }
    }
}
