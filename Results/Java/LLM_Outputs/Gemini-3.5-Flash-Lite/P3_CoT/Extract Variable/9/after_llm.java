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
            Path ultimateMarkerPath = home.resolve(ULTIMATE_REPO_MARKER_FILE);
            if (Files.exists(ultimateMarkerPath)) {
                return home;
            }
            
            // Handle Rider layout case
            Path riderUltimateDir = home.resolve("ultimate");
            Path riderUltimateMarkerPath = riderUltimateDir.resolve(ULTIMATE_REPO_MARKER_FILE);
            if (Files.exists(riderUltimateMarkerPath)) {
                return riderUltimateDir;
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
            Path communityMarkerPath = home.resolve(COMMUNITY_REPO_MARKER_FILE);
            if (Files.exists(communityMarkerPath)) {
                return new BuildDependenciesCommunityRoot(home);
            }

            Path nestedCommunityDir = home.resolve("community");
            Path nestedCommunityMarkerPath = nestedCommunityDir.resolve(COMMUNITY_REPO_MARKER_FILE);
            if (Files.exists(nestedCommunityMarkerPath)) {
                return new BuildDependenciesCommunityRoot(nestedCommunityDir);
            }

            // Handle Rider layout case
            Path riderUltimateCommunityDir = home.resolve("ultimate").resolve("community");
            Path riderUltimateCommunityMarkerPath = riderUltimateCommunityDir.resolve(COMMUNITY_REPO_MARKER_FILE);
            if (Files.exists(riderUltimateCommunityMarkerPath)) {
                return new BuildDependenciesCommunityRoot(riderUltimateCommunityDir);
            }

            home = home.getParent();
        }

        throw new IllegalArgumentException("Cannot guess community project home from root '" + start + "'" +
                ", marker file '" + COMMUNITY_REPO_MARKER_FILE + "'");
    }

    private static Path getSomeRoot(Class<?> klass) {
        // Under jps-bootstrap home is already known, reuse it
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