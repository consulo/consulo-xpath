/**
 * Copyright 2006 Sascha Weinreuter
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.intellij.plugins.xpathView.search;

import consulo.annotation.access.RequiredReadAction;
import consulo.content.ContentIterator;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiManager;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.language.psi.scope.PsiSearchScopeUtil;
import consulo.module.Module;
import consulo.module.ModuleManager;
import consulo.module.content.ModuleRootManager;
import consulo.module.content.ProjectRootManager;
import consulo.module.content.layer.OrderEnumerator;
import consulo.project.Project;
import consulo.util.xml.serializer.annotation.Attribute;
import consulo.util.xml.serializer.annotation.Tag;
import consulo.virtualFileSystem.LocalFileSystem;
import consulo.virtualFileSystem.VirtualFile;
import consulo.virtualFileSystem.util.VirtualFileUtil;
import consulo.virtualFileSystem.util.VirtualFileVisitor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.function.Predicate;

public final class SearchScope {
    public enum ScopeType {
        PROJECT,
        MODULE,
        DIRECTORY,
        CUSTOM
    }

    private ScopeType myScopeType;
    private String myModuleName;
    private String myPath;
    private boolean myRecursive;
    private String myScopeName;

    private consulo.content.scope.SearchScope myCustomScope;

    public SearchScope() {
        myScopeType = ScopeType.PROJECT;
        myRecursive = true;
    }

    public SearchScope(ScopeType scopeType, String directoryName, boolean recursive, String moduleName, String scopeName) {
        myScopeType = scopeType;
        myPath = directoryName;
        myRecursive = recursive;
        myModuleName = moduleName;
        myScopeName = scopeName;
    }

    void setCustomScope(consulo.content.scope.SearchScope customScope) {
        myCustomScope = customScope;
    }

    @NotNull
    public String getName() {
        return switch (getScopeType()) {
            case PROJECT -> "Project";
            case MODULE -> "Module '" + getModuleName() + "'";
            case DIRECTORY -> "Directory '" + getPath() + "'";
            case CUSTOM -> getScopeName();
        };
    }

    @NotNull
    @Attribute("type")
    public ScopeType getScopeType() {
        return myScopeType;
    }

    @SuppressWarnings("UnusedDeclaration")
    public void setScopeType(ScopeType scopeType) {
        myScopeType = scopeType;
    }

    @Tag
    public String getModuleName() {
        return myModuleName;
    }

    @SuppressWarnings("UnusedDeclaration")
    public void setModuleName(String moduleName) {
        myModuleName = moduleName;
    }

    @Nullable
    @Attribute("scope-name")
    public String getScopeName() {
        return myScopeName;
    }

    @SuppressWarnings("UnusedDeclaration")
    public void setScopeName(String scopeName) {
        myScopeName = scopeName;
    }

    @Nullable
    @Tag
    public String getPath() {
        return myPath;
    }

    public void setPath(String path) {
        myPath = path;
    }

    @Attribute
    public boolean isRecursive() {
        return myRecursive;
    }

    @SuppressWarnings("UnusedDeclaration")
    public void setRecursive(boolean recursive) {
        myRecursive = recursive;
    }

    public boolean isValid() {
        String dirName = getPath();
        String moduleName = getModuleName();

        return switch (getScopeType()) {
            case MODULE -> moduleName != null && !moduleName.isEmpty();
            case DIRECTORY -> dirName != null && !dirName.isEmpty() && findFile(dirName) != null;
            case CUSTOM -> myCustomScope != null;
            case PROJECT -> true;
        };
    }

    @RequiredReadAction
    void iterateContent(@NotNull Project project, @NotNull Predicate<? super VirtualFile> processor) {
        switch (getScopeType()) {
            case PROJECT:
                ProjectRootManager.getInstance(project).getFileIndex().iterateContent(new MyFileIterator(processor, file -> true));
                break;
            case MODULE:
                Module module = ModuleManager.getInstance(project).findModuleByName(getModuleName());
                assert module != null;
                ModuleRootManager.getInstance(module).getFileIndex().iterateContent(new MyFileIterator(processor, file -> true));
                break;
            case DIRECTORY:
                String dirName = getPath();
                assert dirName != null;

                VirtualFile virtualFile = findFile(dirName);
                if (virtualFile != null) {
                    iterateRecursively(virtualFile, processor, isRecursive());
                }
                break;
            case CUSTOM:
                assert myCustomScope != null;

                ContentIterator iterator;
                if (myCustomScope instanceof GlobalSearchScope searchScope) {
                    iterator = new MyFileIterator(processor, searchScope::contains);
                    if (searchScope.isSearchInLibraries()) {
                        OrderEnumerator enumerator = OrderEnumerator.orderEntries(project).withoutModuleSourceEntries().withoutDepModules();
                        Collection<VirtualFile> libraryFiles = new HashSet<>();
                        Collections.addAll(libraryFiles, enumerator.getClassesRoots());
                        Collections.addAll(libraryFiles, enumerator.getSourceRoots());
                        for (VirtualFile file : libraryFiles) {
                            iterateRecursively(file, iterator::processFile, true);
                        }
                    }
                }
                else {
                    PsiManager manager = PsiManager.getInstance(project);
                    iterator = new MyFileIterator(
                        processor,
                        vFile -> {
                            PsiFile element = manager.findFile(vFile);
                            return element != null && PsiSearchScopeUtil.isInScope(myCustomScope, element);
                        }
                    );
                }

                ProjectRootManager.getInstance(project).getFileIndex().iterateContent(iterator);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SearchScope scope = (SearchScope) o;
        return myRecursive == scope.myRecursive
            && Objects.equals(myCustomScope, scope.myCustomScope)
            && Objects.equals(myModuleName, scope.myModuleName)
            && Objects.equals(myPath, scope.myPath)
            && Objects.equals(myScopeName, scope.myScopeName)
            && myScopeType == scope.myScopeType;
    }

    @Override
    public int hashCode() {
        int result = myScopeType != null ? myScopeType.hashCode() : 0;
        result = 31 * result + (myModuleName != null ? myModuleName.hashCode() : 0);
        result = 31 * result + (myPath != null ? myPath.hashCode() : 0);
        result = 31 * result + (myRecursive ? 1 : 0);
        result = 31 * result + (myScopeName != null ? myScopeName.hashCode() : 0);
        result = 31 * result + (myCustomScope != null ? myCustomScope.hashCode() : 0);
        return result;
    }

    @Nullable
    private static VirtualFile findFile(String dirName) {
        return LocalFileSystem.getInstance().findFileByPath(dirName.replace('\\', '/'));
    }

    private static void iterateRecursively(VirtualFile virtualFile, final Predicate<? super VirtualFile> processor, boolean recursive) {
        VirtualFileUtil.visitChildrenRecursively(virtualFile, new VirtualFileVisitor(recursive ? null : VirtualFileVisitor.ONE_LEVEL_DEEP) {
            @Override
            public boolean visitFile(@NotNull VirtualFile file) {
                if (!file.isDirectory()) {
                    processor.test(file);
                }
                return true;
            }
        });
    }

    private static class MyFileIterator implements ContentIterator {
        private final Predicate<? super VirtualFile> myProcessor;
        private final Predicate<? super VirtualFile> myCondition;

        MyFileIterator(Predicate<? super VirtualFile> processor, Predicate<? super VirtualFile> condition) {
            myCondition = condition;
            myProcessor = processor;
        }

        @Override
        public boolean processFile(@NotNull VirtualFile fileOrDir) {
            if (!fileOrDir.isDirectory() && myCondition.test(fileOrDir)) {
                myProcessor.test(fileOrDir);
            }
            return true;
        }
    }
}