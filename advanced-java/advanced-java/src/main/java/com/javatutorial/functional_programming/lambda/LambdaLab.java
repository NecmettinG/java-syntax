package com.javatutorial.functional_programming.lambda;

import java.util.List;

/*
Part 2: Four rules as lambdas (in main):

*tenPercentOff: multiplies by 0.9
*flatFiveOff: subtracts 5
*neverBelowZero: returns the price, but never less than 0 (use Math.max)
*blackFriday: a block body. Over 1000, multiply by 0.7; otherwise multiply by 0.85.

Apply each one to 1200.0 and print the results.


*/

public class LambdaLab {

    public static void main(String[] args){


        /*A lambda is always an implementation of an interface, specifically a functional interface: an interface with exactly one abstract method.
        The lambda's body becomes that method's body:

        Comparator<String> byLength = (a, b) -> Integer.compare(a.length(), b.length());
        // The lambda IS a Comparator<String>. Its body implements compare(a, b).

        The same lambda text can even become different types in different places, because the target decides.
        A lambda is shorthand for "implement this interface's single method," and the target interface supplies that method's name,
        parameter types, and return type.
        */
        PriceRule tenPercentOff = price -> price * 0.9; // one parameter: parentheses optional

        PriceRule flatFiveOff = price -> price - 5;

        PriceRule neverBelowZero = price -> Math.max(price, 0);

        PriceRule blackFriday = price -> {

            if(price > 1000){

                return price * 0.7;
            }

            return price * 0.85;
        };

        /*
        Syntax Forms:

        () -> 42                                 // no parameters
        price -> price * 0.9                     // one parameter: parentheses optional
        (a, b) -> a + b                          // several parameters: parentheses required
        (String s) -> s.length()                 // explicit types (optional; usually inferred)

        price -> {                               // block body: braces, statements, and an explicit return
            if (price > 1000) {
                return price * 0.7;
            }
            return price * 0.85;
        }

        Expression body (no braces): the expression's value is returned automatically. Writing return there is a compile error.

        Block body (braces): it works like a normal method body. If the method returns a value, every path needs a return.
        */

        System.out.println("1200 for tenPercentOff: " + tenPercentOff.apply(1200.0));// 1080.0. You call the lambda by calling the abstract method.
        System.out.println("1200 for flatFiveOff: " + flatFiveOff.apply(1200.0));
        System.out.println("1200 for neverBelowZero: " + neverBelowZero.apply(1200.0));
        System.out.println("1200 for blackFriday: " + blackFriday.apply(1200.0));

        double finalPrice1 = PriceRule.applyAll(100.0, List.of(tenPercentOff, flatFiveOff, neverBelowZero));

        //85.0
        System.out.println("The final result of 100.0 after being processed by tenPercentOff, flatFiveOff, neverBelowZero: " + finalPrice1);

        double finalPrice2 = PriceRule.applyAll(3.0, List.of(tenPercentOff, flatFiveOff, neverBelowZero));

        //0.0
        System.out.println("The final result of 3.0 after being processed by tenPercentOff, flatFiveOff, neverBelowZero: " + finalPrice2);

        double finalPrice3 = PriceRule.applyAll(100.0, List.of( flatFiveOff, tenPercentOff, neverBelowZero));

        //85.5
        System.out.println("The final result of 100.0 after being processed by flatFiveOff, tenPercentOff, neverBelowZero: " + finalPrice3);


        Validator<String> doesContain = email -> email.contains("@");

        //Java infers the generic type from the arguments we pass to Validator.filter(...). The corresponding T's are all String.
        //List.of(...) is List<String>
        //doesContain is Validator<String>
        //So compiler infers T = String and treats it as: Validator.<String>filter(...).
        System.out.println("Among {necmettin@test.com, not-an-email, ali@shop.com}, the emails that contain @ are: " +
                Validator.filter(List.of("necmettin@test.com", "not-an-email", "ali@shop.com"), doesContain));


        Validator<Double> isGreaterThanZero = number -> (number > 0);

        System.out.println("Among {19.99, -5.0, 0.0, 120.0}, the numbers that are greater than 0 are: " +
                Validator.filter(List.of(19.99, -5.0, 0.0, 120.0), isGreaterThanZero));


        //implementation of capturing variables.
        PriceRule twentyPercentOff = PriceRule.percentOff(20);
        PriceRule fiftyPercentOff = PriceRule.percentOff(50);

        System.out.println("twentyPercentOff for 200.0: " + twentyPercentOff.apply(200.0));
        System.out.println("fiftyPercentOff for 200.0: " + fiftyPercentOff.apply(200.0));

        /*
        Lambdas and Checked Exceptions:

        A lambda's body can throw a checked exception only if the interface method declares it.
        PriceRule.apply has no throws clause, so this doesn't compile:

        PriceRule fromFile = price -> price * Double.parseDouble(Files.readString(Path.of("data", "rate.txt")));
        //compile error: unreported exception IOException


        The lambda is the implementation of apply, and apply promised not to throw checked exceptions. Your choices:

        catch the exception inside the lambda (usually rethrowing it as an unchecked exception),
        or design the interface with a throws IOException clause. You'll run into this often when lambdas meet file or network code.
        */
    }
}
