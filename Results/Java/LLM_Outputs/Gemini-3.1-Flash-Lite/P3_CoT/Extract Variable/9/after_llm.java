// Copyright 2000-2022 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.intellij.build;

import com.intellij.util.lang.UrlClassLoader;
import org.jetbrains.intellij.build.dependencies.BuildDependenciesCommunityRoot;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

public final class IdeaProjectLoaderUtil {
    private static final String JPS_BOOTSTRAP_COMMUNITY_HOME_ENV_NAME = "JPS_BOOTSTRAP_COMMUNITY_HOME";
    private static final String ULTIMATE_REPO_MARKER_FILE = ".ultimate.root.marker";
    private static final String COMMUNITY_REPO_MARKER_FILE = "intellij.idea.community.main.iml";

    /**
     * @param klass must be a class inside of idea home directory, the one with <code>file</code> protocol. Jar files in maven directory aren't accepted.
     */
    public static Path guessUltimateHome(Class<?> klass) {
        final Path start = getSomeRoot(klass);
        Path home = start;
        while (home != null) {
            Path rootMarker = home.resolve(ULTIMATE_REPO_MARKER_FILE);
            if (Files.exists(rootMarker)) {
                return home;
            }

            Path ultimateDir = home.resolve("ultimate");
            Path ultimateMarker = ultimateDir.resolve(ULTIMATE_REPO_MARKER_FILE);
            if (Files.exists(ultimateMarker)) {
                return ultimateDir;
            }

            home = home.getParent();
        }

        throw new IllegalArgumentException("Cannot guess ultimate project home from root '" + start + "'" +
                ", marker file '" + ULTIMATE_REPO_MARKER_FILE + "'");
    }

    /**
     * @param klass must be a class inside of idea home directory, the one with <code>file</code> protocol. Jar files in maven directory aren't accepted.
     */
    public static BuildDependenciesCommunityRoot guessCommunityHome(Class<?> klass) {
        final Path start = getSomeRoot(klass);
        Path home = start;

        while (home != null) {
            Path rootMarker = home.resolve(COMMUNITY_REPO_MARKER_FILE);
            if (Files.exists(rootMarker)) {
                return new BuildDependenciesCommunityRoot(home);
            }

            Path communityDir = home.resolve("community");
            Path communityMarker = communityDir.resolve(COMMUNITY_REPO_MARKER_FILE);
            if (Files.exists(communityMarker)) {
                return new BuildDependenciesCommunityRoot(communityDir);
            }

            Path ultimateCommunityDir = home.resolve("ultimate").resolve("community");
            Path ultimateCommunityMarker = ultimateCommunityDir.resolve(COMMUNITY_REPO_MARKER_FILE);
            if (Files.exists(ultimateCommunityMarker)) {
                return new BuildDependenciesCommunityRoot(ultimateCommunityDir);
            }

            home = home.getParent();
        }

        throw new IllegalArgumentException("Cannot guess community project home from root '" + start + "'" +
                ", marker file '" + COMMUNITY_REPO_MARKER_FILE + "'");
    }

    private static Path getSomeRoot(Class<?> klass) {
        String communityHome = System.getenv(JPS_BOOTSTRAP_COMMUNITY_HOME_ENV_NAME);
        if (communityHome != null) {
            return Path.of(communityHome).normalize();
        }

        Path classPath = getPathFromClass(klass);
        if (!classPath.toString().endsWith("class")) {
            throw new IllegalArgumentException(
                    String.format("To guess idea home, you must provide class that resides in .class file inside of idea home dir. " +
                            "But provided %s resides in %s", klass, classPath));
        }
        return classPath;
    }

    private static Path getPathFromClass(Class<?> klass) {
        final URL classFileURL = klass.getResource(klass.getSimpleName() + ".class");
        if (classFileURL == null) {
            throw new IllegalStateException("Could not get .class file location from class " + klass.getName());
        }
        return Path.of(UrlClassLoader.urlToFilePath(classFileURL.getPath()));
    }
}