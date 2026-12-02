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
package eu.bi0space.aas.templating.context.scope;

import java.util.List;
import org.eclipse.digitaltwin.aas4j.v3.model.Submodel;


public class TemplateContext {
    private final Submodel process;
    private final Submodel batch;

    public TemplateContext(Submodel process, Submodel batch) {
        this.process = process;
        this.batch = batch;
    }


    public static Builder<?> builder() {
        return new Builder<>();
    }


    public List<Submodel> getSelf() {
        return getBatch() == null ? List.of() : List.of(getBatch());
    }


    public Submodel getProcess() {
        return process;
    }


    public Submodel getBatch() {
        return batch;
    }

    public static class Builder<S extends Builder<S>> {
        protected Submodel process;
        protected Submodel batch;

        @SuppressWarnings("unchecked")
        protected S self() {
            return (S) this;
        }


        public S process(Submodel process) {
            this.process = process;
            return self();
        }


        public S batch(Submodel batch) {
            this.batch = batch;
            return self();
        }


        public TemplateContext build() {
            return new TemplateContext(process, batch);
        }
    }
}
