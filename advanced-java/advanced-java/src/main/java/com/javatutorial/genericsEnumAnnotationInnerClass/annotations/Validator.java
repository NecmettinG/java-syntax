package com.javatutorial.genericsEnumAnnotationInnerClass.annotations;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/*
You’re going to build a small version of what Hibernate Validator does when Spring sees @Valid on a controller parameter.

Part 3: The validator (utility class pattern: final, private constructor)

*public static List<String> validate(Object target)

*Loop over target.getClass().getDeclaredFields(). For each field, call setAccessible(true) and read its value.

*If the field has @NotBlank: the value fails if it is null, or if it is a String that isBlank(). (Use instanceof String s.) On failure,
add fieldName + ": " + message to the error list.

*If the field has @Min: cast the value to Number, compare .doubleValue() against min.value(), and add an error in the same format if it’s lower.

*Handle IllegalAccessException by rethrowing it as IllegalStateException, with the original as the cause.

*Return the list of errors. An empty list means the object is valid.
*/

public final class Validator {

    private Validator(){


    }

    public static List<String> validate(Object target){

        //The other implementation of getDeclaredFields():
        /*
        Class<?> clazz = target.getClass();         // the runtime Class object (note the <?> wildcard)
        Field[] fieldArray = clazz.getDeclaredFields();
        */

        //getDeclaredFields(): all fields declared in that class, including private ones, in a Field array.
        Field[] fieldArray = target.getClass().getDeclaredFields();

        //We created this error list for storing error messages from annotations. Just like Spring boot.
        List<String> errorList = new ArrayList<>();

        for(Field field : fieldArray){

            //allow reading a private field.
            /*setAccessible(true) deliberately breaks encapsulation. Frameworks do it so you don’t have to.
            In normal application code, using reflection is usually a design smell.*/
            field.setAccessible(true);

            try {
                /*
                field.get(target) throws IllegalAccessException, which is a checked exception. You must catch it.
                Rethrow it as an unchecked exception, chaining the cause:
                throw new IllegalStateException("Cannot read field " + field.getName(), e);.

                Primitives come back boxed: get returns Object, so an int field returns an Integer, and a double field returns a Double.
                To compare numeric values of any type, cast to Number and call .doubleValue(), as in the wildcards lesson.
                */
                //field.get(target): Read this field's value from the object (target):
                Object value = field.get(target);

                //Check the field's annotation. In this case, we are questioning if the field has @NotBlank. Returns true/false.
                if(field.isAnnotationPresent(NotBlank.class)){

                    //getAnnotation({AnnotationName}.class) returns the annotation instance, or null.
                    NotBlank notBlank = field.getAnnotation(NotBlank.class);

                    //the field's value fails if it is null, or if it is a String that isBlank().
                    if(value == null || (value instanceof String s && s.isBlank())){

                        //Storing error messages into list.
                        //field.getName(): Get field's name. It will return "name". It is annotated with @NotBlank so we are in @NotBlank's if block.
                        /*notBlank.message(): read annotation's instance's elements by calling them like methods. It will return default value-
                        -because name field in ProductRequest annotated without message element's value.*/
                        errorList.add(field.getName() + ": " + notBlank.message());
                    }
                }
                if(field.isAnnotationPresent(Min.class)){


                    Min min = field.getAnnotation(Min.class);

                    //cast the field's value to Number.
                    Number numberVal = (Number) value;

                    //compare .doubleValue() against min.value(), and add an error in the same format if it’s lower.
                    if(numberVal.doubleValue() < min.value()){

                        errorList.add(field.getName() + ": " + min.message());
                    }

                }

            }
            catch(IllegalAccessException e){
                throw new IllegalStateException("Cannot read field " + field.getName(), e);
            }
        }
        //Return the list of errors. An empty list means the object is valid.
        return errorList;
    }
}
