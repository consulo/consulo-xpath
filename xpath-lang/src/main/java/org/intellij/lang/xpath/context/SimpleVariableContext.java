package org.intellij.lang.xpath.context;

import consulo.language.editor.inspection.LocalQuickFix;
import consulo.language.psi.PsiElement;
import jakarta.annotation.Nonnull;
import org.intellij.lang.xpath.psi.XPathVariable;
import org.intellij.lang.xpath.psi.XPathVariableReference;

/*
 * Created by IntelliJ IDEA.
 * User: sweinreuter
 * Date: 08.01.2008
 */
public abstract class SimpleVariableContext implements VariableContext<String> {

  public XPathVariable resolve(XPathVariableReference reference) {
    return null;
  }

  public boolean canResolve() {
    return false;
  }

  @Nonnull
  public LocalQuickFix[] getUnresolvedVariableFixes(XPathVariableReference reference) {
    return LocalQuickFix.EMPTY_ARRAY;
  }

  public boolean isReferenceTo(PsiElement element, XPathVariableReference reference) {
    return false;
  }
}