package com.javatutorial.collectionFramework.comparableComparator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/*
Create a class named ProductStore.

Step 2: The Main Execution

*In the main method of ProductStore:

*Create a List<Product> named catalog using ArrayList.

*Add these three products:

*new Product("Laptop", 1200.0)

*new Product("Mouse", 25.0)

*new Product("Monitor", 300.0)

*Sort the list using Java's built-in tool: Collections.sort(catalog);.

*Print the catalog. (Because Product implements Comparable by price, it will automatically sort from cheapest to most expensive!).

*Bonus/Comparator Test: Sort them in reverse price order using a Comparator lambda: catalog.sort((p1, p2) -> Double.compare(p2.price, p1.price));
and print it again.
*/

public class ProductStore {

    public static void main(String[] args){

        List<Product> catalog = new ArrayList<>();

        catalog.add(new Product("Laptop", 1200.0));
        catalog.add(new Product("Mouse", 25.0));
        catalog.add(new Product("Monitor", 300.0));

        // 1. Natural Sorting (Comparable - Cheapest to Most Expensive)
        Collections.sort(catalog);

        System.out.println(catalog);

        // 2. Comparator: Reverse Price (Most Expensive to Cheapest)
        // By swapping p1 and p2 around, we invert the natural order
        //It seems it is only swapping elements when .compare returns positive integer.
        //This is comparator lambda by the way.
        catalog.sort((p1, p2) -> Double.compare(p2.price, p1.price));
        System.out.println("Comparator (Price Descending):  " + catalog);


        /*
        Comparator (External Strategies):

        What happens when you need to sort products by price sometimes, and by name other times? You cannot change the Comparable method every time.
        Instead, you use a Comparator.

        The Contract: A Comparator is a separate rulebook (often written as a lambda expression) that you pass directly into a sorting method.

        The Method: Overrides compare(T o1, T o2).

        Backend Context: In modern Java (Java 8+), sorting collections using a Comparator is a clean one-liner using helper methods like -
        Comparator.comparing().
        */
        // 3. Comparator: Alphabetical by Name using Java's built-in helper
        catalog.sort(Comparator.comparing(p -> p.name));
        System.out.println("Comparator (Alphabetical Name): " + catalog);

    }
}
