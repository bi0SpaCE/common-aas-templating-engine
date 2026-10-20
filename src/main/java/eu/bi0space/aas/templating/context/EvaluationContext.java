package eu.bi0space.aas.templating.context;

import de.fraunhofer.iosb.ilt.faaast.service.model.exception.AmbiguousElementException;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.PersistenceException;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.ResourceNotFoundException;
import eu.bi0space.aas.templating.parser.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.parser.exception.TemplatingEngineException;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.Reference;

import java.util.Map;
import java.util.function.Function;


/**
 * Context used to evaluate a template expression.
 */
public interface EvaluationContext {

    /**
     * Get the specified field from the specified element from the process DT. If the specified field is annotated as an expression, the expression is evaluated and stored in the
     * context cache.
     *
     * @param reference Reference of the field within the process DT.
     * @param field Field name of the field within the referred element.
     * @return Value containing the current or evaluated field value.
     * @throws ResourceNotFoundException If the process DT or the referred element is not found.
     * @throws PersistenceException If calling the persistence failed.
     * @throws NoSuchFieldException If the specified field cannot be accessed due to it not being found.
     * @throws IllegalAccessException If the specified field cannot be accessed.
     * @throws EnvironmentCommunicationException If any other communication with the environment failed.
     */
    Value getFromProcess(Reference reference, String field)
            throws ResourceNotFoundException, PersistenceException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException;


    /**
     * Get the specified field from the specified element from the batch DT. If the specified field is annotated as an expression, the expression is evaluated and stored in the
     * context cache.
     *
     * @param reference Reference of the field within the batch DT.
     * @param field Field name of the field within the referred element.
     * @return Value containing the current or evaluated field value.
     * @throws ResourceNotFoundException If the batch DT or the referred element is not found.
     * @throws PersistenceException If calling the persistence failed.
     * @throws NoSuchFieldException If the specified field cannot be accessed due to it not being found.
     * @throws IllegalAccessException If the specified field cannot be accessed.
     * @throws EnvironmentCommunicationException If any other communication with the environment failed.
     */
    Value getFromBatch(Reference reference, String field)
            throws ResourceNotFoundException, PersistenceException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException;


    /**
     * Get the specified field from the specified element from the current scope. If the specified field is annotated as an expression, the expression is evaluated and stored in
     * the context cache.
     *
     * @param reference Reference of the field within the current scope.
     * @param field Field name of the field within the referred element.
     * @return Value containing the current or evaluated field value.
     * @throws ResourceNotFoundException If the current scope or the referred element is not found.
     * @throws PersistenceException If calling the persistence failed.
     * @throws NoSuchFieldException If the specified field cannot be accessed due to it not being found.
     * @throws IllegalAccessException If the specified field cannot be accessed.
     * @throws EnvironmentCommunicationException If any other communication with the environment failed.
     */
    Value getFromSelf(Reference reference, String field)
            throws ResourceNotFoundException, PersistenceException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException;


    /**
     * Invoke a service with the specified name and arguments. If a service with the specified name was registered in the context's serviceRegistry, it will be preferred to the
     * AssetConnectionManager services.
     *
     * @param serviceIdentifier The name of the service.
     * @param arguments The arguments with which to call the service.
     * @return The result of the service call.
     * @throws ResourceNotFoundException If the service was not found in either the serviceRegistry or the AssetConnectionManager.
     * @throws AmbiguousElementException If there are multiple matching elements in the persistence.
     * @throws EnvironmentCommunicationException If the service call failed.
     * @throws TemplatingEngineException If any other exception is thrown before, during or after calling the service.
     */
    OperationVariable[] invoke(String serviceIdentifier, Map<String, String> arguments)
            throws ResourceNotFoundException, AmbiguousElementException, TemplatingEngineException;


    /**
     * Registers a dynamically created service at the context.
     *
     * @param serviceName The name of the service.
     * @param function The functionality of the service. This will be called once a template expression invokes the service.
     */
    void registerService(String serviceName, Function<OperationVariable[], OperationVariable[]> function);
}
