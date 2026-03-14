package wasserkarteexporter.helper;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class ConfigLoader {

    public static Properties load(String filename) throws IOException {

        Properties props = new Properties();

        // 1. Try external file (same directory as jar)
        Path external = Paths.get(filename);

        if (Files.exists(external)) {
            try (InputStream in = Files.newInputStream(external)) {
                props.load(in);
                System.out.println("Loaded config from filesystem: " + external.toAbsolutePath());
                return props;
            }
        }

        // 2. Fallback to classpath resource
        try (InputStream in = ConfigLoader.class
                .getClassLoader()
                .getResourceAsStream(filename)) {

            if (in == null)
                throw new FileNotFoundException("Config not found: " + filename);

            props.load(in);
            System.out.println("Loaded config from classpath resource");
        }

        return props;
    }
}