```java
// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.indexing;

import com.intellij.ide.lightEdit.LightEdit;
import com.intellij.navigation.ItemPresentation;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.DumbServiceImpl;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.RootsChangeRescanningInfo;
import com.intellij.openapi.projectRoots.Sdk;
import com.intellij.openapi.roots.AdditionalLibraryRootsProvider;
import com.intellij.openapi.roots.SyntheticLibrary;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.vfs.VfsUtilCore;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.platform.backend.workspace.WorkspaceModel;
import com.intellij.platform.workspace.jps.entities.*;
import com.intellij.platform.workspace.storage.EntityChange;
import com.intellij.platform.workspace.storage.EntityPointer;
import com.intellij.platform.workspace.storage.EntityStorage;
import com.intellij.platform.workspace.storage.WorkspaceEntity;
import com.intellij.util.SmartList;
import com.intellij.util.containers.ContainerUtil;
import com.intellij.util.indexing.BuildableRootsChangeRescanningInfoImpl.BuiltRescanningInfo;
import com.intellij.util.indexing.dependenciesCache.DependenciesIndexedStatusService;
import com.intellij.util.indexing.dependenciesCache.DependenciesIndexedStatusService.StatusMark;
import com.intellij.util.indexing.roots.IndexableEntityProvider;
import com.intellij.util.indexing.roots.IndexableEntityProvider.IndexableIteratorBuilder;
import com.intellij.util.indexing.roots.IndexableFilesIterator;
import com.intellij.util.indexing.roots.WorkspaceIndexingRootsBuilder;
import com.intellij.util.indexing.roots.builders.IndexableIteratorBuilders;
import com.intellij.util.indexing.roots.builders.IndexableSetContributorFilesIteratorBuilder;
import com.intellij.util.indexing.roots.builders.SyntheticLibraryIteratorBuilder;
import com.intellij.workspaceModel.core.fileIndex.DependencyDescription;
import com.intellij.workspaceModel.core.fileIndex.EntityStorageKind;
import com.intellij.workspaceModel.core.fileIndex.WorkspaceFileIndexContributor;
import com.intellij.workspaceModel.core.fileIndex.impl.WorkspaceFileIndexImpl;
import kotlin.Pair;
import kotlin.sequences.SequencesKt;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.TestOnly;

import java.util.*;
import java.util.stream.Collectors;

final class EntityIndexingServiceImpl implements EntityIndexingServiceEx {
    private static final Logger LOG = Logger.getInstance(EntityIndexingServiceImpl.class);
    private static final RootChangesLogger ROOT_CHANGES_LOGGER = new RootChangesLogger();
    @NotNull
    private final CustomEntitiesCausingReindexTracker tracker = new CustomEntitiesCausingReindexTracker();

    @Override
    public void indexChanges(@NotNull Project project, @NotNull List<? extends RootsChangeRescanningInfo> changes) {
        if (!(FileBasedIndex.getInstance() instanceof FileBasedIndexImpl)) return;
        if (LightEdit.owns(project)) return;
        if (!UnindexedFilesScanner.isFirstProjectScanningRequested(project)) return;
        if (changes.isEmpty()) {
            runFullRescan(project, "Project roots have changed");
        }
        if (DumbServiceImpl.isSynchronousTaskExecution()) {
            doIndexChanges(project, changes);
        }
        else {
            ApplicationManager.getApplication().executeOnPooledThread(() -> doIndexChanges(project, changes));
        }
    }

    private static void doIndexChanges(@NotNull Project project, @NotNull List<? extends RootsChangeRescanningInfo> changes) {
        boolean indexDependencies = false;
        for (RootsChangeRescanningInfo change : changes) {
            if (change == RootsChangeRescanningInfo.TOTAL_RESCAN) {
                runFullRescan(project, "Reindex requested by project root model changes");
                return;
            }
            else if (change == RootsChangeRescanningInfo.RESCAN_DEPENDENCIES_IF_NEEDED) {
                if (!indexDependencies && !DependenciesIndexedStatusService.shouldBeUsed()) {
                    runFullRescan(project, "Reindex of changed dependencies requested, but not enabled");
                    return;
                }
                else {
                    indexDependencies = true;
                }
            }
        }
        List<IndexableIteratorBuilder> builders = new SmartList<>();

        StatusMark dependenciesStatusMark = null;
        if (indexDependencies) {
            Pair<Collection<? extends IndexableIteratorBuilder>, StatusMark> dependencyBuildersPair =
                    DependenciesIndexedStatusService.getInstance(project).getDeltaWithLastIndexedStatus();
            if (dependencyBuildersPair == null) {
                runFullRescan(project, "Reindex of changed dependencies requested, but status is not initialized");
                return;
            }
            builders.addAll(dependencyBuildersPair.getFirst());
            dependenciesStatusMark = dependencyBuildersPair.getSecond();
        }

        EntityStorage entityStorage = WorkspaceModel.getInstance(project).getCurrentSnapshot();
        for (RootsChangeRescanningInfo change : changes) {
            if (change == RootsChangeRescanningInfo.NO_RESCAN_NEEDED || change == RootsChangeRescanningInfo.RESCAN_DEPENDENCIES_IF_NEEDED) {
                continue;
            }
            if (change instanceof WorkspaceEventRescanningInfo) {
                builders.addAll(getBuildersOnWorkspaceChange(project, ((WorkspaceEventRescanningInfo)change).events, entityStorage));
            }
            else if (change instanceof WorkspaceEntitiesRootsChangedRescanningInfo) {
                List<EntityPointer<WorkspaceEntity>> pointers = ((WorkspaceEntitiesRootsChangedRescanningInfo)change).references;
                List<@NotNull WorkspaceEntity> entities = ContainerUtil.mapNotNull(pointers, (ref) -> ref.resolve(entityStorage));
                builders.addAll(getBuildersOnWorkspaceEntitiesRootsChange(project, entities, entityStorage));
            }
            else if (change instanceof BuiltRescanningInfo) {
                builders.addAll(getBuildersOnBuildableChangeInfo((BuiltRescanningInfo)change, project, entityStorage));
            }
            else {
                LOG.warn("Unexpected change " + change.getClass() + " " + change + ", full reindex requested");
                runFullRescan(project, "Reindex on unexpected change in EntityIndexingServiceImpl");
                return;
            }
        }

        if (!builders.isEmpty()) {
            List<IndexableFilesIterator> mergedIterators =
                    IndexableIteratorBuilders.INSTANCE.instantiateBuilders(builders, project, entityStorage);

            if (!mergedIterators.isEmpty()) {
                List<String> debugNames = ContainerUtil.map(mergedIterators, IndexableFilesIterator::getDebugName);
                LOG.debug("Accumulated iterators: " + debugNames);
                int maxNamesToLog = 10;
                String reasonMessage = "changes in: " + debugNames
                        .stream()
                        .limit(maxNamesToLog)
                        .map(StringUtil::wrapWithDoubleQuote).collect(Collectors.joining(", "));
                if (debugNames.size() > maxNamesToLog) {
                    reasonMessage += " and " + (debugNames.size() - maxNamesToLog) + " iterators more";
                }
                logRootChanges(project, false);
                new UnindexedFilesScanner(project, mergedIterators, dependenciesStatusMark, reasonMessage).queue();
            }
        }
    }

    private static void runFullRescan(@NotNull Project project, @NotNull @NonNls String reason) {
        logRootChanges(project, true);
        new UnindexedFilesScanner(project, reason).queue();
    }


    private static void logRootChanges(@NotNull Project project, boolean isFullReindex) {
        if (ApplicationManager.getApplication().isUnitTestMode()) {
            if (LOG.isDebugEnabled()) {
                String message = isFullReindex ?
                        "Project roots of " + project.getName() + " have changed" :
                        "Project roots of " + project.getName() + " will be partially reindexed";
                LOG.debug(message, new Throwable());
            }
        }
        else {
            ROOT_CHANGES_LOGGER.info(project, isFullReindex);
        }
    }

    @TestOnly
    @NotNull
    static List<IndexableFilesIterator> getIterators(@NotNull Project project,
                                                     @NotNull Collection<? extends EntityChange<?>> events) {
        EntityStorage entityStorage = WorkspaceModel.getInstance(project).getCurrentSnapshot();
        List<IndexableIteratorBuilder> result = getBuildersOnWorkspaceChange(project, events, entityStorage);
        return IndexableIteratorBuilders.INSTANCE.instantiateBuilders(result, project, entityStorage);
    }

    private enum Change {
        Added, Replaced, Removed;

        static Change fromEntityChange(EntityChange<?> change) {
            if (change instanceof EntityChange.Added<?>) return Added;
            if (change instanceof EntityChange.Replaced<?>) return Replaced;
            if (change instanceof EntityChange.Removed<?>) return Removed;
            throw new IllegalStateException("Unexpected change " + change);
        }
    }

    @NotNull
    private static List<IndexableIteratorBuilder> getBuildersOnWorkspaceChange(@NotNull Project project,
                                                                               @NotNull Collection<? extends EntityChange<?>> events,
                                                                               @NotNull EntityStorage entityStorage) {
        List<IndexableIteratorBuilder> builders = new SmartList<>();
        WorkspaceIndexingRootsBuilder descriptionsBuilder = new WorkspaceIndexingRootsBuilder(false);
        for (EntityChange<? extends WorkspaceEntity> change : events) {
            collectIteratorBuildersOnChange(Change.fromEntityChange(change), change.getOldEntity(), change.getNewEntity(), project, builders,
                    descriptionsBuilder, entityStorage);
        }
        builders.addAll(descriptionsBuilder.createBuilders(project));
        return builders;
    }

    private static <E extends WorkspaceEntity> void collectIteratorBuildersOnChange(@NotNull Change change,
                                                                                    @Nullable E oldEntity,
                                                                                    @Nullable E newEntity,
                                                                                    @NotNull Project project,
                                                                                    @NotNull Collection<? super IndexableIteratorBuilder> builders,
                                                                                    @NotNull WorkspaceIndexingRootsBuilder descriptionsBuilder,
                                                                                    @NotNull EntityStorage entityStorage) {
        LOG.assertTrue(newEntity != null || change == Change.Removed, "New entity " + newEntity + ", change " + change);
        LOG.assertTrue(oldEntity != null || change == Change.Added, "Old entity " + oldEntity +