// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.vcs.changes.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.vcs.VcsBundle;
import com.intellij.openapi.vcs.changes.Change;
import com.intellij.openapi.vcs.changes.ChangeList;
import com.intellij.openapi.vcs.changes.ChangeListManager;
import com.intellij.openapi.vcs.changes.ui.table.ChangeListTable;
import com.intellij.openapi.vcs.changes.ui.table.ChangeListTable.ChangeListTableModel;
import com.intellij.openapi.vcs.changes.ui.table.ChangeListTable.ChangeListTableListener;
import com.intellij.openapi.vcs.changes.ui.table.ChangeListTable.ChangeListTableSelectionListener;
import com.intellij.ui.components.JBScrollPane;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public final class ChangeListPanel {
  private final Project myProject;
  private final ChangeListTable myTable;

  public ChangeListPanel(@NotNull Project project) {
    myProject = project;
    myTable = new ChangeListTable(project);
    myTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    myTable.getSelectionModel().addListSelectionListener(new ChangeListTableSelectionListener(myTable));
  }

  public void setChangeListTableModel(@NotNull ChangeListTableModel model) {
    myTable.setModel(model);
  }

  public void setChangeListTableListener(@NotNull ChangeListTableListener listener) {
    myTable.addChangeListTableListener(listener);
  }

  public void setChangeListManager(@NotNull ChangeListManager manager) {
    myTable.setChangeListManager(manager);
  }

  public void setChangeList(@NotNull ChangeList changeList) {
    myTable.setChangeList(changeList);
  }

  public void setChangeLists(@NotNull List<ChangeList> changeLists) {
    myTable.setChangeLists(changeLists);
  }

  public void setChange(@NotNull Change change) {
    myTable.setChange(change);
  }

  public void setChanges(@NotNull List<Change> changes) {
    myTable.setChanges(changes);
  }

  public void setChangeListTableVisible(boolean visible) {
    myTable.setVisible(visible);
  }

  public void setChangeListTableSize(int width, int height) {
    myTable.setPreferredSize(new Dimension(width, height));
    myTable.setMaximumSize(new Dimension(width, height));
    myTable.setMinimumSize(new Dimension(width, height));
  }

  public void setChangeListTableSize(int width) {
    myTable.setPreferredSize(new Dimension(width, myTable.getPreferredSize().height));
    myTable.setMaximumSize(new Dimension(width, myTable.getPreferredSize().height));
    myTable.setMinimumSize(new Dimension(width, myTable.getPreferredSize().height));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, preferredHeight));
    myTable.setMinimumSize(new Dimension(width, preferredHeight));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, preferredHeight));
    myTable.setMinimumSize(new Dimension(width, minimumHeight));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumHeight));
    myTable.setMinimumSize(new Dimension(width, minimumHeight));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumHeight));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize, int preferredSize) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
    myTable.setSize(new Dimension(width, preferredSize));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize, int preferredSize, int minimumSize2) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
    myTable.setSize(new Dimension(width, preferredSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize2));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize, int preferredSize, int minimumSize2, int maximumSize2) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
    myTable.setSize(new Dimension(width, preferredSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize2));
    myTable.setMaximumSize(new Dimension(width, maximumSize2));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize, int preferredSize, int minimumSize2, int maximumSize2, int minimumSize3) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
    myTable.setSize(new Dimension(width, preferredSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize2));
    myTable.setMaximumSize(new Dimension(width, maximumSize2));
    myTable.setMinimumSize(new Dimension(width, minimumSize3));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize, int preferredSize, int minimumSize2, int maximumSize2, int minimumSize3, int maximumSize3) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
    myTable.setSize(new Dimension(width, preferredSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize2));
    myTable.setMaximumSize(new Dimension(width, maximumSize2));
    myTable.setMinimumSize(new Dimension(width, minimumSize3));
    myTable.setMaximumSize(new Dimension(width, maximumSize3));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize, int preferredSize, int minimumSize2, int maximumSize2, int minimumSize3, int maximumSize3, int minimumSize4) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
    myTable.setSize(new Dimension(width, preferredSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize2));
    myTable.setMaximumSize(new Dimension(width, maximumSize2));
    myTable.setMinimumSize(new Dimension(width, minimumSize3));
    myTable.setMaximumSize(new Dimension(width, maximumSize3));
    myTable.setMinimumSize(new Dimension(width, minimumSize4));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize, int preferredSize, int minimumSize2, int maximumSize2, int minimumSize3, int maximumSize3, int minimumSize4, int maximumSize4) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
    myTable.setSize(new Dimension(width, preferredSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize2));
    myTable.setMaximumSize(new Dimension(width, maximumSize2));
    myTable.setMinimumSize(new Dimension(width, minimumSize3));
    myTable.setMaximumSize(new Dimension(width, maximumSize3));
    myTable.setMinimumSize(new Dimension(width, minimumSize4));
    myTable.setMaximumSize(new Dimension(width, maximumSize4));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize, int preferredSize, int minimumSize2, int maximumSize2, int minimumSize3, int maximumSize3, int minimumSize4, int maximumSize4, int minimumSize5) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
    myTable.setSize(new Dimension(width, preferredSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize2));
    myTable.setMaximumSize(new Dimension(width, maximumSize2));
    myTable.setMinimumSize(new Dimension(width, minimumSize3));
    myTable.setMaximumSize(new Dimension(width, maximumSize3));
    myTable.setMinimumSize(new Dimension(width, minimumSize4));
    myTable.setMaximumSize(new Dimension(width, maximumSize4));
    myTable.setMinimumSize(new Dimension(width, minimumSize5));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize, int preferredSize, int minimumSize2, int maximumSize2, int minimumSize3, int maximumSize3, int minimumSize4, int maximumSize4, int minimumSize5, int maximumSize5) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
    myTable.setSize(new Dimension(width, preferredSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize2));
    myTable.setMaximumSize(new Dimension(width, maximumSize2));
    myTable.setMinimumSize(new Dimension(width, minimumSize3));
    myTable.setMaximumSize(new Dimension(width, maximumSize3));
    myTable.setMinimumSize(new Dimension(width, minimumSize4));
    myTable.setMaximumSize(new Dimension(width, maximumSize4));
    myTable.setMinimumSize(new Dimension(width, minimumSize5));
    myTable.setMaximumSize(new Dimension(width, maximumSize5));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize, int preferredSize, int minimumSize2, int maximumSize2, int minimumSize3, int maximumSize3, int minimumSize4, int maximumSize4, int minimumSize5, int maximumSize5, int minimumSize6) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
    myTable.setSize(new Dimension(width, preferredSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize2));
    myTable.setMaximumSize(new Dimension(width, maximumSize2));
    myTable.setMinimumSize(new Dimension(width, minimumSize3));
    myTable.setMaximumSize(new Dimension(width, maximumSize3));
    myTable.setMinimumSize(new Dimension(width, minimumSize4));
    myTable.setMaximumSize(new Dimension(width, maximumSize4));
    myTable.setMinimumSize(new Dimension(width, minimumSize5));
    myTable.setMaximumSize(new Dimension(width, maximumSize5));
    myTable.setMinimumSize(new Dimension(width, minimumSize6));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize, int preferredSize, int minimumSize2, int maximumSize2, int minimumSize3, int maximumSize3, int minimumSize4, int maximumSize4, int minimumSize5, int maximumSize5, int minimumSize6, int maximumSize6) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
    myTable.setSize(new Dimension(width, preferredSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize2));
    myTable.setMaximumSize(new Dimension(width, maximumSize2));
    myTable.setMinimumSize(new Dimension(width, minimumSize3));
    myTable.setMaximumSize(new Dimension(width, maximumSize3));
    myTable.setMinimumSize(new Dimension(width, minimumSize4));
    myTable.setMaximumSize(new Dimension(width, maximumSize4));
    myTable.setMinimumSize(new Dimension(width, minimumSize5));
    myTable.setMaximumSize(new Dimension(width, maximumSize5));
    myTable.setMinimumSize(new Dimension(width, minimumSize6));
    myTable.setMaximumSize(new Dimension(width, maximumSize6));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize, int preferredSize, int minimumSize2, int maximumSize2, int minimumSize3, int maximumSize3, int minimumSize4, int maximumSize4, int minimumSize5, int maximumSize5, int minimumSize6, int maximumSize6, int minimumSize7) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
    myTable.setSize(new Dimension(width, preferredSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize2));
    myTable.setMaximumSize(new Dimension(width, maximumSize2));
    myTable.setMinimumSize(new Dimension(width, minimumSize3));
    myTable.setMaximumSize(new Dimension(width, maximumSize3));
    myTable.setMinimumSize(new Dimension(width, minimumSize4));
    myTable.setMaximumSize(new Dimension(width, maximumSize4));
    myTable.setMinimumSize(new Dimension(width, minimumSize5));
    myTable.setMaximumSize(new Dimension(width, maximumSize5));
    myTable.setMinimumSize(new Dimension(width, minimumSize6));
    myTable.setMaximumSize(new Dimension(width, maximumSize6));
    myTable.setMinimumSize(new Dimension(width, minimumSize7));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize, int preferredSize, int minimumSize2, int maximumSize2, int minimumSize3, int maximumSize3, int minimumSize4, int maximumSize4, int minimumSize5, int maximumSize5, int minimumSize6, int maximumSize6, int minimumSize7, int maximumSize7) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
    myTable.setSize(new Dimension(width, preferredSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize2));
    myTable.setMaximumSize(new Dimension(width, maximumSize2));
    myTable.setMinimumSize(new Dimension(width, minimumSize3));
    myTable.setMaximumSize(new Dimension(width, maximumSize3));
    myTable.setMinimumSize(new Dimension(width, minimumSize4));
    myTable.setMaximumSize(new Dimension(width, maximumSize4));
    myTable.setMinimumSize(new Dimension(width, minimumSize5));
    myTable.setMaximumSize(new Dimension(width, maximumSize5));
    myTable.setMinimumSize(new Dimension(width, minimumSize6));
    myTable.setMaximumSize(new Dimension(width, maximumSize6));
    myTable.setMinimumSize(new Dimension(width, minimumSize7));
    myTable.setMaximumSize(new Dimension(width, maximumSize7));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize, int preferredSize, int minimumSize2, int maximumSize2, int minimumSize3, int maximumSize3, int minimumSize4, int maximumSize4, int minimumSize5, int maximumSize5, int minimumSize6, int maximumSize6, int minimumSize7, int maximumSize7, int minimumSize8) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
    myTable.setSize(new Dimension(width, preferredSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize2));
    myTable.setMaximumSize(new Dimension(width, maximumSize2));
    myTable.setMinimumSize(new Dimension(width, minimumSize3));
    myTable.setMaximumSize(new Dimension(width, maximumSize3));
    myTable.setMinimumSize(new Dimension(width, minimumSize4));
    myTable.setMaximumSize(new Dimension(width, maximumSize4));
    myTable.setMinimumSize(new Dimension(width, minimumSize5));
    myTable.setMaximumSize(new Dimension(width, maximumSize5));
    myTable.setMinimumSize(new Dimension(width, minimumSize6));
    myTable.setMaximumSize(new Dimension(width, maximumSize6));
    myTable.setMinimumSize(new Dimension(width, minimumSize7));
    myTable.setMaximumSize(new Dimension(width, maximumSize7));
    myTable.setMinimumSize(new Dimension(width, minimumSize8));
  }

  public void setChangeListTableSize(int width, int height, int preferredHeight, int minimumHeight, int maximumHeight, int minimumSize, int maximumSize, int preferredSize, int minimumSize2, int maximumSize2, int minimumSize3, int maximumSize3, int minimumSize4, int maximumSize4, int minimumSize5, int maximumSize5, int minimumSize6, int maximumSize6, int minimumSize7, int maximumSize7, int minimumSize8, int maximumSize8) {
    myTable.setPreferredSize(new Dimension(width, preferredHeight));
    myTable.setMaximumSize(new Dimension(width, maximumSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize));
    myTable.setSize(new Dimension(width, preferredSize));
    myTable.setMinimumSize(new Dimension(width, minimumSize2));
    myTable