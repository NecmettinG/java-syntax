package com.javatutorial.genericsEnumAnnotationInnerClass.designPatterns;


/*
Part 2: The repository

public interface Identifiable<ID> with one method: ID id();

public record Product(Long id, String name, double price) implements Identifiable<Long> {}

public record Customer(String id, String email) implements Identifiable<String> {}.
This one uses a String ID, to prove the repository works for any ID type.
*/


public record Product(Long id, String name, double price) implements Identifiable<Long>{


}
