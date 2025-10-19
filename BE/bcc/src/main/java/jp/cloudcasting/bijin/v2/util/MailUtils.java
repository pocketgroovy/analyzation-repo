package jp.cloudcasting.bijin.v2.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

public class MailUtils {

    public static String getMailContent(String fileResource) throws IOException {
        Resource resource = new ClassPathResource(fileResource);
        InputStream inputStream = resource.getInputStream();

        return readFromInputStream(inputStream);
    }

    private static String readFromInputStream(InputStream inputStream) throws IOException {
        StringBuilder resultStringBuilder = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"))) {
            String line;
            while ((line = br.readLine()) != null) {
                resultStringBuilder.append(line).append("");
            }
        }
        return resultStringBuilder.toString();
    }
}
