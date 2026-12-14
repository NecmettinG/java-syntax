package com.javatutorial.genericsEnumAnnotationInnerClass.nestedClasses;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/*

Part 3: main (in a class NestedDemo)

Build the order above and print it. Then build one with no items inside a try/catch, and print the message.

Try order.getItems().add("Keyboard") inside a try/catch (add a getter for items to Order for this),
and print the exception’s class name with e.getClass().getSimpleName(). This proves the order really is immutable.

Fill a ShoppingCart with three items and loop over it using for-each: for (String item : cart).

Sort a List<String> of product names by length, first with an anonymous Comparator<String>, then with a lambda.
Print the result after each. (Integer.compare(a.length(), b.length()) works like Double.compare.)
*/

public class NestedDemo {

    public static void main(String[] args){

        Order order = Order.builder()
                .orderId("ORD-1")
                .customerEmail("necmettin@test.com")
                .addItem("Laptop")
                .addItem("Mouse")
                .giftWrap(true)
                .build();

        System.out.println(order);

        try{

            //Throws IllegalStateException.
            /*Order order2 = Order.builder()
                    .orderId("ORD-1")
                    .customerEmail("necmettin@test.com")
                    .giftWrap(true)
                    .build();*/

            //Throws UnsupportedOperationException.
            order.getItems().add("Keyboard");

        } catch (RuntimeException e) {

            System.out.println(e +"\n\n"+ e.getClass().getSimpleName());
        }

        ShoppingCart shoppingCart = new ShoppingCart();

        shoppingCart.add("Chocolate");
        shoppingCart.add("Energy Drink");
        shoppingCart.add("Caramel Popcorn");

        for(String item:shoppingCart){

            System.out.println(item);
        }

        List<String> productNames = new ArrayList<>();

        productNames.add("Caramel Popcorn");
        productNames.add("Chocolate");
        productNames.add("Energy Drink");

        /*
        Anonymous Class: Where Lambdas Came From

        An anonymous class is a one-off implementation with no name, written right where it’s used.

        Before Java 8, this is how every Comparator, event listener, and callback was written.
        A lambda is the short form for the case where the interface has exactly one abstract method
        (a functional interface, which is what the @FunctionalInterface annotation marks):
        */
        Comparator<String> byLength = new Comparator<String>(){

            @Override
            public int compare(String a, String b){

                return Integer.compare(a.length(), b.length());
            }
        };

        productNames.sort(byLength);

        System.out.println(productNames);

        List<String> productNames2 = new ArrayList<>();

        productNames2.add("Caramel Popcorn");
        productNames2.add("Chocolate");
        productNames2.add("Energy Drink");

        /*
        This is the lambda implementation instead of anonymous class.

        An anonymous class is still needed when the interface has several abstract methods,
        or when you need fields or state inside the implementation.

        The capture rule: anonymous classes, local classes, and lambdas can use local variables from the surrounding method,
        but only if those variables are effectively final, meaning they’re never reassigned after initialization:

        String prefix = "ORD-";
        Runnable r = () -> System.out.println(prefix + "1");

        The reason: the variable is copied into the lambda or anonymous object. If the original could still change,
        the copy and the original would silently disagree. Java forbids the situation entirely.
        */
        Comparator<String> byLength2 = (a, b) -> Integer.compare(a.length(), b.length());

        productNames2.sort(byLength2);

        System.out.println(productNames2);
    }

}
