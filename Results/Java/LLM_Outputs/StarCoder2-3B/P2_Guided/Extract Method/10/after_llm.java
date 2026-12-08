```
package org.springframework.boot.loader.tools;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.boot.loader.tools.util.FileUtil;

/**
 * @author 
 */
public class Main {

	public static void main(String[] args) throws IOException {
		if (args.length < 2) {
			System.err.println("Usage: java -jar spring-boot-loader-tools.jar <command> <file> [<file>...]");
			System.exit(1);
		}
		String command = args[0];
		List<Path> paths = Arrays.stream(args).skip(1).map(Paths::get).collect(Collectors.toList());
		switch (command) {
		case "jar":
			jar(paths);
			break;
		case "zip":
			zip(paths);
			break;
		default:
			System.err.println("Unknown command: " + command);
			System.exit(1);
		}
	}

	private static void jar(List<Path> paths) throws IOException {
		FileUtil.jar(paths.get(0), paths.subList(1, paths.size()));
	}

	private static void zip(List<Path> paths) throws IOException {
		FileUtil.zip(paths.get(0), paths.subList(1, paths.size()));
	}

	private static void unpack(Path path) throws IOException {
		Files.walk(path).filter(Files::isRegularFile).forEach(file -> {
			try {
				FileUtil.unpack(file);
			}
			catch (IOException ex) {
				System.err.println(ex.getMessage());
			}
		});
	}

	private static void unpack(List<Path> paths) throws IOException {
		paths.forEach(Main::unpack);
	}

	private static void pack(Path path) throws IOException {
		FileUtil.pack(path);
	}

	private static void pack(List<Path> paths) throws IOException {
		paths.forEach(Main::pack);
	}

	private static void extract(Path path) throws IOException {
		FileUtil.extract(path);
	}

	private static void extract(List<Path> paths) throws IOException {
		paths.forEach(Main::extract);
	}

	private static void extract(Path path, Path destination) throws IOException {
		FileUtil.extract(path, destination);
	}

	private static void extract(List<Path> paths, Path destination) throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination));
	}

	private static void extract(Path path, Path destination, String prefix) throws IOException {
		FileUtil.extract(path, destination, prefix);
	}

	private static void extract(List<Path> paths, Path destination, String prefix) throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination, prefix));
	}

	private static void extract(Path path, Path destination, String prefix, String suffix) throws IOException {
		FileUtil.extract(path, destination, prefix, suffix);
	}

	private static void extract(List<Path> paths, Path destination, String prefix, String suffix) throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination, prefix, suffix));
	}

	private static void extract(Path path, Path destination, String prefix, String suffix, boolean recursive)
			throws IOException {
		FileUtil.extract(path, destination, prefix, suffix, recursive);
	}

	private static void extract(List<Path> paths, Path destination, String prefix, String suffix, boolean recursive)
			throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination, prefix, suffix, recursive));
	}

	private static void extract(Path path, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative) throws IOException {
		FileUtil.extract(path, destination, prefix, suffix, recursive, relative);
	}

	private static void extract(List<Path> paths, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative) throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination, prefix, suffix, recursive, relative));
	}

	private static void extract(Path path, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot) throws IOException {
		FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot);
	}

	private static void extract(List<Path> paths, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot) throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot));
	}

	private static void extract(Path path, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix) throws IOException {
		FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot, relativeToRootPrefix);
	}

	private static void extract(List<Path> paths, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix) throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot,
				relativeToRootPrefix));
	}

	private static void extract(Path path, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative)
			throws IOException {
		FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot, relativeToRootPrefix,
				relativeToRootPrefixRelative);
	}

	private static void extract(List<Path> paths, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative)
			throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot,
				relativeToRootPrefix, relativeToRootPrefixRelative));
	}

	private static void extract(Path path, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix) throws IOException {
		FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot, relativeToRootPrefix,
				relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix);
	}

	private static void extract(List<Path> paths, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix) throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot,
				relativeToRootPrefix, relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix));
	}

	private static void extract(Path path, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix, boolean relativeToRootPrefixRelativePrefixPrefix)
			throws IOException {
		FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot, relativeToRootPrefix,
				relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix, relativeToRootPrefixRelativePrefixPrefix);
	}

	private static void extract(List<Path> paths, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix, boolean relativeToRootPrefixRelativePrefixPrefix)
			throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot,
				relativeToRootPrefix, relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix,
				relativeToRootPrefixRelativePrefixPrefix));
	}

	private static void extract(Path path, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix, boolean relativeToRootPrefixRelativePrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefix) throws IOException {
		FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot, relativeToRootPrefix,
				relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix, relativeToRootPrefixRelativePrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefix);
	}

	private static void extract(List<Path> paths, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix, boolean relativeToRootPrefixRelativePrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefix) throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot,
				relativeToRootPrefix, relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix,
				relativeToRootPrefixRelativePrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefix));
	}

	private static void extract(Path path, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix, boolean relativeToRootPrefixRelativePrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefix)
			throws IOException {
		FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot, relativeToRootPrefix,
				relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix, relativeToRootPrefixRelativePrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefixPrefix);
	}

	private static void extract(List<Path> paths, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix, boolean relativeToRootPrefixRelativePrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefix)
			throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot,
				relativeToRootPrefix, relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix,
				relativeToRootPrefixRelativePrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefixPrefix));
	}

	private static void extract(Path path, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix, boolean relativeToRootPrefixRelativePrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefix) throws IOException {
		FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot, relativeToRootPrefix,
				relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix, relativeToRootPrefixRelativePrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefix);
	}

	private static void extract(List<Path> paths, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix, boolean relativeToRootPrefixRelativePrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefix) throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot,
				relativeToRootPrefix, relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix,
				relativeToRootPrefixRelativePrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefix));
	}

	private static void extract(Path path, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix, boolean relativeToRootPrefixRelativePrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefix)
			throws IOException {
		FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot, relativeToRootPrefix,
				relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix, relativeToRootPrefixRelativePrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefix);
	}

	private static void extract(List<Path> paths, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix, boolean relativeToRootPrefixRelativePrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefix)
			throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot,
				relativeToRootPrefix, relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix,
				relativeToRootPrefixRelativePrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefix));
	}

	private static void extract(Path path, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix, boolean relativeToRootPrefixRelativePrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefixPrefix)
			throws IOException {
		FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot, relativeToRootPrefix,
				relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix, relativeToRootPrefixRelativePrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefixPrefix);
	}

	private static void extract(List<Path> paths, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix, boolean relativeToRootPrefixRelativePrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefixPrefix)
			throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot,
				relativeToRootPrefix, relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix,
				relativeToRootPrefixRelativePrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefixPrefix));
	}

	private static void extract(Path path, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix, boolean relativeToRootPrefixRelativePrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefixPrefixPrefixPrefix)
			throws IOException {
		FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot, relativeToRootPrefix,
				relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix, relativeToRootPrefixRelativePrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefix,
				relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefixPrefixPrefix);
	}

	private static void extract(List<Path> paths, Path destination, String prefix, String suffix, boolean recursive,
			boolean relative, boolean relativeToRoot, boolean relativeToRootPrefix, boolean relativeToRootPrefixRelative,
			boolean relativeToRootPrefixRelativePrefix, boolean relativeToRootPrefixRelativePrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefix,
			boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefixPrefix, boolean relativeToRootPrefixRelativePrefixPrefixPrefixPrefixPrefixPrefixPrefixPrefixPrefix)
			throws IOException {
		paths.forEach(path -> FileUtil.extract(path, destination, prefix, suffix, recursive, relative, relativeToRoot,
				relativeToRootPrefix, relativeToRootPrefixRelative, relativeToRootPrefixRelativePrefix,
				relativeToRootPrefixRelativePrefixPrefix, relativeToRootPrefixRelativePrefixPrefixPrefix