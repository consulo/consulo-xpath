/*
 * Copyright 2000-2011 JetBrains s.r.o.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.intellij.lang.xpath.validation;

import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.access.RequiredWriteAction;
import consulo.language.editor.inspection.FileModifier;
import consulo.language.editor.inspection.LocalQuickFix;
import consulo.language.editor.inspection.ProblemDescriptor;
import consulo.language.psi.PsiFile;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.intellij.lang.xpath.psi.XPathExpression;
import org.intellij.lang.xpath.psi.impl.XPathChangeUtil;

class ExpressionReplacementFix implements LocalQuickFix {
    private final String myReplacement;
    private final String myDisplay;
    private final XPathExpression myExpr;

    public ExpressionReplacementFix(String replacement, XPathExpression expr) {
        this(replacement, replacement, expr);
    }

    public ExpressionReplacementFix(String replacement, String display, XPathExpression expression) {
        myReplacement = replacement;
        myDisplay = display;
        myExpr = expression;
    }

    @Nonnull
    @Override
    public LocalizeValue getName() {
        return LocalizeValue.localizeTODO("Replace with '" + myDisplay + "'");
    }

    @Override
    @RequiredReadAction
    public boolean isAvailable(ProblemDescriptor descriptor) {
        return myExpr.isValid();
    }

    @Override
    @RequiredWriteAction
    public void applyFix(Project project, ProblemDescriptor descriptor) {
        myExpr.replace(XPathChangeUtil.createExpression(myExpr, myReplacement));
    }

    @Override
    public boolean startInWriteAction() {
        return true;
    }

    @Nullable
    @Override
    public FileModifier getFileModifierForPreview(@Nonnull PsiFile target) {
        return new ExpressionReplacementFix(myReplacement, myDisplay, PsiTreeUtil.findSameElementInCopy(myExpr, target));
    }
}