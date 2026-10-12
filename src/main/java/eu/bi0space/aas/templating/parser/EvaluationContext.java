package eu.bi0space.aas.templating.parser;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.ResourceNotFoundException;
import de.fraunhofer.iosb.ilt.faaast.service.util.EnvironmentHelper;
import org.eclipse.digitaltwin.aas4j.v3.model.Environment;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationResult;
import org.eclipse.digitaltwin.aas4j.v3.model.Referable;
import org.eclipse.digitaltwin.aas4j.v3.model.Reference;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultOperationResult;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultOperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;


public class EvaluationContext {

    private static final Logger LOGGER = LoggerFactory.getLogger(EvaluationContext.class);
    private final Map<String, Function<Map<String, Object>, OperationResult>> serviceRegistry;
    private final Environment environment;


    public EvaluationContext(Environment environment) {
        this.serviceRegistry = new HashMap<>();
        this.environment = environment;
    }


    public Referable getFromProcess(Reference processReference) {
        // TODO some semantic id for the process DT?
        return new DefaultProperty.Builder().value(String.valueOf(42)).build();
    }


    public Referable getFromBatch(Reference reference) {
        // TODO some semantic id for the batch DT?
        return new DefaultProperty.Builder().value("seven").build();
    }


    /**
     * Something like this shall execute the operation request in the future. Unsure how to handle async though.
     */
    public OperationResult callService(String serviceIdentifier, Map<String, Object> arguments) {
        // TODO problematic "Object" -> need serializer in each constant impl?
        LOGGER.info("EvaluationContext was called to invoke service '{}' with arguments '{}'", serviceIdentifier, arguments);
        return serviceRegistry.getOrDefault(serviceIdentifier,
                        (ignored) -> new DefaultOperationResult.Builder().outputArguments(new DefaultOperationVariable()).build())
                .apply(arguments);
    }


    /**
     * Something like this shall get a value from the environment in the future
     */
    public SubmodelElement reference(String aasContext, IdShortPath idShortPath) {
        LOGGER.info("EvaluationContext was called to fetch submodel element from '{}' with idShortPath '{}'", aasContext, idShortPath.toString());
        try {
            return (SubmodelElement) EnvironmentHelper.resolve(idShortPath.toReference(), environment);
        }
        catch (ResourceNotFoundException e) {
            throw new IllegalArgumentException(String.format("Could not find %s with context %s in AAS environment", idShortPath, aasContext), e);
        }
    }

}
