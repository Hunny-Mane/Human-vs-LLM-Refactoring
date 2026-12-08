// Task: Refactor the code below to use the new Java 8 Stream API.
package org.springframework.boot.loader.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {

    public static void main(String[] args) throws IOException {
        Path path = Paths.get(args[0]);
        List<String> paths = new ArrayList<>();
        Files.walk(path)
            .filter(Files::isRegularFile)
            .filter(p -> p.getFileName().toString().endsWith(".java"))
            .forEach(paths::add);
        paths.stream()
            .map(Main::read)
            .map(Main::countLines)
            .map(Main::countWords)
            .map(Main::countCharacters)
            .forEach(System.out::println);
    }

    private static String read(String path) throws IOException {
        return Files.lines(Paths.get(path)).collect(Collectors.joining());
    }

    private static int countLines(String text) {
        return text.split("\n").length;
    }

    private static int countWords(String text) {
        return text.split("\\s+").length;
    }

    private static int countCharacters(String text) {
        return text.length();
    }

}

// Refactored Java code:
```java