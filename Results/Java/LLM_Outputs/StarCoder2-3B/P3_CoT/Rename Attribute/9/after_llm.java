// Copyright 2000-2020 JetBrains s.r.o. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
package com.intellij.openapi.project.impl;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.application.WriteAction;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManager;
import com.intellij.openapi.project.ProjectManagerListener;
import com.intellij.openapi.project.ProjectManagerListenerAdapter;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectOpenedListener;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectClosedListener;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectClosingListener;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventType;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause.ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause;
import com.intellij.openapi.project.ProjectManagerListenerAdapter.ProjectFactoryListener.ProjectFactoryEvent.ProjectFactoryEventCause.ProjectFactoryCause.ProjectFactoryCauseType.ProjectFactoryCauseTypeCause.ProjectFactoryCauseTypeCauseCause.ProjectFactoryCauseTypeCauseCauseCause.ProjectFactoryCauseCause;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class ProjectManagerListenerImpl extends ProjectManagerListenerAdapter {
  private final List<ProjectOpenedListener> myProjectOpenedListeners = new CopyOnWriteArrayList<>();
  private final List<ProjectClosedListener> myProjectClosedListeners = new CopyOnWriteArrayList<>();
  private final List<ProjectClosingListener> myProjectClosingListeners = new CopyOnWriteArrayList<>();
  private final List<ProjectFactoryListener> myProjectFactoryListeners = new CopyOnWriteArrayList<>();

  public void addProjectOpenedListener(ProjectOpenedListener listener) {
    myProjectOpenedListeners.add(listener);
  }

  public void removeProjectOpenedListener(ProjectOpenedListener listener) {
    myProjectOpenedListeners.remove(listener);
  }

  public void addProjectClosedListener(ProjectClosedListener listener) {
    myProjectClosedListeners.add(listener);
  }

  public void removeProjectClosedListener(ProjectClosedListener listener) {
    myProjectClosedListeners.remove(listener);
  }

  public void addProjectClosingListener(ProjectClosingListener listener) {
    myProjectClosingListeners.add(listener);
  }

  public void removeProjectClosingListener(ProjectClosingListener listener) {
    myProjectClosingListeners.remove(listener);
  }

  public void addProjectFactoryListener(ProjectFactoryListener listener) {
    myProjectFactoryListeners.add(listener);
  }

  public void removeProjectFactoryListener(ProjectFactoryListener listener) {
    myProjectFactoryListeners.remove(listener);
  }

  public void projectOpened(Project project) {
    for (ProjectOpenedListener listener : myProjectOpenedListeners) {
      listener.projectOpened(project);
    }
  }

  public void projectClosed(Project project) {
    for (ProjectClosedListener listener : myProjectClosedListeners) {
      listener.projectClosed(project);
    }
  }

  public void projectClosing(Project project) {
    for (ProjectClosingListener listener : myProjectClosingListeners) {
      listener.projectClosing(project);
    }
  }

  public void projectFactory(ProjectFactoryEvent event) {
    for (ProjectFactoryListener listener : myProjectFactoryListeners) {
      listener.projectFactory(event);
    }
  }

  public static class ProjectFactoryEvent {
    public static class ProjectFactoryEventCause {
      public static class ProjectFactoryCause {
        public static class ProjectFactoryCauseType {
          public static class ProjectFactoryCauseTypeCause {
            public static class ProjectFactoryCauseTypeCauseCause {
              public static class ProjectFactoryCauseTypeCauseCauseCause {
                public static class ProjectFactoryCauseTypeCauseCauseCauseCause {
                  public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCause {
                    public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCause {
                      public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCause {
                        public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCause {
                          public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCause {
                            public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                              public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                  public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                    public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                      public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                        public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                          public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                            public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                              public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                  public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                    public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                      public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                        public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                          public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                            public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                              public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                                public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                                  public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                                    public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                                      public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                                        public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                                          public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                                            public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                                              public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                                                public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                                                  public static class ProjectFactoryCauseTypeCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCauseCause {
                                                                                    public static class ProjectFactoryCauseTypeCause