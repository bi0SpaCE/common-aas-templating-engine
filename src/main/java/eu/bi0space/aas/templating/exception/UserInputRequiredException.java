/*
 * Copyright (c) 2024 Fraunhofer IOSB, eine rechtlich nicht selbstaendige
 * Einrichtung der Fraunhofer-Gesellschaft zur Foerderung der angewandten
 * Forschung e.V.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package eu.bi0space.aas.templating.exception;

import org.eclipse.digitaltwin.aas4j.v3.model.Reference;


/**
 * Thrown if a referenced element requires user input.
 */
public class UserInputRequiredException extends TemplatingEngineException {
    private final Reference reference;

    /**
     * Class constructor.
     *
     * @param reference Reference to the element that requires user input.
     * @param message Message of the exception.
     */
    public UserInputRequiredException(Reference reference, String message) {
        super(message);
        this.reference = reference;
    }


    public Reference getReference() {
        return reference;
    }
}
