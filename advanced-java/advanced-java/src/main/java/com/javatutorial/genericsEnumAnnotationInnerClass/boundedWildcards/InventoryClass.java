package com.javatutorial.genericsEnumAnnotationInnerClass.boundedWildcards;

import java.util.ArrayList;
import java.util.List;

/*
Create a utility class InventoryClass. Use the full utility class pattern: final class, private constructor, static methods.

Part 1: Producer (extends)

Write public static double sumAll(List<? extends Number> numbers).
Return the sum of all elements, using .doubleValue().

Part 2: Consumer (super)

Write public static void addDefaultStock(List<? super Integer> target).
Add the integers 10, 20, and 30 to target.

Part 3: Prove it in main

Create a List<Integer> of stock counts (5, 15, 25) and a List<Double> of prices (19.99, 5.01). Call sumAll on both and print the results.
Create three empty lists: a List<Integer>, a List<Number>, and a List<Object>. Call addDefaultStock on all three, then print them.
Use new ArrayList<>() for all lists. (Lists from List.of(...) are immutable and would throw UnsupportedOperationException on add.)

Part 4: Predict the compiler. For each line below, predict compiles or error, and give a one-line reason. Then test each one in IntelliJ.

// a) in main
List<Number> a = new ArrayList<Integer>();

// b) in main
List<? extends Number> b = new ArrayList<Integer>();

// c) inside sumAll
numbers.add(5);

// d) inside addDefaultStock
Integer first = target.get(0);

// e) inside addDefaultStock
Object first = target.get(0);

// f) in main
addDefaultStock(new ArrayList<Double>());
*/


/*
PECS: The Rule to Memorize

Producer extends, Consumer super. Look at it from the method’s point of view:

If the parameter produces values for you to read, use ? extends T.
If the parameter consumes values you put into it, use ? super T.
If it does both, use plain T with no wildcard.
*/
public final class InventoryClass {

    private InventoryClass(){

    }
    /*
    List<? extends Number>: upper bound. “A list of some subtype of Number.”:
    *Accepts List<Integer>, List<Double>, List<Long>, and List<Number>

    *You can read an element as a Number: whatever the real type is, it’s at least a Number.

    *You can't add anything (except null). The compiler doesn’t know which subtype it is. It could be a List<Double>,
    so adding an Integer would pollute it. The compiler refuses all adds.
    */
    //producer -> extends (we will read elements from it)
    public static double sumAll(List<? extends  Number> numbers){

        double sum = 0.0;

        //The compiler doesn’t know which subtype the list is. It could be a List<Double>,
        //so adding an Integer would pollute it. The compiler refuses all adds. This line gives error.
        //numbers.add(5);

        for(Number number: numbers){

            sum += number.doubleValue();
        }

        return sum;
    }

    /*
    List<? super Integer>: lower bound. “A list of some supertype of Integer.”:
    *Accepts List<Integer>, List<Number>, and List<Object>.

    *You can add an Integer. Every possible list here can safely hold one.

    *You can't read as Integer. It could be a List<Object> holding "hello". You only get Object back.
    */
    //consumer -> super (We will add elements to it)
    public static void addDefaultStock(List<? super Integer> target){


        //This compiles but the list needs to have elements inside it, not an empty list!
        //Object first = target.get(0);

        //There could be performed autoboxing here but I wanted to precise type declaration.
        Integer number1 = 10;
        Integer number2 = 20;
        Integer number3 = 30;

        target.add(number1);
        target.add(number2);
        target.add(number3);
    }

    public static void main(String[] args){

        List<Integer> stockCounts = new ArrayList<>();

        stockCounts.add(5);
        stockCounts.add(15);
        stockCounts.add(25);

        List<Double> prices = new ArrayList<>();

        prices.add(19.99);
        prices.add(5.01);

        System.out.println(InventoryClass.sumAll(stockCounts));
        System.out.println(InventoryClass.sumAll(prices));

        List<Integer> emptyList1 = new ArrayList<>();
        List<Number> emptyList2 = new ArrayList<>();
        List<Object> emptyList3 = new ArrayList<>();

        //This is for experiment
        //List<Integer> emptyList4 = new ArrayList<>();
        //emptyList4.add(11);
        //InventoryClass.addDefaultStock(emptyList4);

        InventoryClass.addDefaultStock(emptyList1);
        InventoryClass.addDefaultStock(emptyList2);
        InventoryClass.addDefaultStock(emptyList3);

        System.out.println(emptyList1);
        System.out.println(emptyList2);
        System.out.println(emptyList3);
        //System.out.println(emptyList4);

        //Integer is a subclass of Number. So surely a List<Integer> is a List<Number>?
        //In Java, List<Integer> and List<Number> are completely unrelated types, even though Integer extends Number. This is called invariance.
        //List<Number> a = new ArrayList<Integer>();

        //List<? extends Number> b = new ArrayList<Integer>();

        //Double is not a parent of Integer.
        //addDefaultStock(new ArrayList<Double>());
    }
}
