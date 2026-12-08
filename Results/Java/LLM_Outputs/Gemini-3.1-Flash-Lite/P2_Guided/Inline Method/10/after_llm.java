package com.intellij.openapi.projectRoots.ex;

import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.projectRoots.JavaSdkType;
import com.intellij.openapi.projectRoots.Sdk;
import com.intellij.openapi.roots.ModuleRootManager;
import com.intellij.openapi.roots.ProjectRootManager;
import com.intellij.util.containers.ContainerUtil;
import com.intellij.util.lang.JavaVersion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * @author Eugene Zhuravlev
 */
public final class PathUtilEx {

    @Nullable
    public static Sdk getAnyJdk(@NotNull Project project) {
        Sdk projectJdk = ProjectRootManager.getInstance(project).getProjectSdk();
        if (projectJdk != null && projectJdk.getSdkType() instanceof JavaSdkType) {
            return projectJdk;
        }
        Collection<? extends Module> modules = Arrays.asList(ModuleManager.getInstance(project).getModules());
        List<Sdk> jdks = ContainerUtil.mapNotNull(modules, module -> {
            if (module == null) return null;
            Sdk sdk = ModuleRootManager.getInstance(module).getSdk();
            if (sdk == null || !(sdk.getSdkType() instanceof JavaSdkType)) return null;
            return sdk;
        });
        if (jdks.isEmpty()) {
            return null;
        }
        return jdks.stream().max(Comparator.comparing(jdk -> JavaVersion.tryParse(jdk.getVersionString()), Comparator.nullsFirst(Comparator.naturalOrder()))).orElse(null);
    }

    /**
     * @deprecated the meaning of this method is unclear, choose a JDK using explicit criteria instead 
     */
    @Deprecated(forRemoval = true)
    @Nullable
    public static Sdk chooseJdk(@NotNull Collection<? extends Module> modules) {
        List<Sdk> jdks = ContainerUtil.mapNotNull(modules, module -> {
            if (module == null) return null;
            Sdk sdk = ModuleRootManager.getInstance(module).getSdk();
            if (sdk == null || !(sdk.getSdkType() instanceof JavaSdkType)) return null;
            return sdk;
        });
        if (jdks.isEmpty()) {
            return null;
        }
        return jdks.stream().max(Comparator.comparing(jdk -> JavaVersion.tryParse(jdk.getVersionString()), Comparator.nullsFirst(Comparator.naturalOrder()))).orElse(null);
    }
}