package com.javatutorial.functional_programming.lambda;

/*
Part 6: Predictions. Answer both before running.

a) What does this print? Put it in its own class to test it.
*It will print:
outer
anonymous

Explanation is given below.
*/

/*
this inside a lambda vs. an anonymous class. This difference catches people:

*In an anonymous class, this refers to the anonymous object itself, since it's a real separate object.

*In a lambda, this refers to the enclosing instance, the object whose method created the lambda. A lambda doesn't create a new scope for this;
its body behaves as if it were written directly in the surrounding method.

Implementation of using try-catch in lambda:
PriceRule fromFile = price -> {
    try {
        return price * Double.parseDouble(Files.readString(Path.of("data", "rate.txt")));
    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
};
*/
public class ThisDemo {
    private final String name = "outer";

    public void run() {
        Runnable lambda = () -> System.out.println(this.name);

        //Every anonymous class compiles into its own .class file. Lambdas don't.
        Runnable anonymous = new Runnable() {
            private final String name = "anonymous";

            @Override
            public void run() {
                System.out.println(this.name);
            }
        };

        lambda.run();
        anonymous.run();
    }

    public static void main(String[] args) {
        new ThisDemo().run();
    }
}
