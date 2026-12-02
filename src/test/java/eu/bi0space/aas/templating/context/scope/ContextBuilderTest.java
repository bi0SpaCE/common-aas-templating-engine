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

import static eu.bi0space.aas.templating.helper.DPPHelper.asDPP;
import static org.junit.jupiter.api.Assertions.assertSame;

import de.fraunhofer.iosb.ilt.faaast.service.model.dpp.DigitalProductPassport;
import org.eclipse.digitaltwin.aas4j.v3.model.Submodel;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultSubmodel;
import org.junit.jupiter.api.Test;


public class ContextBuilderTest {

    private Submodel asSubmodel(String id) {
        return new DefaultSubmodel.Builder()
                .id(id)
                .build();
    }


    @Test
    public void testTemplateContextBuilder() {
        Submodel process = asSubmodel("bi0space-process");
        Submodel batch = asSubmodel("bi0space-batch");

        TemplateContext context = TemplateContext.builder()
                .process(process)
                .batch(batch)
                .build();

        assertSame(process, context.getProcess());
        assertSame(batch, context.getBatch());
        assertSame(batch, context.getSelf().getFirst());
    }


    @Test
    public void testDppContextBuilder() {
        Submodel process = asSubmodel("bi0space-process");
        Submodel batch = asSubmodel("bi0space-batch");
        DigitalProductPassport dpp = asDPP("bi0space-dpp");

        DPPContext context = DPPContext.builder()
                .process(process)
                .batch(batch)
                .dpp(dpp)
                .build();

        assertSame(process, context.getProcess());
        assertSame(batch, context.getBatch());
        assertSame(dpp, context.getDpp());
        assertSame(dpp.getContents(), context.getSelf());
    }
}
