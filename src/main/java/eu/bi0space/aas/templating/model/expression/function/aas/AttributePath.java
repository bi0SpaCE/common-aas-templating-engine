/*
 * Copyright (c) 2024 Fraunhofer IOSB, eine rechtlich nicht selbstaendige
 * Einrichtung der Fraunhofer-Gesellschaft zur Foerderung der angewandten
 * Forschung e.V.
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *     http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package eu.bi0space.aas.templating.model.expression.function.aas;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import java.util.Objects;
import javax.annotation.Nullable;


/**
 * Path to an element, optionally followed by the name of one of its attributes, e.g. {@code Info.Lot#value}.
 *
 * @param idShortPath path to the element
 * @param attributeName name of the attribute to read, or {@code null} for the element itself
 */
public record AttributePath(IdShortPath idShortPath, @Nullable String attributeName) {
    public AttributePath {
        Objects.requireNonNull(idShortPath, "idShortPath must not be null");
    }
}
