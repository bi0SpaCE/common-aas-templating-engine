package eu.bi0space.aas.templating.context;

import de.fraunhofer.iosb.ilt.faaast.service.ServiceContext;
import de.fraunhofer.iosb.ilt.faaast.service.assetconnection.AssetConnectionException;
import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import de.fraunhofer.iosb.ilt.faaast.service.model.api.modifier.QueryModifier;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.AmbiguousElementException;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.PersistenceException;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.ResourceNotFoundException;
import de.fraunhofer.iosb.ilt.faaast.service.util.EnvironmentHelper;
import de.fraunhofer.iosb.ilt.faaast.service.util.ReferenceHelper;
import de.fraunhofer.iosb.ilt.faaast.service.util.ReflectionHelper;
import eu.bi0space.aas.templating.TemplatingEngine;
import eu.bi0space.aas.templating.context.scope.DppContext;
import eu.bi0space.aas.templating.context.scope.TemplateContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.OutOfScopeException;
import eu.bi0space.aas.templating.exception.TemplatingEngineException;
import eu.bi0space.aas.templating.parser.expression.value.StringValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import org.eclipse.digitaltwin.aas4j.v3.model.HasSemantics;
import org.eclipse.digitaltwin.aas4j.v3.model.Key;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.Qualifiable;
import org.eclipse.digitaltwin.aas4j.v3.model.Referable;
import org.eclipse.digitaltwin.aas4j.v3.model.Reference;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultOperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import static eu.bi0space.aas.templating.context.Constants.TEMPLATE_EXPRESSION_QUALIFIER;


/**
 * Evaluation context used to feed information to a template expression during its evaluation.
 */
public class EvaluationContextImpl implements EvaluationContext {

    private static final Logger LOGGER = LoggerFactory.getLogger(EvaluationContextImpl.class);

    private final TemplateContext templateContext;
    private final ServiceContext serviceContext;

    // TODO later: function registry
    private final Map<String, Function<OperationVariable[], Value>> serviceRegistry = new ConcurrentHashMap<>();
    private final Map<ReferenceFieldTuple, Value> transitiveValueCache = new ConcurrentHashMap<>();

    private Function<OperationVariable[], Value> operationVariableArrayMapper = x -> {throw new UnsupportedOperationException("No OperationVariable[] mapper registered.");};

    public EvaluationContextImpl(TemplateContext templateContext, ServiceContext serviceContext) {
        this.templateContext = Objects.requireNonNull(templateContext, "templateContext must not be null");
        this.serviceContext = Objects.requireNonNull(serviceContext, "serviceContext must not be null");
    }

    @Override
    public void registerService(String serviceName, Function<OperationVariable[], Value> function) {
        serviceRegistry.put(serviceName, function);
    }

    @Override
    public void registerOperationVariableArrayToValueMapper(Function<OperationVariable[], Value> mapper) {
        this.operationVariableArrayMapper = mapper;
    }

    @Override
    public Value getFromProcess(Reference reference, String field)
            throws ResourceNotFoundException, PersistenceException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException {
        return resolve(reference, templateContext.getProcess(), field);
    }

    @Override
    public Value getFromBatch(Reference reference, String field)
            throws ResourceNotFoundException, PersistenceException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException {
        return resolve(reference, templateContext.getBatch(), field);
    }

    @Override
    public Value getFromDPP(Reference reference, String field)
            throws ResourceNotFoundException, PersistenceException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException, OutOfScopeException {
        if (templateContext instanceof DppContext dppContext) {
            return resolve(reference, dppContext.getDpp(), field);
        }

        throw new OutOfScopeException("Tried to reference non-existent DPP.");
    }

    @Override
    public Value getFromSelf(Reference reference, String field)
            throws ResourceNotFoundException, PersistenceException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException {
        return resolve(reference, templateContext.getSelf(), field);
    }

    @Override
    public Value invoke(String serviceIdentifier, Map<String, String> arguments)
            throws ResourceNotFoundException, AmbiguousElementException, TemplatingEngineException {
        // InOutputVariables unsupported
        LOGGER.debug("Invoke service '{}' with arguments '{}'", serviceIdentifier, arguments);

        if (serviceRegistry.containsKey(serviceIdentifier)) {
            return serviceRegistry.get(serviceIdentifier).apply(toVariables(arguments));
        }
        else if (serviceContext.getAssetConnectionManager().hasOperationProvider(toReference(serviceIdentifier))) {
            try {
                return serviceContext.getAssetConnectionManager()
                        .invoke(toReference(serviceIdentifier), toVariables(arguments), new OperationVariable[] {})
                        .map(operationVariableArrayMapper)
                        .orElseThrow(() -> new TemplatingEngineException(String.format("Operation provider unexpectedly could not be invoked: %s", serviceIdentifier)));
            }
            catch (AssetConnectionException e) {
                throw new EnvironmentCommunicationException("Calling the service failed.", e);
            }
        }
        throw new TemplatingEngineException(String.format("Operation provider not found: %s", serviceIdentifier));
    }

    private Value resolve(Reference reference, Reference root, String field)
            throws PersistenceException, ResourceNotFoundException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException {
        LOGGER.debug("Get field '{}'#'{}' from '{}'", reference, field, root);
        if (transitiveValueCache.containsKey(new ReferenceFieldTuple(reference, field))) {
            return transitiveValueCache.get(new ReferenceFieldTuple(reference, field));
        }
        Referable rootReferable = serviceContext.getPersistence()
                .getSubmodel(ReferenceHelper.getEffectiveKey(root).getValue(), QueryModifier.MINIMAL);
        Referable resolved = EnvironmentHelper.resolve(reference, rootReferable);

        if (hasSingleQualifierWithSemanticId(resolved, TEMPLATE_EXPRESSION_QUALIFIER.value())) {
            Value evaluated = evaluate(((Qualifiable) resolved).getQualifiers().get(0).getValue());
            transitiveValueCache.put(new ReferenceFieldTuple(reference, field), evaluated);
            return evaluated;
        }

        return new StringValue(ReflectionHelper.getField(resolved, field, ReflectionHelper.findField(resolved, field).getType()).toString());
    }

    private Value evaluate(String templateExpression) throws EnvironmentCommunicationException {
        return new TemplatingEngine(this).evaluate(templateExpression);
    }

    private boolean hasSingleQualifierWithSemanticId(Referable referable, String semanticId) {
        return referable instanceof Qualifiable qualifiable
                && qualifiable.getQualifiers() != null
                && !qualifiable.getQualifiers().isEmpty()
                // only one qualifier with this semantic id
                && qualifiable.getQualifiers().stream()
                .map(HasSemantics::getSemanticId)
                .map(ReferenceHelper::getEffectiveKey)
                .map(Key::getValue)
                .filter(semanticId::equals)
                .count() == 1;
    }

    private Reference toReference(String serviceIdentifier) throws ResourceNotFoundException, AmbiguousElementException {
        return EnvironmentHelper.asReference(EnvironmentHelper.resolve(IdShortPath.parse(serviceIdentifier).toReference(), templateContext.getProcess()),
                templateContext.getProcess());
    }

    private OperationVariable[] toVariables(Map<String, String> arguments) {
        return arguments.entrySet().stream()
                .map(e -> new DefaultOperationVariable.Builder()
                        .value(new DefaultProperty.Builder()
                                .idShort(e.getKey())
                                .value(e.getValue())
                                .build())
                        .build())
                .toArray(OperationVariable[]::new);
    }

    private record ReferenceFieldTuple(Reference reference, String field) {}
}
