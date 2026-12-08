// Copyright 2000-2019 JetBrains s.r.o. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
package com.intellij.openapi.vcs.changes.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.vcs.changes.Change;
import com.intellij.openapi.vcs.changes.ChangeList;
import com.intellij.openapi.vcs.changes.ChangeListManager;
import com.intellij.openapi.vcs.changes.ChangeListManagerImpl;
import com.intellij.openapi.vcs.changes.ChangeListManagerImpl.ChangeListListener;
import com.intellij.openapi.vcs.changes.ui.ChangesTree.ChangeNode;
import com.intellij.openapi.vcs.changes.ui.ChangesTree.ChangeNodeListener;
import com.intellij.openapi.vcs.changes.ui.ChangesTree.ChangeNodeListener.ChangeNodeEvent;
import com.intellij.openapi.vcs.changes.ui.ChangesTree.ChangeNodeListener.ChangeNodeEvent.ChangeNodeEventType;
import com.intellij.openapi.vcs.changes.ui.ChangesTree.ChangeNodeListener.ChangeNodeEvent.ChangeNodeEventType.ChangeNodeEventType;
import com.intellij.util.containers.ContainerUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ChangeListListener implements ChangeListListener {
  private final Project myProject;
  private final ChangeListManagerImpl myChangeListManager;
  private final ChangesTree myChangesTree;
  private final ChangeNodeListener myChangeNodeListener;

  public ChangeListListener(final Project project, final ChangeListManagerImpl changeListManager, final ChangesTree changesTree, final ChangeNodeListener changeNodeListener) {
    myProject = project;
    myChangeListManager = changeListManager;
    myChangesTree = changesTree;
    myChangeNodeListener = changeNodeListener;
  }

  @Override
  public void changeListAdded(@NotNull final ChangeList changeList) {
    final List<Change> changes = myChangeListManager.getChanges(changeList);
    final ChangeNode[] changeNodes = ContainerUtil.map(changes, change -> myChangesTree.getChangeNode(change));
    myChangeNodeListener.onChangesAdded(changeList, changeNodes);
  }

  @Override
  public void changeListRemoved(@NotNull final ChangeList changeList) {
    final List<Change> changes = myChangeListManager.getChanges(changeList);
    final ChangeNode[] changeNodes = ContainerUtil.map(changes, change -> myChangesTree.getChangeNode(change));
    myChangeNodeListener.onChangesRemoved(changeList, changeNodes);
  }

  @Override
  public void changeListChanged(@NotNull final ChangeList changeList) {
    final List<Change> changes = myChangeListManager.getChanges(changeList);
    final ChangeNode[] changeNodes = ContainerUtil.map(changes, change -> myChangesTree.getChangeNode(change));
    myChangeNodeListener.onChangesChanged(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList) {
    final List<Change> changes = myChangeListManager.getChanges(changeList);
    final ChangeNode[] changeNodes = ContainerUtil.map(changes, change -> myChangesTree.getChangeNode(change));
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList) {
    final List<Change> changes = myChangeListManager.getChanges(changeList);
    final ChangeNode[] changeNodes = ContainerUtil.map(changes, change -> myChangesTree.getChangeNode(change));
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList) {
    final List<Change> changes = myChangeListManager.getChanges(changeList);
    final ChangeNode[] changeNodes = ContainerUtil.map(changes, change -> myChangesTree.getChangeNode(change));
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList) {
    final List<Change> changes = myChangeListManager.getChanges(changeList);
    final ChangeNode[] changeNodes = ContainerUtil.map(changes, change -> myChangesTree.getChangeNode(change));
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesRenamed(changeList, changeNodes);
  }

  @Override
  public void changeListMoved(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesMoved(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedOut(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedOut(changeList, changeNodes);
  }

  @Override
  public void changeListCheckedIn(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChangesCheckedIn(changeList, changeNodes);
  }

  @Override
  public void changeListRenamed(@NotNull final ChangeList changeList, @NotNull final ChangeNode[] changeNodes) {
    myChangeNodeListener.onChanges