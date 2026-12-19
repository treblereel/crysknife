/*
 * Copyright © 2026 Treblereel
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */
package io.crysknife.tests.templates.styles;

import jakarta.annotation.PostConstruct;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import elemental2.dom.DomGlobal;
import elemental2.dom.HTMLDivElement;
import elemental2.dom.HTMLElement;
import io.crysknife.client.IsElement;
import io.crysknife.ui.navigation.client.annotation.Page;
import io.crysknife.ui.templates.client.annotation.DataField;
import io.crysknife.ui.templates.client.annotation.Templated;

/** A scoped page with a plain nested widget, a scoped wrapper and two scoped siblings. */
@Singleton
@Page(path = "ScopedPage")
@Templated(scoped = true)
public class ScopedPage implements IsElement<HTMLDivElement> {

  @Inject
  @DataField
  HTMLDivElement root;

  @Inject
  @DataField
  PlainChild plain;

  @Inject
  @DataField
  ScopedCard card;

  @Inject
  @DataField
  ScopedSibling sibling1;

  @Inject
  @DataField
  ScopedSibling sibling2;

  @PostConstruct
  void addDynamicTitle() {
    HTMLElement span = (HTMLElement) DomGlobal.document.createElement("span");
    span.className = "title";
    span.id = "dynamic-title";
    span.textContent = "added from Java";
    root.appendChild(span);
  }

  @Override
  public HTMLDivElement getElement() {
    return root;
  }
}
