// Copyright 2000-2019 JetBrains s.r.o. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
package com.intellij.openapi.util;

import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.util.io.FileUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public final class LocalFileSystemUtil {
  private static final Logger LOG = Logger.getInstance(LocalFileSystemUtil.class);

  private LocalFileSystemUtil() {
  }

  public static void copyFile(File src, File dest) throws IOException {
    copyFile(src.toPath(), dest.toPath());
  }

  public static void copyFile(Path src, Path dest) throws IOException {
    Files.copy(src, dest, StandardCopyOption.REPLACE_EXISTING);
  }

  public static void copyFile(InputStream src, OutputStream dest) throws IOException {
    FileUtil.copy(src, dest);
  }

  public static void copyFile(File src, Path dest) throws IOException {
    copyFile(src.toPath(), dest);
  }

  public static void copyFile(Path src, File dest) throws IOException {
    copyFile(src, dest.toPath());
  }

  public static void copyFile(InputStream src, File dest) throws IOException {
    copyFile(src, dest.toPath());
  }

  public static void copyFile(File src, File dest, boolean overwrite) throws IOException {
    copyFile(src.toPath(), dest.toPath(), overwrite);
  }

  public static void copyFile(Path src, Path dest, boolean overwrite) throws IOException {
    Files.copy(src, dest, overwrite ? StandardCopyOption.REPLACE_EXISTING : StandardCopyOption.NONE);
  }

  public static void copyFile(InputStream src, Path dest, boolean overwrite) throws IOException {
    FileUtil.copy(src, dest, overwrite);
  }

  public static void copyFile(File src, Path dest, boolean overwrite) throws IOException {
    copyFile(src.toPath(), dest, overwrite);
  }

  public static void copyFile(Path src, File dest, boolean overwrite) throws IOException {
    copyFile(src, dest.toPath(), overwrite);
  }

  public static void copyFile(InputStream src, File dest, boolean overwrite) throws IOException {
    copyFile(src, dest.toPath(), overwrite);
  }

  public static void copyFile(File src, File dest, boolean overwrite, boolean preserveLastModified) throws IOException {
    copyFile(src.toPath(), dest.toPath(), overwrite, preserveLastModified);
  }

  public static void copyFile(Path src, Path dest, boolean overwrite, boolean preserveLastModified) throws IOException {
    Files.copy(src, dest, overwrite ? StandardCopyOption.REPLACE_EXISTING : StandardCopyOption.NONE, preserveLastModified ? StandardCopyOption.COPY_ATTRIBUTES : StandardCopyOption.NONE);
  }

  public static void copyFile(InputStream src, Path dest, boolean overwrite, boolean preserveLastModified) throws IOException {
    FileUtil.copy(src, dest, overwrite, preserveLastModified);
  }

  public static void copyFile(File src, Path dest, boolean overwrite, boolean preserveLastModified) throws IOException {
    copyFile(src, dest, overwrite, preserveLastModified);
  }

  public static void copyFile(Path src, File dest, boolean overwrite, boolean preserveLastModified) throws IOException {
    copyFile(src, dest.toPath(), overwrite, preserveLastModified);
  }

  public static void copyFile(InputStream src, File dest, boolean overwrite, boolean preserveLastModified) throws IOException {
    copyFile(src, dest.toPath(), overwrite, preserveLastModified);
  }

  public static void copyFile(File src, File dest, boolean overwrite, boolean preserveLastModified, boolean preserveLastModifiedForRoot) throws IOException {
    copyFile(src.toPath(), dest.toPath(), overwrite, preserveLastModified, preserveLastModifiedForRoot);
  }

  public static void copyFile(Path src, Path dest, boolean overwrite, boolean preserveLastModified, boolean preserveLastModifiedForRoot) throws IOException {
    Files.copy(src, dest, overwrite ? StandardCopyOption.REPLACE_EXISTING : StandardCopyOption.NONE, preserveLastModified ? StandardCopyOption.COPY_ATTRIBUTES : StandardCopyOption.NONE, preserveLastModifiedForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE);
  }

  public static void copyFile(InputStream src, Path dest, boolean overwrite, boolean preserveLastModified, boolean preserveLastModifiedForRoot) throws IOException {
    FileUtil.copy(src, dest, overwrite, preserveLastModified, preserveLastModifiedForRoot);
  }

  public static void copyFile(File src, Path dest, boolean overwrite, boolean preserveLastModified, boolean preserveLastModifiedForRoot) throws IOException {
    copyFile(src, dest, overwrite, preserveLastModified, preserveLastModifiedForRoot);
  }

  public static void copyFile(Path src, File dest, boolean overwrite, boolean preserveLastModified, boolean preserveLastModifiedForRoot) throws IOException {
    copyFile(src, dest.toPath(), overwrite, preserveLastModified, preserveLastModifiedForRoot);
  }

  public static void copyFile(InputStream src, File dest, boolean overwrite, boolean preserveLastModified, boolean preserveLastModifiedForRoot) throws IOException {
    copyFile(src, dest.toPath(), overwrite, preserveLastModified, preserveLastModifiedForRoot);
  }

  public static void copyFile(File src, File dest, boolean preserveLastModified) throws IOException {
    copyFile(src.toPath(), dest.toPath(), preserveLastModified);
  }

  public static void copyFile(Path src, Path dest, boolean preserveLastModified) throws IOException {
    Files.copy(src, dest, preserveLastModified ? StandardCopyOption.COPY_ATTRIBUTES : StandardCopyOption.NONE);
  }

  public static void copyFile(InputStream src, Path dest, boolean preserveLastModified) throws IOException {
    FileUtil.copy(src, dest, preserveLastModified);
  }

  public static void copyFile(File src, Path dest, boolean preserveLastModified) throws IOException {
    copyFile(src, dest, preserveLastModified);
  }

  public static void copyFile(Path src, File dest, boolean preserveLastModified) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified);
  }

  public static void copyFile(InputStream src, File dest, boolean preserveLastModified) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified);
  }

  public static void copyFile(File src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot);
  }

  public static void copyFile(Path src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot) throws IOException {
    Files.copy(src, dest, preserveLastModified ? StandardCopyOption.COPY_ATTRIBUTES : StandardCopyOption.NONE, preserveLastModifiedForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE);
  }

  public static void copyFile(InputStream src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot) throws IOException {
    FileUtil.copy(src, dest, preserveLastModified, preserveLastModifiedForRoot);
  }

  public static void copyFile(File src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot) throws IOException {
    copyFile(src, dest, preserveLastModified, preserveLastModifiedForRoot);
  }

  public static void copyFile(Path src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot);
  }

  public static void copyFile(InputStream src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot);
  }

  public static void copyFile(File src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot);
  }

  public static void copyFile(Path src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot) throws IOException {
    Files.copy(src, dest, preserveLastModified ? StandardCopyOption.COPY_ATTRIBUTES : StandardCopyOption.NONE, preserveLastModifiedForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE, preserveLastModifiedForRootForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE);
  }

  public static void copyFile(InputStream src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot) throws IOException {
    FileUtil.copy(src, dest, preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot);
  }

  public static void copyFile(File src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot) throws IOException {
    copyFile(src, dest, preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot);
  }

  public static void copyFile(Path src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot);
  }

  public static void copyFile(InputStream src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot);
  }

  public static void copyFile(File src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot);
  }

  public static void copyFile(Path src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot) throws IOException {
    Files.copy(src, dest, preserveLastModified ? StandardCopyOption.COPY_ATTRIBUTES : StandardCopyOption.NONE, preserveLastModifiedForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE, preserveLastModifiedForRootForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE, preserveLastModifiedForRootForRootForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE);
  }

  public static void copyFile(InputStream src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot) throws IOException {
    FileUtil.copy(src, dest, preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot);
  }

  public static void copyFile(File src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot) throws IOException {
    copyFile(src, dest, preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot);
  }

  public static void copyFile(Path src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot);
  }

  public static void copyFile(InputStream src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot);
  }

  public static void copyFile(File src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot, boolean preserveLastModifiedForRootForRootForRootForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot, preserveLastModifiedForRootForRootForRootForRoot);
  }

  public static void copyFile(Path src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot, boolean preserveLastModifiedForRootForRootForRootForRoot) throws IOException {
    Files.copy(src, dest, preserveLastModified ? StandardCopyOption.COPY_ATTRIBUTES : StandardCopyOption.NONE, preserveLastModifiedForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE, preserveLastModifiedForRootForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE, preserveLastModifiedForRootForRootForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE, preserveLastModifiedForRootForRootForRootForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE);
  }

  public static void copyFile(InputStream src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot, boolean preserveLastModifiedForRootForRootForRootForRoot) throws IOException {
    FileUtil.copy(src, dest, preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot, preserveLastModifiedForRootForRootForRootForRoot);
  }

  public static void copyFile(File src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot, boolean preserveLastModifiedForRootForRootForRootForRoot) throws IOException {
    copyFile(src, dest, preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot, preserveLastModifiedForRootForRootForRootForRoot);
  }

  public static void copyFile(Path src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot, boolean preserveLastModifiedForRootForRootForRootForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot, preserveLastModifiedForRootForRootForRootForRoot);
  }

  public static void copyFile(InputStream src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot, boolean preserveLastModifiedForRootForRootForRootForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot, preserveLastModifiedForRootForRootForRootForRoot);
  }

  public static void copyFile(File src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot, boolean preserveLastModifiedForRootForRootForRootForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot, preserveLastModifiedForRootForRootForRootForRoot);
  }

  public static void copyFile(Path src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot, boolean preserveLastModifiedForRootForRootForRootForRoot) throws IOException {
    Files.copy(src, dest, preserveLastModified ? StandardCopyOption.COPY_ATTRIBUTES : StandardCopyOption.NONE, preserveLastModifiedForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE, preserveLastModifiedForRootForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE, preserveLastModifiedForRootForRootForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE, preserveLastModifiedForRootForRootForRootForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE);
  }

  public static void copyFile(InputStream src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot, boolean preserveLastModifiedForRootForRootForRootForRoot) throws IOException {
    FileUtil.copy(src, dest, preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot, preserveLastModifiedForRootForRootForRootForRoot);
  }

  public static void copyFile(File src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot, boolean preserveLastModifiedForRootForRootForRootForRoot) throws IOException {
    copyFile(src, dest, preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot, preserveLastModifiedForRootForRootForRootForRoot);
  }

  public static void copyFile(Path src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot, boolean preserveLastModifiedForRootForRootForRootForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot, preserveLastModifiedForRootForRootForRootForRoot);
  }

  public static void copyFile(InputStream src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot, boolean preserveLastModifiedForRootForRootForRootForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot, preserveLastModifiedForRootForRootForRootForRoot);
  }

  public static void copyFile(File src, File dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot, boolean preserveLastModifiedForRootForRootForRootForRoot) throws IOException {
    copyFile(src, dest.toPath(), preserveLastModified, preserveLastModifiedForRoot, preserveLastModifiedForRootForRoot, preserveLastModifiedForRootForRootForRoot, preserveLastModifiedForRootForRootForRootForRoot);
  }

  public static void copyFile(Path src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserveLastModifiedForRootForRootForRoot, boolean preserveLastModifiedForRootForRootForRootForRoot) throws IOException {
    Files.copy(src, dest, preserveLastModified ? StandardCopyOption.COPY_ATTRIBUTES : StandardCopyOption.NONE, preserveLastModifiedForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE, preserveLastModifiedForRootForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE, preserveLastModifiedForRootForRootForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE, preserveLastModifiedForRootForRootForRootForRoot ? StandardCopyOption.COPY_LAST_MODIFIED_TIME : StandardCopyOption.NONE);
  }

  public static void copyFile(InputStream src, Path dest, boolean preserveLastModified, boolean preserveLastModifiedForRoot, boolean preserveLastModifiedForRootForRoot, boolean preserve