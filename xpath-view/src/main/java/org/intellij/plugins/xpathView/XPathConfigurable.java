/*
 * Copyright 2005-2009 Sascha Weinreuter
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
package org.intellij.plugins.xpathView;

import consulo.annotation.component.ExtensionImpl;
import consulo.configurable.ApplicationConfigurable;
import consulo.configurable.SimpleConfigurableByProperties;
import consulo.configurable.StandardConfigurableIds;
import consulo.disposer.Disposable;
import consulo.localize.LocalizeValue;
import consulo.ui.CheckBox;
import consulo.ui.Component;
import consulo.ui.annotation.RequiredUIAccess;
import consulo.ui.layout.VerticalLayout;
import consulo.xpath.view.XPathViewConfig;
import consulo.xpath.view.localize.XPathViewLocalize;
import jakarta.inject.Inject;
import jakarta.inject.Provider;
import org.jspecify.annotations.Nullable;

@ExtensionImpl
public class XPathConfigurable extends SimpleConfigurableByProperties implements ApplicationConfigurable {
    private final Provider<XPathViewConfig> myConfig;

    @Inject
    public XPathConfigurable(Provider<XPathViewConfig> config) {
        myConfig = config;
    }

    @Override
    public String getId() {
        return "xpath.settings";
    }

    @Override
    public @Nullable String getParentId() {
        return StandardConfigurableIds.EDITOR_GROUP;
    }

    @Override
    public LocalizeValue getDisplayName() {
        return XPathViewLocalize.configurationDisplayName();
    }

    @Override
    @RequiredUIAccess
    protected Component createLayout(PropertyBuilder propertyBuilder, Disposable uiDisposable) {
        Config config = myConfig.get().getState();

        VerticalLayout layout = VerticalLayout.create();

        CheckBox scrollToFirst = CheckBox.create(XPathViewLocalize.configurationScrollToFirst());
        propertyBuilder.add(scrollToFirst, config::isScrollToFirst, config::setScrollToFirst);
        layout.add(scrollToFirst);

        CheckBox useContextAtCursor = CheckBox.create(XPathViewLocalize.configurationUseContextAtCursor());
        propertyBuilder.add(useContextAtCursor, config::isUseContextAtCursor, config::setUseContextAtCursor);
        layout.add(useContextAtCursor);

        CheckBox highlightStartTagOnly = CheckBox.create(XPathViewLocalize.configurationHighlightStartTagOnly());
        propertyBuilder.add(highlightStartTagOnly, config::isHighlightStartTagOnly, config::setHighlightStartTagOnly);
        layout.add(highlightStartTagOnly);

        CheckBox addErrorStripe = CheckBox.create(XPathViewLocalize.configurationAddErrorStripe());
        propertyBuilder.add(addErrorStripe, config::isAddErrorStripe, config::setAddErrorStripe);
        layout.add(addErrorStripe);

        CheckBox showInToolbar = CheckBox.create(XPathViewLocalize.configurationShowInToolbar());
        showInToolbar.setToolTipText(XPathViewLocalize.configurationShowInToolbarTooltip());
        propertyBuilder.add(showInToolbar, () -> config.SHOW_IN_TOOLBAR, value -> config.SHOW_IN_TOOLBAR = value);
        layout.add(showInToolbar);

        CheckBox showInMainMenu = CheckBox.create(XPathViewLocalize.configurationShowInMainMenu());
        showInMainMenu.setToolTipText(XPathViewLocalize.configurationShowInMainMenuTooltip());
        propertyBuilder.add(showInMainMenu, () -> config.SHOW_IN_MAIN_MENU, value -> config.SHOW_IN_MAIN_MENU = value);
        layout.add(showInMainMenu);

        return layout;
    }
}
