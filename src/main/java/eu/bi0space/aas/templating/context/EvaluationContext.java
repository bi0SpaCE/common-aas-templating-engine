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

import de.fraunhofer.iosb.ilt.faaast.service.model.exception.AmbiguousElementException;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.PersistenceException;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.ResourceNotFoundException;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.OutOfScopeException;
import eu.bi0space.aas.templating.exception.TemplatingEngineException;
import eu.bi0space.aas.templating.model.expression.Value;
import java.util.Map;
import java.util.function.Function;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.Reference;


/**
 * Context used to evaluate a template expression.
 */
public interface EvaluationContext {

    /**
     * Get the specified field within the referenced element from the process DT. If the referenced element contains a
     * template expression qualifier, the expression is evaluated
     * using this context and stored in the context cache.
     *
     * @param reference Reference of the element within the process DT.
     * @param field Field name of the field within the referred element.
     * @return Value containing the current or evaluated field value.
     * @throws ResourceNotFoundException If the process DT or the referred element is not found.
     * @throws PersistenceException If calling the persistence failed.
     * @throws NoSuchFieldException If the specified field cannot be accessed due to it not being found.
     * @throws IllegalAccessException If the specified field cannot be accessed.
     * @throws EnvironmentCommunicationException If an exception occurs during evaluation of a transitive expression.
     */
    Value getFromProcess(Reference reference, String field)
            throws ResourceNotFoundException, PersistenceException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException;


    /**
     * Get the specified field within the referenced element from the batch DT. If the referenced element contains a
     * template expression qualifier, the expression is evaluated
     * using this context and stored in the context cache.
     *
     * @param reference Reference of the element within the batch DT.
     * @param field Field name of the field within the referred element.
     * @return Value containing the current or evaluated field value.
     * @throws ResourceNotFoundException If the batch DT or the referred element is not found.
     * @throws PersistenceException If calling the persistence failed.
     * @throws NoSuchFieldException If the specified field cannot be accessed due to it not being found.
     * @throws IllegalAccessException If the specified field cannot be accessed.
     * @throws EnvironmentCommunicationException If an exception occurs during evaluation of a transitive expression.
     */
    Value getFromBatch(Reference reference, String field)
            throws ResourceNotFoundException, PersistenceException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException;


    /**
     * Get the specified field within the referenced element from the DPP. If the referenced element contains a template
     * expression qualifier, the expression is evaluated using
     * this context and stored in the context cache.
     *
     * @param reference Reference of the element within the batch DT.
     * @param field Field name of the field within the referred element.
     * @return Value containing the current or evaluated field value.
     * @throws ResourceNotFoundException If the batch DT or the referred element is not found.
     * @throws PersistenceException If calling the persistence failed.
     * @throws NoSuchFieldException If the specified field cannot be accessed due to it not being found.
     * @throws IllegalAccessException If the specified field cannot be accessed.
     * @throws EnvironmentCommunicationException If an exception occurs during evaluation of a transitive expression.
     * @throws OutOfScopeException If the DPP context was called but does not exist.
     */
    Value getFromDPP(Reference reference, String field)
            throws ResourceNotFoundException, PersistenceException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException, OutOfScopeException;


    /**
     * Get the specified field within the referenced element from the current scope (e.g., batch, dpp). If the referenced
     * element contains a template expression qualifier, the
     * expression is evaluated using this context and stored in the context cache.
     *
     * @param reference Reference of the element within the current scope.
     * @param field Field name of the field within the referred element.
     * @return Value containing the current or evaluated field value.
     * @throws ResourceNotFoundException If the current scope or the referred element is not found.
     * @throws PersistenceException If calling the persistence failed.
     * @throws NoSuchFieldException If the specified field cannot be accessed due to it not being found.
     * @throws IllegalAccessException If the specified field cannot be accessed.
     * @throws EnvironmentCommunicationException If an exception occurs during evaluation of a transitive expression.
     */
    Value getFromSelf(Reference reference, String field)
            throws ResourceNotFoundException, PersistenceException, NoSuchFieldException, IllegalAccessException, EnvironmentCommunicationException;


    /**
     * Invoke a service with the specified name and arguments. If a service with the specified name was registered in the
     * context's serviceRegistry, it will be preferred to the
     * AssetConnectionManager services.
     *
     * @param serviceIdentifier The name of the service.
     * @param arguments The arguments with which to call the service, by name. See {@link OperationArguments} for how they
     *            are passed.
     * @return The result of the service call.
     * @throws ResourceNotFoundException If the service was not found in either the serviceRegistry or the
     *             AssetConnectionManager.
     * @throws AmbiguousElementException If there are multiple matching elements in the persistence.
     * @throws EnvironmentCommunicationException If an exception occurs during evaluation of a transitive expression.
     * @throws TemplatingEngineException If any other exception is thrown before, during or after calling the service.
     */
    Value invoke(String serviceIdentifier, Map<String, Value> arguments)
            throws ResourceNotFoundException, AmbiguousElementException, TemplatingEngineException;


    /**
     * Registers a service at the context.
     *
     * @param serviceName The name of the service.
     * @param function The functionality of the service. This will be called once a template expression invokes the service.
     */
    void registerService(String serviceName, Function<OperationVariable[], Value> function);


    /**
     * Registers a function that can map an operation variable array to a template expression's value implementation.
     *
     * @param function The mapping function. This will be called once a service is invoked that is not provided via the
     *            EvaluationContext.registerService method.
     */
    void registerOperationVariableArrayToValueMapper(Function<OperationVariable[], Value> function);
}
