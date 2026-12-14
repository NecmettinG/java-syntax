package com.javatutorial.functional_programming.optional;

/*
Part 1: The types. Each goes in its own file.

public class ProductNotFoundException extends RuntimeException, with the constructor public ProductNotFoundException(String message).
*/

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String message) {
        super(message);
    }
}
