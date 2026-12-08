// Copyright 2000-2020 JetBrains s.r.o. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
package com.intellij.openapi.vcs.changes.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.vcs.changes.Change;
import com.intellij.openapi.vcs.changes.ChangeList;
import com.intellij.openapi.vcs.changes.ChangeListManager;
import com.intellij.openapi.vcs.changes.ChangeListManagerImpl;
import com.intellij.openapi.vcs.changes.ui.table.ChangeListTable;
import com.intellij.openapi.vcs.changes.ui.table.ChangeListTableListener;
import com.intellij.openapi.vcs.changes.ui.table.ChangeListTableModel;
import com.intellij.ui.components.JBScrollPane;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ChangeListPanel extends JPanel {
  private final ChangeListTable myTable;
  private final ChangeListTableModel myModel;
  private final ChangeListManager myManager;
  private final Project myProject;
  private final ChangeListTableListener myListener;

  public ChangeListPanel(@NotNull Project project) {
    myProject = project;
    myManager = ChangeListManagerImpl.getInstance(project);
    myModel = new ChangeListTableModel(myManager);
    myTable = new ChangeListTable(myModel);
    myListener = new ChangeListTableListener(myManager, myTable);
    myTable.addTableListener(myListener);
    setLayout(new BorderLayout());
    add(new JBScrollPane(myTable), BorderLayout.CENTER);
  }

  @Nullable
  public ChangeList getSelectedChangeList() {
    return myTable.getSelectedChangeList();
  }

  public void selectChangeList(@NotNull ChangeList changeList) {
    myTable.selectChangeList(changeList);
  }

  public void selectChangeLists(@NotNull List<? extends Change> changes) {
    myTable.selectChangeLists(changes);
  }

  public void refresh() {
    myTable.refresh();
  }

  public void dispose() {
    myTable.removeTableListener(myListener);
  }
}
// Copyright 2000-2019 JetBrains s.r.o. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
package com.intellij.openapi.diff.impl.patch;

import com.intellij.diff.tools.util.DiffUtil;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileException;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParseException;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParser;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserException;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserFactory;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserFactoryException;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserFactoryImpl;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImpl;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactory;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryException;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImpl;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException2;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException3;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException4;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException5;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException6;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException7;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException8;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException9;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException10;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException11;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException12;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException13;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException14;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException15;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException16;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException17;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException18;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException19;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException20;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException21;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException22;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException23;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException24;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException25;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException26;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException27;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException28;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException29;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException30;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException31;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException32;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException33;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException34;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException35;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException36;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException37;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException38;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException39;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException40;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException41;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException42;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException43;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException44;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException45;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException46;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException47;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException48;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException49;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException50;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException51;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException52;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException53;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException54;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException55;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException56;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException57;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException58;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException59;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException60;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException61;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException62;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException63;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException64;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException65;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException66;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException67;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException68;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException69;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException70;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException71;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException72;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException73;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException74;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException75;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException76;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException77;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException78;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException79;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException80;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException81;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException82;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException83;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException84;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException85;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException86;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException87;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException88;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException89;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException90;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException91;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException92;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException93;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException94;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException95;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException96;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException97;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException98;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException99;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException100;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException101;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException102;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException103;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException104;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException105;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException106;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException107;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException108;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException109;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException110;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException111;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException112;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException113;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException114;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException115;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException116;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException117;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException118;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException119;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException120;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException121;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException122;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException123;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException124;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException125;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException126;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException127;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException128;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException129;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException130;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException131;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException132;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException133;
import com.intellij.openapi.diff.impl.patch.PatchFile.PatchFileParserImplFactoryImplException134;
import com.