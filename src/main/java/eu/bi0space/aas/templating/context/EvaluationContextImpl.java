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
import eu.bi0space.aas.templating.context.scope.TemplateContext;
import eu.bi0space.aas.templating.parser.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.parser.exception.TemplatingEngineException;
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
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;


public class EvaluationContextImpl implements EvaluationContext {

    private static final Logger LOGGER = LoggerFactory.getLogger(EvaluationContextImpl.class);
    protected final TemplateContext templateContext;
    private final ServiceContext serviceContext;

    private final Map<String, Function<OperationVariable[], OperationVariable[]>> serviceRegistry = new ConcurrentHashMap<>();

    private final Map<ReferenceFieldTuple, Value> transitiveValueCache = new ConcurrentHashMap<>();


    public EvaluationContextImpl(TemplateContext templateContext, ServiceContext serviceContext) {
        this.templateContext = templateContext;
        this.serviceContext = serviceContext;
    }


    @Override
    public void registerService(String serviceName, Function<OperationVariable[], OperationVariable[]> function) {
        serviceRegistry.put(serviceName, function);
    }


    @Override
    public Value getFromProcess(Reference reference, String field)
            throws ResourceNotFoundException, PersistenceException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException {
        // TODO if sensor-bound, this returns a time-series
        // TODO check the annotations of the returned referable. if it contains an expression, this must be evaluated
        return resolve(reference, templateContext.getProcess(), field);
    }


    @Override
    public Value getFromBatch(Reference reference, String field)
            throws ResourceNotFoundException, PersistenceException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException {
        return resolve(reference, templateContext.getBatch(), field);
    }


    @Override
    public Value getFromSelf(Reference reference, String field)
            throws ResourceNotFoundException, PersistenceException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException {
        return resolve(reference, templateContext.getSelf(), field);
    }


    @Override
    public OperationVariable[] invoke(String serviceIdentifier, Map<String, String> arguments)
            throws ResourceNotFoundException, AmbiguousElementException, TemplatingEngineException {
        // InOutputVariables unsupported
        LOGGER.info("EvaluationContext was called to invoke service '{}' with arguments '{}'", serviceIdentifier, arguments);

        if (serviceRegistry.containsKey(serviceIdentifier)) {
            serviceRegistry.get(serviceIdentifier).apply(toVariables(arguments));
        }
        else if (serviceContext.getAssetConnectionManager().hasOperationProvider(toReference(serviceIdentifier))) {
            try {
                return serviceContext.getAssetConnectionManager()
                        .invoke(toReference(serviceIdentifier), toVariables(arguments), new OperationVariable[] {})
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
        if (transitiveValueCache.containsKey(new ReferenceFieldTuple(reference, field))) {
            return transitiveValueCache.get(new ReferenceFieldTuple(reference, field));
        }
        Referable rootReferable = serviceContext.getPersistence()
                .getSubmodel(ReferenceHelper.getEffectiveKey(root).getValue(), QueryModifier.MINIMAL);
        Referable resolved = EnvironmentHelper.resolve(reference, rootReferable);

        if (hasSingleQualifierWithSemanticId(resolved, "https://bi0space.com/aas/template/qualifier/Expression")) {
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
                // only one qualifier with this semanticid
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
