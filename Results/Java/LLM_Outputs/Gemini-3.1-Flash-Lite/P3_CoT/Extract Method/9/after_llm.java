@Override
    public String generateBriefReport(@NotNull Editor editor,
                                      @NotNull PsiFile psiFile,
                                      int lineNumber,
                                      int startOffset,
                                      int endOffset,
                                      @Nullable LineData lineData) {

        if (lineData == null) {
            return CoverageBundle.message("hits.title", 0);
        }
        try {
            for (JavaCoverageEngineExtension extension : JavaCoverageEngineExtension.EP_NAME.getExtensionList()) {
                String report = extension.generateBriefReport(editor, psiFile, lineNumber, startOffset, endOffset, lineData);
                if (report != null) return report;
            }

            return buildDetailedReport(psiFile, startOffset, endOffset, lineData);
        }
        catch (Exception e) {
            LOG.error(e);
            return CoverageBundle.message("hits.title", lineData.getHits());
        }
    }

    private String buildDetailedReport(PsiFile psiFile, int startOffset, int endOffset, LineData lineData) {
        TextRange range = TextRange.create(startOffset, endOffset);
        List<SwitchCoverageExpression> switches = JavaCoveragePsiUtilsKt.getSwitches(psiFile, range);
        List<ConditionCoverageExpression> conditions = JavaCoveragePsiUtilsKt.getConditions(psiFile, range);

        StringBuilder buf = new StringBuilder();
        String defaultResult = CoverageBundle.message("hits.title", lineData.getHits());
        buf.append(defaultResult).append("\n");
        
        int hits = processJumpData(buf, lineData, conditions);
        hits += processSwitchData(buf, lineData, switches);

        if (lineData.getHits() > hits && hits > 0) {
            buf.append(JavaCoverageBundle.message("report.unknown.outcome", lineData.getHits() - hits));
        }
        return buf.toString();
    }

    private int processJumpData(StringBuilder buf, LineData lineData, List<ConditionCoverageExpression> conditions) {
        int hits = 0;
        if (lineData.getJumps() != null) {
            int idx = 0;
            for (JumpData jumpData : lineData.getJumps()) {
                if (idx >= conditions.size()) break;
                addJumpDataInfo(buf, jumpData, conditions.get(idx++));
                hits += jumpData.getTrueHits() + jumpData.getFalseHits();
            }
        }
        return hits;
    }

    private int processSwitchData(StringBuilder buf, LineData lineData, List<SwitchCoverageExpression> switches) {
        int hits = 0;
        if (lineData.getSwitches() != null) {
            int idx = 0;
            for (SwitchData switchData : lineData.getSwitches()) {
                if (idx >= switches.size()) break;
                addSwitchDataInfo(buf, switchData, switches.get(idx++), lineData.getStatus());
                hits += IntStream.of(switchData.getHits()).sum() + switchData.getDefaultHits();
            }
        }
        return hits;
    }

    @Override
    public boolean recompileProjectAndRerunAction(@NotNull Module module, @NotNull final CoverageSuitesBundle suite,
                                                  @NotNull final Runnable chooseSuiteAction) {
        if (suite.isModuleChecked(module)) return false;
        
        Module targetModule = resolveTargetModule(module);
        final CoverageDataManager dataManager = CoverageDataManager.getInstance(targetModule.getProject());
        final boolean includeTests = suite.isTrackTestFolders();
        final VirtualFile[] roots = JavaCoverageClassesEnumerator.getRoots(dataManager, targetModule, includeTests);
        
        if (isRootsValid(roots, includeTests)) return false;

        showRecompileNotification(targetModule.getProject(), suite);
        return false;
    }

    private Module resolveTargetModule(Module module) {
        for (final JavaCoverageEngineExtension extension : JavaCoverageEngineExtension.EP_NAME.getExtensionList()) {
            Module moduleCandidate = extension.getModuleWithOutput(module);
            if (moduleCandidate != null) return moduleCandidate;
        }
        return module;
    }

    private boolean isRootsValid(VirtualFile[] roots, boolean includeTests) {
        return roots.length >= (includeTests ? 2 : 1) && ContainerUtil.all(roots, (root) -> root != null && root.exists());
    }

    private void showRecompileNotification(Project project, CoverageSuitesBundle suite) {
        final Notification notification = new Notification("Coverage",
                JavaCoverageBundle.message("project.is.out.of.date"),
                JavaCoverageBundle.message("project.class.files.are.out.of.date"),
                NotificationType.INFORMATION);
        notification.addAction(NotificationAction.createSimpleExpiring(JavaCoverageBundle.message("coverage.recompile"), () -> {
            ProjectTaskManagerImpl.putBuildOriginator(project, this.getClass());
            ProjectTaskManager.getInstance(project).buildAllModules().onSuccess(result -> 
                ApplicationManager.getApplication().invokeLater(() -> CoverageDataManager.getInstance(project).chooseSuitesBundle(suite), project.getDisposed())
            );
        }));
        notification.notify(project);
    }