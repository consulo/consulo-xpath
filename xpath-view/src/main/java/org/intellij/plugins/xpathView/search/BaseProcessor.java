/*
 * Copyright 2006 Sascha Weinreuter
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
package org.intellij.plugins.xpathView.search;

import consulo.application.progress.ProgressIndicator;
import consulo.application.progress.ProgressManager;
import consulo.virtualFileSystem.VirtualFile;
import consulo.xml.language.XmlLikeFileType;

import java.util.function.Predicate;

public abstract class BaseProcessor implements Predicate<VirtualFile> {
    private final ProgressIndicator myIndicator = ProgressManager.getInstance().getProgressIndicator();

    @Override
    public boolean test(VirtualFile t) {
        myIndicator.checkCanceled();

        if (t.getFileType() instanceof XmlLikeFileType) {
            processXmlFile(t);
        }
        return true;
    }

    protected abstract void processXmlFile(VirtualFile t);
}
