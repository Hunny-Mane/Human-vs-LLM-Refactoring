package com.intellij.openapi.projectRoots.ex;

import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.projectRoots.JavaSdkType;
import com.intellij.openapi.projectRoots.Sdk;
import com.intellij.openapi.roots.ModuleRootManager;
import com.intellij.openapi.roots.ProjectRootManager;
import com.intellij.util.lang.JavaVersion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Objects;

/**
 * @author Eugene Zhuravlev
 */
public final class PathUtilEx {

    @Nullable
    public static Sdk getAnyJdk(@NotNull Project project) {
        return chooseJdk(project, Arrays.asList(ModuleManager.getInstance(project).getModules()));
    }

    /**
     * @deprecated the meaning of this method is unclear, choose a JDK using explicit criteria instead
     */
    @SuppressWarnings("DeprecatedIsStillUsed")
    @Deprecated(forRemoval = true)
    @Nullable
    private static Sdk chooseJdk(@NotNull Project project, @NotNull Collection<? extends Module> modules) {
        Sdk projectJdk = ProjectRootManager.getInstance(project).getProjectSdk();
        if (projectJdk != null && projectJdk.getSdkType() instanceof JavaSdkType) {
            return projectJdk;
        }
        return chooseJdk(modules);
    }

    /**
     * @deprecated the meaning of this method is unclear, choose a JDK using explicit criteria instead 
     */
    @Deprecated(forRemoval = true)
    @Nullable
    public static Sdk chooseJdk(@NotNull Collection<? extends Module> modules) {
        return modules.stream()
                .filter(Objects::nonNull)
                .map(module -> ModuleRootManager.getInstance(module).getSdk())
                .filter(sdk -> sdk != null && sdk.getSdkType() instanceof JavaSdkType)
                .max(Comparator.comparing(
                        jdk -> JavaVersion.tryParse(jdk.getVersionString()),
                        Comparator.nullsFirst(Comparator.naturalOrder())
                ))
                .orElse(null);
    }
}