package io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Loads the bundled word list from the classpath. */
public final class DictionaryLoader {
    public Set<String> loadFromResource(String resourcePath) throws IOException {
        InputStream in = getClass().getClassLoader().getResourceAsStream(resourcePath);
        if (in == null) {
            // Not on the classpath (e.g. resources not marked in the IDE): try the project folder.
            Path file = Path.of("resources", resourcePath);
            if (!Files.isRegularFile(file)) {
                throw new IOException("Put the word list at " + file.toAbsolutePath());
            }
            in = Files.newInputStream(file);
        }
        Set<String> words = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String word = line.trim().toLowerCase(Locale.ROOT);
                if (!word.isEmpty() && !word.startsWith("#")) {
                    words.add(word);
                }
            }
        }
        if (words.isEmpty()) {
            throw new IOException("Word list is empty: " + resourcePath);
        }
        return Set.copyOf(words);
    }
}
