package org.example.cli;

/** Raised when the input stream ends (for example Ctrl+D), so the program can stop gracefully. */
public class InputEndedException extends RuntimeException {

    public InputEndedException() {
        super("input ended");
    }
}
