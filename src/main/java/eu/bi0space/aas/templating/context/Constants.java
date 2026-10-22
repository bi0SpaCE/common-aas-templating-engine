package eu.bi0space.aas.templating.context;

public enum Constants {
    TEMPLATE_EXPRESSION_QUALIFIER("https://bi0space.com/aas/template/qualifier/Expression");

    private final String qualifier;


    Constants(String qualifier) {
        this.qualifier = qualifier;
    }


    public String value() {
        return qualifier;
    }
}
