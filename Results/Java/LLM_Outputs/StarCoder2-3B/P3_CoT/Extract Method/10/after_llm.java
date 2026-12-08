// Task: Step 1 - Identify code smells for Extract Method. Step 2 - Refactor the Java code below while preserving behavior.
package org.springframework.boot.loader.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.loader.tools.util.Util;

/**
 * @author 
 */
public class Main {

    public static void main(String[] args) throws IOException {
        Path path = Paths.get(args[0]);
        List<String> lines = Files.readAllLines(path);
        List<String> newLines = new ArrayList<>();
        for (String line : lines) {
            String newLine = Util.replace(line, "org.springframework.boot.loader.tools.util.Util", "org.springframework.boot.loader.tools.util.Util2");
            newLines.add(newLine);
        }
        Files.write(path, newLines);
    }

}

// Refactored Java code:
```java