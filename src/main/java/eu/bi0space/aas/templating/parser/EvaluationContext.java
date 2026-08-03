package eu.bi0space.aas.templating.parser;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import org.eclipse.digitaltwin.aas4j.v3.model.Environment;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationResult;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.Property;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultOperationResult;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultOperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;


public class EvaluationContext {
    private Environment environment;

    private static final Logger LOGGER = LoggerFactory.getLogger(EvaluationContext.class);


    /**
     * Something like this shall execute the operation request in the future. Unsure how to handle async though.
     */
    public OperationResult service(String serviceIdentifier, Map<String, Object> arguments) {
        // TODO problematic "Object" -> need serializer in each constant impl?
        LOGGER.info("EvaluationContext was called to invoke service '{}' with arguments '{}'", serviceIdentifier, arguments);
        OperationVariable operationVariable = new DefaultOperationVariable.Builder().build();
        return new DefaultOperationResult.Builder().outputArguments(operationVariable).build();
    }


    /**
     * Something like this shall get a value from the environment in the future
     */
    public SubmodelElement reference(String aasContext, IdShortPath idShortPath) {
        // TODO
        LOGGER.info("EvaluationContext was called to fetch submodel element from '{}' with idShortPath '{}'", aasContext, idShortPath.toString());
        return new DefaultProperty.Builder().build();
    }

}
