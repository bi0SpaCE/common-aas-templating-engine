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
package eu.bi0space.aas.templating.helper;

import de.fraunhofer.iosb.ilt.faaast.service.model.dpp.DigitalProductPassport;
import de.fraunhofer.iosb.ilt.faaast.service.util.ReferenceBuilder;
import de.fraunhofer.iosb.ilt.faaast.service.util.ReferenceHelper;
import java.util.UUID;
import org.eclipse.digitaltwin.aas4j.v3.model.AssetAdministrationShell;
import org.eclipse.digitaltwin.aas4j.v3.model.Reference;
import org.eclipse.digitaltwin.aas4j.v3.model.Submodel;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultAssetAdministrationShell;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultProperty;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultSubmodel;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultSubmodelElementList;


// TODO Duplicate from SMT Processor
public class DPPHelper {
    // TODO Duplicate from AbstractDppRequestHandler.java
    private static final Reference DPP_METADATA_SUBMODEL_SEMANTIC_ID = ReferenceBuilder.global("https://admin-shell.io/idta/cds/dppMetadata/1");
    private static final Reference CONTENT_SPECIFICATION_IDS_SEMANTIC_ID = ReferenceBuilder.global("https://admin-shell.io/idta/cds/contentSpecificationIds/1");

    public static DigitalProductPassport asDPP(String submodelId) {
        Submodel submodel = new DefaultSubmodel.Builder()
                .id(submodelId)
                .build();

        return asDPP(submodel);
    }


    public static DigitalProductPassport asDPP(Submodel submodel) {
        return DigitalProductPassport.builder()
                .aas(aasFor(submodel))
                .metadata(metadataFor(submodel))
                .content(submodel)
                .build();
    }


    private static AssetAdministrationShell aasFor(Submodel submodel) {
        return new DefaultAssetAdministrationShell.Builder()
                .id(UUID.randomUUID().toString())
                .submodels(ReferenceBuilder.forSubmodel(submodel))
                .build();
    }


    private static Submodel metadataFor(Submodel submodel) {
        return new DefaultSubmodel.Builder()
                .id(UUID.randomUUID().toString())
                .semanticId(DPP_METADATA_SUBMODEL_SEMANTIC_ID)
                .submodelElements(new DefaultSubmodelElementList.Builder()
                        .semanticId(CONTENT_SPECIFICATION_IDS_SEMANTIC_ID)
                        .value(new DefaultProperty.Builder()
                                .value(ReferenceHelper.asString(submodel.getSemanticId()))
                                .build())
                        .build())
                .build();
    }

}
