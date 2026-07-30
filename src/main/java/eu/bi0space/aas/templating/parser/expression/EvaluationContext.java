package eu.bi0space.aas.templating.parser.expression;

import org.eclipse.digitaltwin.aas4j.v3.model.Environment;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationResult;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultOperationResult;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultProperty;

import java.util.List;
import java.util.Map;


public class EvaluationContext {
    private Environment environment;


    /**
     * Something like this shall execute the operation request in the future. Unsure how to handle async though.
     */
    public OperationResult service(String serviceIdentifier, Map<String, Object> arguments) {
        // TODO problematic "Object" -> need serializer in each constant impl?
        return new DefaultOperationResult.Builder().build();
    }


    /**
     * Something like this shall get a value from the environment in the future
     */
    public SubmodelElement reference(String aasContext, List<String> idShortPath) {
        // TODO
        return new DefaultProperty.Builder().build();
    }

}
