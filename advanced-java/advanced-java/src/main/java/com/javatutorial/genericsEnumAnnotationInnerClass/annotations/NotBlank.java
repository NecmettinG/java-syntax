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
@Retention controls how long the annotation survives:

SOURCE: discarded by the compiler. @Override is like this.

CLASS (the default!): kept in the .class file but invisible to reflection at runtime.
This default causes a classic bug:
you write a custom annotation, forget @Retention(RUNTIME), and your reader silently never finds it. No error, nothing happens.

RUNTIME: readable through reflection. Every Spring/JPA/validation annotation uses this.
*/

/*
@Target says where the annotation may be placed: ElementType.TYPE (class/interface/enum/record), METHOD, FIELD, PARAMETER, and others.
If you put it in the wrong place, you get a compile error.
*/
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface NotBlank {
    String message() default "must not be blank";
}
