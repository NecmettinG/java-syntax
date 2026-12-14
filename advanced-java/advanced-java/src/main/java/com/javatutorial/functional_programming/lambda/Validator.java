package com.javatutorial.functional_programming.lambda;

import java.util.ArrayList;
import java.util.List;

/*
Part 4: A generic functional interface.

*Create @FunctionalInterface public interface Validator<T> with one method: boolean isValid(T value);

*Write public static <T> List<T> filter(List<T> items, Validator<T> validator).
It returns a new ArrayList containing only the items for which validator.isValid(item) is true. Don't modify the input list.

*Use it twice:
    *on List.of("necmettin@test.com", "not-an-email", "ali@shop.com"), keeping items that contain "@"; (in main)
    *on List.of(19.99, -5.0, 0.0, 120.0), keeping items greater than 0. (in main)
Print both results in main.
*/

@FunctionalInterface
public interface Validator <T>{

    public boolean isValid(T value);

    public static <T> List<T> filter(List<T> items, Validator<T> validator){

        List<T> returnList = new ArrayList<>();

        for(T item : items){

            //We are calling lambda here (with using .isValid()). Lambdas are created in main.
            if(validator.isValid(item)){

                returnList.add(item);
            }

        }
        return returnList;
    }
}
