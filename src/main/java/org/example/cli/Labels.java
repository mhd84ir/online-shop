package org.example.cli;

import java.util.ResourceBundle;
import org.example.model.ProductOrdering;

/**
 * The Persian labels of enum constants and product orderings, read from {@code labels.properties}. A new constant
 * needs one new line in that file and no change in code; an unlabelled constant is shown by its name.
 */
public final class Labels {

    private static final ResourceBundle BUNDLE = ResourceBundle.getBundle("labels");

    private Labels() {
    }

    /** The label of an enum constant, looked up by {@code EnumName.CONSTANT}. */
    public static String of(Enum<?> constant) {
        return lookup(constant.getDeclaringClass().getSimpleName() + "." + constant.name(), constant.name());
    }

    /** The label of a product ordering, looked up by {@code ProductOrdering.key}. */
    public static String of(ProductOrdering ordering) {
        return lookup("ProductOrdering." + ordering.key(), ordering.key());
    }

    private static String lookup(String key, String fallback) {
        return BUNDLE.containsKey(key) ? BUNDLE.getString(key) : fallback;
    }
}
