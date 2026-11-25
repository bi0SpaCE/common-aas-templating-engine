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

import org.eclipse.digitaltwin.aas4j.v3.model.Submodel;


public class DppContext extends TemplateContext {
    private final Submodel dpp;

    public DppContext(Submodel process, Submodel batch, Submodel dpp) {
        super(process, batch);
        this.dpp = dpp;
    }


    public static Builder builder() {
        return new Builder();
    }


    @Override
    public Submodel getSelf() {
        return getDpp();
    }


    public Submodel getDpp() {
        return dpp;
    }

    public static class Builder extends TemplateContext.Builder<Builder> {
        private Submodel dpp;

        public Builder dpp(Submodel dpp) {
            this.dpp = dpp;
            return this;
        }


        @Override
        public DppContext build() {
            return new DppContext(process, batch, dpp);
        }
    }
}
