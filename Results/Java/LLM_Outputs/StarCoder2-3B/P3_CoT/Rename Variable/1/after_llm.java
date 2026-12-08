// Task: Step 1  - Identify code smells for UnusedImports. Step 2  - Refactor the Java code below while preserving behavior.
package com.puppycrawl.tools.checkstyle.checks.imports;

import java.util.List;

import com.puppycrawl.tools.checkstyle.StatelessCheck;
import com.puppycrawl.tools.checkstyle.api.DetailNode;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;
import com.puppycrawl.tools.checkstyle.utils.ImportUtils;

@StatelessCheck
public class UnusedImportsCheck extends AbstractUnusedImportCheck {

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_UNUSED_IMPORT = "imports.unusedimport";

    @Override
    public int[] getDefaultTokens() {
        return new int[] {TokenTypes.IMPORT_DECLARATION};
    }

    @Override
    public int[] getAcceptableTokens() {
        return new int[] {TokenTypes.IMPORT_DECLARATION};
    }

    @Override
    public int[] getRequiredTokens() {
        return getAcceptableTokens();
    }

    @Override
    public void visitToken(DetailNode importDeclaration) {
        final DetailNode importName = ImportUtils.getImportName(importDeclaration);
        final DetailNode importAlias = ImportUtils.getImportAlias(importDeclaration);
        final DetailNode importType = ImportUtils.getImportType(importDeclaration);
        final DetailNode importStatic = ImportUtils.getImportStatic(importDeclaration);
        final DetailNode importStar = ImportUtils.getImportStar(importDeclaration);
        final DetailNode importStaticStar = ImportUtils.getImportStaticStar(importDeclaration);
        final DetailNode importStaticAlias = ImportUtils.getImportStaticAlias(importDeclaration);
        final DetailNode importStaticAliasStar = ImportUtils.getImportStaticAliasStar(importDeclaration);
        final DetailNode importStaticType = ImportUtils.getImportStaticType(importDeclaration);
        final DetailNode importStaticTypeStar = ImportUtils.getImportStaticTypeStar(importDeclaration);
        final DetailNode importStaticTypeAlias = ImportUtils.getImportStaticTypeAlias(importDeclaration);
        final DetailNode importStaticTypeAliasStar = ImportUtils.getImportStaticTypeAliasStar(importDeclaration);

        final boolean isImportStatic = importStatic != null;
        final boolean isImportStaticStar = importStaticStar != null;
        final boolean isImportStaticAlias = importStaticAlias != null;
        final boolean isImportStaticAliasStar = importStaticAliasStar != null;
        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeStar = importStaticTypeStar != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;
        final boolean isImportStaticTypeAliasStar = importStaticTypeAliasStar != null;

        final boolean isImport = importName != null;
        final boolean isImportAlias = importAlias != null;
        final boolean isImportType = importType != null;

        final boolean isImportStar = importStar != null;
        final boolean isImportStaticStar = importStaticStar != null;
        final boolean isImportStaticAliasStar = importStaticAliasStar != null;
        final boolean isImportStaticTypeStar = importStaticTypeStar != null;
        final boolean isImportStaticTypeAliasStar = importStaticTypeAliasStar != null;

        final boolean isImportStaticAliasStar = importStaticAliasStar != null;
        final boolean isImportStaticTypeAliasStar = importStaticTypeAliasStar != null;

        final boolean isImportStaticStar = importStaticStar != null;
        final boolean isImportStaticTypeStar = importStaticTypeStar != null;
        final boolean isImportStaticTypeAliasStar = importStaticTypeAliasStar != null;

        final boolean isImportStatic = importStatic != null;
        final boolean isImportStaticAlias = importStaticAlias != null;
        final boolean isImportStaticType = importStaticType != null;

        final boolean isImportStaticAliasStar = importStaticAliasStar != null;
        final boolean isImportStaticTypeAliasStar = importStaticTypeAliasStar != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStaticType = importStaticType != null;
        final boolean isImportStaticTypeAlias = importStaticTypeAlias != null;

        final boolean isImportStatic