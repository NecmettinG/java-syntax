package com.javatutorial.genericsEnumAnnotationInnerClass.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


/*
Part 1: Two annotations (both RUNTIME, both FIELD)

@NotBlank with String message() default "must not be blank";
@Min with long value(); (no default, so it’s required) and String message() default "is below the minimum";
*/

/*
Java annotation does nothing by itself. It’s passive metadata, a label stuck onto code. No code runs because the annotation is there.
Something else has to look for the label and act on it.
@GetMapping example: At startup, Spring scans your classes, finds @GetMapping, and registers the route itself.

This is the most important idea in the lesson: an annotation is only as useful as the code that reads it.

Who Reads Annotations?

There are three kinds of readers, at three different times:

Reader: The compiler

When: compile time

Examples: @Override (fail if nothing is overridden), @SuppressWarnings("unchecked") (silence a generics warning),
@Deprecated (warn callers), @FunctionalInterface


Reader: Annotation processors

When: compile time, generating code

Examples: Lombok’s @Getter generates getter methods; MapStruct generates mapper classes


Reader: Reflection

When: runtime

Examples: Spring (@Component, @Transactional, @GetMapping), JPA (@Entity, @Column), Jackson (@JsonProperty), Bean Validation (@NotBlank, @Min)
*/

@Retention(RetentionPolicy.RUNTIME) // keep it visible at runtime
@Target(ElementType.FIELD) // only allowed on fields
public @interface Min { // @interface declares an annotation type
    long value(); // an "element": looks like a method, acts like a parameter
    String message() default "is below the minimum"; //A default makes an element optional.
}
