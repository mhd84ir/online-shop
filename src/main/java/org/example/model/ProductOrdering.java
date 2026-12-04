package org.example.model;

import java.util.Comparator;

/**
 * One way of ordering a product list. The catalog offers the orderings it was given, so a new ordering is a new
 * implementation that is registered at wiring time; no existing class changes.
 */
public interface ProductOrdering {

    /** A stable identifier, used to look up the label shown to the user. */
    String key();

    Comparator<Product> comparator();
}
