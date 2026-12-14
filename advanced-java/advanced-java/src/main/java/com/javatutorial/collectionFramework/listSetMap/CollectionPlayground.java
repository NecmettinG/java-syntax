package com.javatutorial.collectionFramework.listSetMap;

import java.util.*;


/*
Let's simulate raw data processing for an e-commerce inventory.

Create a class named CollectionPlayground. Write everything inside the main method.
(You will need to import java.util.List, java.util.ArrayList, java.util.Set, java.util.HashSet, java.util.Map,
and java.util.HashMap at the top of your file).


Part 1: The List

*Create a List of Strings named cart. Use ArrayList.

*.add() the following items in this exact order: "Laptop", "Mouse", "Keyboard", "Mouse".

*Print the List. (You can just System.out.println(cart);). Notice it keeps your exact order and keeps the duplicate "Mouse".


Part 2: The Set

*Create a Set of Strings named uniqueProducts. Use HashSet.

*.add() the exact same four items: "Laptop", "Mouse", "Keyboard", "Mouse".

*Print the Set. Notice the duplicate "Mouse" vanishes, and the order might be completely scrambled!


Part 3: The Map

*Create a Map where the Key is a String and the Value is an Integer. Name it stock. Use HashMap.

*.put() "Laptop" with a value of 10.

*.put() "Mouse" with a value of 50.

*Print the Map.

*(Bonus Proof): Print just the Mouse stock using .get("Mouse").
*/

public class CollectionPlayground {

    public static void main(String[] args){

        //"<>" in the collection declaration is called "generics".
        /*
        Tying back to our OOP lessons, the absolute standard in Java backend development is to declare the Interface on the left side of the equals sign,
        and the Concrete Class on the right.
        */
        /*

        List (Python equivalent: list):

        The Contract: Ordered, allows duplicates.

        The Go-To Implementation: ArrayList (Under the hood, it's an array that automatically resizes itself when it gets full).
        */
        List<String> cart = new ArrayList<>();

        cart.add("Laptop");
        cart.add("Mouse");
        cart.add("Keyboard");
        cart.add("Mouse");

        System.out.println(cart);
        System.out.println(cart.get(1));


        /*
        Set (Python equivalent: set)

        The Contract: Unordered, no duplicates allowed.

        The Go-To Implementation: HashSet (Extremely fast lookups).

        Backend Context: Perfect for storing a list of unique roles for a Spring Security User (e.g., ROLE_USER, ROLE_ADMIN).
        If you try to add a duplicate, it just silently ignores it.
        */
        Set<String> uniqueProducts = new HashSet<>();

        uniqueProducts.add("Laptop");
        uniqueProducts.add("Mouse");
        uniqueProducts.add("Keyboard");
        uniqueProducts.add("Mouse");

        System.out.println(uniqueProducts);

        /*
        Map (Python equivalent: dict / Dictionary)

        The Contract: Key-Value pairs. Keys must be unique, values can be duplicates.
        (Note: Map doesn't technically inherit from the main Collection interface, but it's part of the framework).

        The Go-To Implementation: HashMap.

        Syntax: You must provide TWO Generics inside the brackets—one for the Key, one for the Value.
        */
        Map<String, Integer> stock = new HashMap<>();

        stock.put("Laptop", 10);
        stock.put("Mouse", 50);

        System.out.println(stock);

        System.out.println(stock.get("Mouse"));
    }
}
