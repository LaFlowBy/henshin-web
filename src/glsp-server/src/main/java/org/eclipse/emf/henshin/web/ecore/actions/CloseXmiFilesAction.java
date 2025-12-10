/*******************************************************************************
 * Copyright (c) 2021-2023 EclipseSource and others.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0, or the MIT License which is
 * available at https://opensource.org/licenses/MIT.
 *
 * SPDX-License-Identifier: EPL-2.0 OR MIT
 ******************************************************************************/
package org.eclipse.emf.henshin.web.ecore.actions;

import org.eclipse.glsp.server.actions.Action;

/**
 * Action to trigger closing of XMI files in the frontend when metamodel changes
 * occur.
 * This action is dispatched from the backend to notify the frontend that XMI
 * files
 * should be closed and reopened due to structural changes in the Ecore model.
 */
public class CloseXmiFilesAction extends Action {
    public static final String KIND = "closeXmiFiles";

    public CloseXmiFilesAction() {
        super(KIND);
    }
}