package org.example.model;

import java.util.UUID;

/** Creates the unique identifiers of entities. */
final class IdGenerator {

    private IdGenerator() {
    }

    static String newId() {
        return UUID.randomUUID().toString();
    }
}
