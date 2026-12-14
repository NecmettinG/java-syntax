package com.javatutorial.genericsEnumAnnotationInnerClass.annotations;

/*
Part 4: main (in a class ValidatorDemo)

*Validate new ProductRequest("Laptop", 2, 1499.99) and print the result. You should get [].

*Validate new ProductRequest(" ", 0, -5.0) and print the result. You should get three errors.
*/


/*
Part 5: Prediction. Before testing: you delete @Retention(RetentionPolicy.RUNTIME) from @NotBlank only.
Does the project compile? Does it run? What exactly changes in the output for the invalid request, and why?


Answer:

Compiles: yes. Runs: yes, with no exception. And the exact change: only the name error disappears. The invalid request prints:

[quantity: is below the minimum, price: price cannot be negative]

@Min still has RUNTIME retention, so it’s still found. @NotBlank is still in the .class file, but isAnnotationPresent(NotBlank.class) returns false.
The validator then silently approves a blank name. In production, that means invalid data in your database with no error anywhere.
*/
public class ValidatorDemo {

    public static void main(String[] args){


        System.out.println(Validator.validate(new ProductRequest("Laptop", 2, 1499.99)));

        System.out.println(Validator.validate(new ProductRequest("   ", 0, -5.0)));

    }
}
