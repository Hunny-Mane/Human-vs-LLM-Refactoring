// Copyright 2000-2022 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.plugins.github.pullrequest.ui.toolwindow

import com.intellij.openapi.project.Project
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.panels.VerticalLayout
import com.intellij.ui.dsl.builder.panel
import com.intellij.util.ui.JBUI
import org.jetbrains.plugins.github.pullrequest.ui.GHPRDiffViewer
import org.jetbrains.plugins.github.pullrequest.ui.GHPRToolWindow
import java.awt.BorderLayout
import javax.swing.JComponent
import javax.swing.JPanel

internal class GHPRDiffViewerPanel(project: Project) : JPanel(VerticalLayout(0, 0)) {
  private val diffViewer = GHPRDiffViewer(project)

  init {
    layout = BorderLayout()
    add(JBScrollPane(diffViewer), BorderLayout.CENTER)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff) {
    diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty, scrollPaneBorderInsets3: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty, scrollPaneBorderInsets3: JBUI.Borders.Empty,
               scrollPaneBorderInsets4: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty, scrollPaneBorderInsets3: JBUI.Borders.Empty,
               scrollPaneBorderInsets4: JBUI.Borders.Empty, scrollPaneBorderInsets5: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty, scrollPaneBorderInsets3: JBUI.Borders.Empty,
               scrollPaneBorderInsets4: JBUI.Borders.Empty, scrollPaneBorderInsets5: JBUI.Borders.Empty,
               scrollPaneBorderInsets6: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty, scrollPaneBorderInsets3: JBUI.Borders.Empty,
               scrollPaneBorderInsets4: JBUI.Borders.Empty, scrollPaneBorderInsets5: JBUI.Borders.Empty,
               scrollPaneBorderInsets6: JBUI.Borders.Empty, scrollPaneBorderInsets7: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty, scrollPaneBorderInsets3: JBUI.Borders.Empty,
               scrollPaneBorderInsets4: JBUI.Borders.Empty, scrollPaneBorderInsets5: JBUI.Borders.Empty,
               scrollPaneBorderInsets6: JBUI.Borders.Empty, scrollPaneBorderInsets7: JBUI.Borders.Empty,
               scrollPaneBorderInsets8: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty, scrollPaneBorderInsets3: JBUI.Borders.Empty,
               scrollPaneBorderInsets4: JBUI.Borders.Empty, scrollPaneBorderInsets5: JBUI.Borders.Empty,
               scrollPaneBorderInsets6: JBUI.Borders.Empty, scrollPaneBorderInsets7: JBUI.Borders.Empty,
               scrollPaneBorderInsets8: JBUI.Borders.Empty, scrollPaneBorderInsets9: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty, scrollPaneBorderInsets3: JBUI.Borders.Empty,
               scrollPaneBorderInsets4: JBUI.Borders.Empty, scrollPaneBorderInsets5: JBUI.Borders.Empty,
               scrollPaneBorderInsets6: JBUI.Borders.Empty, scrollPaneBorderInsets7: JBUI.Borders.Empty,
               scrollPaneBorderInsets8: JBUI.Borders.Empty, scrollPaneBorderInsets9: JBUI.Borders.Empty,
               scrollPaneBorderInsets10: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty, scrollPaneBorderInsets3: JBUI.Borders.Empty,
               scrollPaneBorderInsets4: JBUI.Borders.Empty, scrollPaneBorderInsets5: JBUI.Borders.Empty,
               scrollPaneBorderInsets6: JBUI.Borders.Empty, scrollPaneBorderInsets7: JBUI.Borders.Empty,
               scrollPaneBorderInsets8: JBUI.Borders.Empty, scrollPaneBorderInsets9: JBUI.Borders.Empty,
               scrollPaneBorderInsets10: JBUI.Borders.Empty, scrollPaneBorderInsets11: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty, scrollPaneBorderInsets3: JBUI.Borders.Empty,
               scrollPaneBorderInsets4: JBUI.Borders.Empty, scrollPaneBorderInsets5: JBUI.Borders.Empty,
               scrollPaneBorderInsets6: JBUI.Borders.Empty, scrollPaneBorderInsets7: JBUI.Borders.Empty,
               scrollPaneBorderInsets8: JBUI.Borders.Empty, scrollPaneBorderInsets9: JBUI.Borders.Empty,
               scrollPaneBorderInsets10: JBUI.Borders.Empty, scrollPaneBorderInsets11: JBUI.Borders.Empty,
               scrollPaneBorderInsets12: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty, scrollPaneBorderInsets3: JBUI.Borders.Empty,
               scrollPaneBorderInsets4: JBUI.Borders.Empty, scrollPaneBorderInsets5: JBUI.Borders.Empty,
               scrollPaneBorderInsets6: JBUI.Borders.Empty, scrollPaneBorderInsets7: JBUI.Borders.Empty,
               scrollPaneBorderInsets8: JBUI.Borders.Empty, scrollPaneBorderInsets9: JBUI.Borders.Empty,
               scrollPaneBorderInsets10: JBUI.Borders.Empty, scrollPaneBorderInsets11: JBUI.Borders.Empty,
               scrollPaneBorderInsets12: JBUI.Borders.Empty, scrollPaneBorderInsets13: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty, scrollPaneBorderInsets3: JBUI.Borders.Empty,
               scrollPaneBorderInsets4: JBUI.Borders.Empty, scrollPaneBorderInsets5: JBUI.Borders.Empty,
               scrollPaneBorderInsets6: JBUI.Borders.Empty, scrollPaneBorderInsets7: JBUI.Borders.Empty,
               scrollPaneBorderInsets8: JBUI.Borders.Empty, scrollPaneBorderInsets9: JBUI.Borders.Empty,
               scrollPaneBorderInsets10: JBUI.Borders.Empty, scrollPaneBorderInsets11: JBUI.Borders.Empty,
               scrollPaneBorderInsets12: JBUI.Borders.Empty, scrollPaneBorderInsets13: JBUI.Borders.Empty,
               scrollPaneBorderInsets14: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty, scrollPaneBorderInsets3: JBUI.Borders.Empty,
               scrollPaneBorderInsets4: JBUI.Borders.Empty, scrollPaneBorderInsets5: JBUI.Borders.Empty,
               scrollPaneBorderInsets6: JBUI.Borders.Empty, scrollPaneBorderInsets7: JBUI.Borders.Empty,
               scrollPaneBorderInsets8: JBUI.Borders.Empty, scrollPaneBorderInsets9: JBUI.Borders.Empty,
               scrollPaneBorderInsets10: JBUI.Borders.Empty, scrollPaneBorderInsets11: JBUI.Borders.Empty,
               scrollPaneBorderInsets12: JBUI.Borders.Empty, scrollPaneBorderInsets13: JBUI.Borders.Empty,
               scrollPaneBorderInsets14: JBUI.Borders.Empty, scrollPaneBorderInsets15: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty, scrollPaneBorderInsets3: JBUI.Borders.Empty,
               scrollPaneBorderInsets4: JBUI.Borders.Empty, scrollPaneBorderInsets5: JBUI.Borders.Empty,
               scrollPaneBorderInsets6: JBUI.Borders.Empty, scrollPaneBorderInsets7: JBUI.Borders.Empty,
               scrollPaneBorderInsets8: JBUI.Borders.Empty, scrollPaneBorderInsets9: JBUI.Borders.Empty,
               scrollPaneBorderInsets10: JBUI.Borders.Empty, scrollPaneBorderInsets11: JBUI.Borders.Empty,
               scrollPaneBorderInsets12: JBUI.Borders.Empty, scrollPaneBorderInsets13: JBUI.Borders.Empty,
               scrollPaneBorderInsets14: JBUI.Borders.Empty, scrollPaneBorderInsets15: JBUI.Borders.Empty,
               scrollPaneBorderInsets16: JBUI.Borders.Empty) {
    this.diffViewer.setDiff(diff)
  }

  fun setDiff(diff: GHPRDiffViewer.Diff?, diffViewer: GHPRDiffViewer, project: Project, toolWindow: GHPRToolWindow,
               scrollPane: JBScrollPane, layout: VerticalLayout, border: JBUI.Borders.Empty,
               scrollPaneBorder: JBUI.Borders.Empty, scrollPaneBorderInsets: JBUI.Borders.Empty,
               scrollPaneBorderInsets2: JBUI.Borders.Empty, scrollPaneBorderInsets3: JBUI.Borders.Empty,
               scrollPaneBorderInsets4: JBUI.Borders.Empty, scrollPaneBorderInsets5: JBUI.Borders.Empty,
               scrollPaneBorderInsets6: JBUI.Borders.Empty, scrollPaneBorderInsets7: JBUI.Borders.Empty,
               scrollPaneBorderInsets8: JBUI.Borders.Empty, scrollPaneBorderInsets9: JBUI.Borders.Empty,
               scrollPaneBorderInsets10: JBUI.Borders.Empty, scrollPaneBorderInsets11: JBUI.Borders.Empty,
               scrollPaneBorderInsets12: JBUI.Borders.Empty, scrollPaneBorderInsets13: JBUI.Borders.Empty,
               scrollPaneBorderInsets14: JBUI.Borders.Empty, scrollPaneBorderInsets15: JBUI.Borders.Empty,
               scrollPaneBorderInsets16: JBUI.Borders.Empty, scrollPaneBorderInsets17: JBUI.Borders