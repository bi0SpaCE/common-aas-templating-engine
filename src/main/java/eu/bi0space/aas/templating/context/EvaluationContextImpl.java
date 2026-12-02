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
package eu.bi0space.aas.templating.context;

import static eu.bi0space.aas.templating.context.Constants.TEMPLATE_EXPRESSION_QUALIFIER;

import de.fraunhofer.iosb.ilt.faaast.service.ServiceContext;
import de.fraunhofer.iosb.ilt.faaast.service.assetconnection.AssetConnectionException;
import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.AmbiguousElementException;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.ResourceNotFoundException;
import de.fraunhofer.iosb.ilt.faaast.service.util.EnvironmentHelper;
import de.fraunhofer.iosb.ilt.faaast.service.util.ReferenceBuilder;
import de.fraunhofer.iosb.ilt.faaast.service.util.ReferenceHelper;
import eu.bi0space.aas.templating.TemplatingEngine;
import eu.bi0space.aas.templating.context.scope.DPPContext;
import eu.bi0space.aas.templating.context.scope.TemplateContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.exception.OutOfScopeException;
import eu.bi0space.aas.templating.exception.TemplatingEngineException;
import eu.bi0space.aas.templating.model.expression.OtherValue;
import eu.bi0space.aas.templating.model.expression.SubmodelElementValue;
import eu.bi0space.aas.templating.model.expression.Value;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.Qualifiable;
import org.eclipse.digitaltwin.aas4j.v3.model.Qualifier;
import org.eclipse.digitaltwin.aas4j.v3.model.Referable;
import org.eclipse.digitaltwin.aas4j.v3.model.Reference;
import org.eclipse.digitaltwin.aas4j.v3.model.Submodel;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * Evaluation context used to feed information to a template expression during its evaluation.
 */
public class EvaluationContextImpl implements EvaluationContext {

    private static final Logger LOGGER = LoggerFactory.getLogger(EvaluationContextImpl.class);

    private final TemplateContext templateContext;
    private final ServiceContext serviceContext;

    // TODO later: function registry
    private final Map<String, Function<OperationVariable[], Value>> serviceRegistry = new ConcurrentHashMap<>();
    private final Map<Reference, Value> transitiveValueCache = new ConcurrentHashMap<>();
    private final ThreadLocal<Set<Reference>> inProgress = ThreadLocal.withInitial(HashSet::new);

    private volatile Function<OperationVariable[], Value> operationVariableArrayMapper = x -> {
        throw new UnsupportedOperationException("No OperationVariable[] mapper registered.");
    };

    public EvaluationContextImpl(TemplateContext templateContext, ServiceContext serviceContext) {
        this.templateContext = Objects.requireNonNull(templateContext, "templateContext must not be null");
        this.serviceContext = Objects.requireNonNull(serviceContext, "serviceContext must not be null");
    }


    @Override
    public void registerService(String serviceName, Function<OperationVariable[], Value> function) {
        Objects.requireNonNull(serviceName, "serviceName must not be null");
        Objects.requireNonNull(function, "function must not be null");
        serviceRegistry.put(serviceName, function);
    }


    @Override
    public void registerOperationVariableArrayToValueMapper(Function<OperationVariable[], Value> mapper) {
        this.operationVariableArrayMapper = Objects.requireNonNull(mapper, "mapper must not be null");
    }


    @Override
    public Value getFromProcess(Reference reference, String field)
            throws ResourceNotFoundException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException {
        return resolve(reference, require(templateContext.getProcess(), "process"), field);
    }


    @Override
    public Value getFromBatch(Reference reference, String field)
            throws ResourceNotFoundException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException {
        return resolve(reference, require(templateContext.getBatch(), "batch"), field);
    }


    @Override
    public Value getFromDPP(Reference reference, String field)
            throws ResourceNotFoundException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException, OutOfScopeException {
        if (templateContext instanceof DPPContext dppContext) {
            if (dppContext.getDpp() == null) {
                throw new MalformedTemplateExpressionException("No dpp submodel in this context");
            }
            return resolve(reference, require(dppContext.getDpp().getContents(), "dpp"), field);
        }

        throw new OutOfScopeException("Tried to reference non-existent DPP.");
    }


    @Override
    public Value getFromSelf(Reference reference, String field)
            throws ResourceNotFoundException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException {
        return resolve(reference, require(templateContext.getSelf(), "this"), field);
    }


    @Override
    public Value invoke(String serviceIdentifier, Map<String, Value> arguments)
            throws ResourceNotFoundException, AmbiguousElementException, TemplatingEngineException {
        // InOutputVariables unsupported
        LOGGER.debug("Invoke service '{}' with arguments '{}'", serviceIdentifier, arguments);

        Function<OperationVariable[], Value> registered = serviceRegistry.get(serviceIdentifier);
        if (registered != null) {
            return registered.apply(OperationArguments.toVariables(arguments));
        }
        Reference serviceReference = toReference(serviceIdentifier);
        if (serviceContext.getAssetConnectionManager().hasOperationProvider(serviceReference)) {
            try {
                return serviceContext.getAssetConnectionManager()
                        .invoke(serviceReference, OperationArguments.toVariables(arguments), new OperationVariable[] {})
                        .map(operationVariableArrayMapper)
                        .orElseThrow(() -> new TemplatingEngineException(String.format("Operation provider unexpectedly could not be invoked: %s", serviceIdentifier)));
            }
            catch (AssetConnectionException e) {
                throw new EnvironmentCommunicationException("Calling the service failed.", e);
            }
        }
        throw new TemplatingEngineException(String.format("Operation provider not found: %s", serviceIdentifier));
    }


    private Value resolve(Reference reference, Submodel submodel, String field)
            throws ResourceNotFoundException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException {
        return resolve(reference, List.of(submodel), field);
    }


    private Value resolve(Reference reference, List<Submodel> submodels, String field)
            throws ResourceNotFoundException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException {
        boolean valueAccess = field == null || "value".equals(field);
        IdShortPath path = IdShortPath.fromReference(reference);
        Reference referenceWithParent = null;
        Referable resolved = null;
        for (Submodel submodel: submodels) {
            LOGGER.debug("Get field '{}'#'{}' from '{}'", reference, field, submodel.getId());
            referenceWithParent = new ReferenceBuilder()
                    .submodel(submodel)
                    .idShortPath(path)
                    .build();
            if (valueAccess) {
                Value cached = transitiveValueCache.get(referenceWithParent);
                if (cached != null) {
                    return cached;
                }
            }
            try {
                resolved = EnvironmentHelper.resolve(referenceWithParent, submodel);
                break;
            }
            catch (ResourceNotFoundException ignored) {
                // try next submodel in scope
            }
        }

        if (resolved == null) {
            throw new ResourceNotFoundException(String.format("Reference %s not found", path));
        }

        Optional<String> expression = valueAccess ? templateExpression(resolved) : Optional.empty();
        if (expression.isPresent()) {
            Set<Reference> active = inProgress.get();
            if (!active.add(referenceWithParent)) {
                throw new MalformedTemplateExpressionException(String.format("Cyclic template expression at %s", path));
            }
            try {
                Value evaluated = evaluate(expression.get());
                transitiveValueCache.put(referenceWithParent, evaluated);
                return evaluated;
            }
            finally {
                active.remove(referenceWithParent);
                if (active.isEmpty()) {
                    inProgress.remove();
                }
            }
        }

        if (field != null) {
            return AttributeReader.read(resolved, field);
        }

        if (resolved instanceof SubmodelElement submodelElement) {
            return new SubmodelElementValue(submodelElement);
        }
        return new OtherValue(resolved);
    }


    private Value evaluate(String templateExpression) throws EnvironmentCommunicationException {
        return new TemplatingEngine(this).evaluate(templateExpression);
    }


    /**
     * Returns the template expression of an element, given by the qualifier with the template expression semantic id.
     */
    private static Optional<String> templateExpression(Referable referable) {
        if (!(referable instanceof Qualifiable qualifiable) || qualifiable.getQualifiers() == null) {
            return Optional.empty();
        }
        List<Qualifier> expressions = qualifiable.getQualifiers().stream()
                .filter(qualifier -> qualifier.getSemanticId() != null
                        && qualifier.getSemanticId().getKeys() != null
                        && !qualifier.getSemanticId().getKeys().isEmpty()
                        && TEMPLATE_EXPRESSION_QUALIFIER.value().equals(ReferenceHelper.getEffectiveKey(qualifier.getSemanticId()).getValue()))
                .toList();
        if (expressions.size() > 1) {
            throw new MalformedTemplateExpressionException(String.format("%s has more than one template expression", referable.getIdShort()));
        }
        return expressions.stream().findFirst().map(Qualifier::getValue);
    }


    private Reference toReference(String serviceIdentifier) throws ResourceNotFoundException, AmbiguousElementException {
        Submodel process = require(templateContext.getProcess(), "process");
        return EnvironmentHelper.asReference(EnvironmentHelper.resolve(IdShortPath.parse(serviceIdentifier).toReference(), process), process);
    }


    private static Submodel require(Submodel submodel, String scope) {
        if (submodel == null) {
            throw new MalformedTemplateExpressionException(String.format("No %s submodel in this context", scope));
        }
        return submodel;
    }


    private static List<Submodel> require(List<Submodel> submodels, String scope) {
        if (submodels == null || submodels.isEmpty()) {
            throw new MalformedTemplateExpressionException(String.format("No %s submodel in this context", scope));
        }
        return submodels;
    }
}
