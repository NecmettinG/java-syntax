package com.javatutorial.functional_programming.lambda;

import java.util.List;

/*
Part 1: The functional interface.

*Create @FunctionalInterface public interface PriceRule with one method: double apply(double price);

*Temporarily add a second abstract method, double undo(double price);. Note the compile error the annotation produces, then remove the method.
*/
/*
Part 3: Chaining rules.

Write public static double applyAll(double price, List<PriceRule> rules). It applies each rule in list order, feeding each result into the next rule,
and returns the final price.

*Print applyAll(100.0, List.of(tenPercentOff, flatFiveOff, neverBelowZero)). (in main)

*Print the same rules for 3.0. (in main)

*Print applyAll(100.0, List.of(flatFiveOff, tenPercentOff, neverBelowZero)), the same rules in a different order.
Before running, work out all three results by hand. (in main)
*/
/*
Part 5: A factory method (capture).

*Write public static PriceRule percentOff(double percent). It returns a lambda that takes percent percent off the price.

*Create percentOff(20) and percentOff(50), apply each to 200.0, and print the results. (in main)
*/


/*
Functional Interfaces:

A functional interface has exactly one abstract method. It may also have:

*default and static methods, which have bodies, so they don't count;

*abstract methods inherited from Object (Comparator declares equals, for example), which don't count either.

@FunctionalInterface is a compile-time check, like @Override: "fail if this interface doesn't have exactly one abstract method."
It's from the compiler row of the annotations table.
*/
@FunctionalInterface
public interface PriceRule {

    double apply(double price);

    //Compile Error: Multiple non-overriding abstract methods found in PriceRule.
    //double undo(double price);

    public static double applyAll(double price, List<PriceRule> rules){

        for(PriceRule priceRule : rules){

            //We are calling lambda here (with using .apply()). Lambdas are created in main.
            price = priceRule.apply(price);
        }
        return price;
    }

    /*
    Capturing Variables:

    Effectively final (from the nested classes lesson):
    a lambda can use local variables and parameters of the surrounding method only if they're never reassigned. The value is copied into the lambda.

    That's what makes factory methods possible. A method can build and return a configured lambda:
    */
    public static PriceRule percentOff(double percent){

        return price -> price - (price * (percent * 0.01)); // 'percent' is captured: each returned rule keeps its own copy
    }
    //The returned lambda keeps working after percentOff has returned. It carries its captured value with it.
}
