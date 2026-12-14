package com.javatutorial.functional_programming.method_reference;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/*
Method References:

1. The Idea: A Lambda That Only Calls One Method:
Many lambdas you've written do nothing except pass their input straight into an existing method:

p -> p.price()
s -> Integer.parseInt(s)
x -> System.out.println(x)
() -> new ArrayList<>()

A method reference is a shorter way to write exactly that, using "::":

Product::price
Integer::parseInt
System.out::println
ArrayList::new


A method reference is a lambda, written more compactly. It still needs a target type, and it still implements a functional interface.
The compiler simply works out the parameters for you.



The Target Type Chooses the Meaning:

As with lambdas, the target interface decides which method or constructor is used.
The parameter types of the interface's method pick the matching overload:

Supplier<List<String>> s = ArrayList::new;            // () -> new ArrayList<>()           (no-arg constructor)
Function<Integer, List<String>> f = ArrayList::new;   // n -> new ArrayList<>(n)           (int initialCapacity!)

The same text, ArrayList::new, selects a different constructor depending on the target. A Function passes one argument,
so Java looks for a one-argument constructor that fits the argument type. In the second line, the integer means initial capacity,
not "a list containing n." It's a subtle trap.



One Behavioral Difference: When the Receiver Is Evaluated

For a bound reference (expression::method), the expression before :: is evaluated once, when the reference is created.
If it's null, you get a NullPointerException immediately, on the creation line.

A lambda evaluates its body only when it's called:

Function<Product, String> a = p -> formatter.format(p);   // formatter is read each time apply() runs
Function<Product, String> b = formatter::format;          // formatter is read NOW, once

So these two aren't perfectly interchangeable. They fail at different moments if formatter is null.
*/

/*
Method Reference Challenge

Copy Product and your filter and map methods from the last lesson into this package (functional_interfaces), in a class named MethodRefLab,
and use the same five-product catalog.


Part 1: Convert and classify. In main, rewrite each lambda as a method reference, assigned to a variable of the given type.
In a comment next to each, name its kind (static, bound, unbound, or constructor). Then use each variable once and print the result.

Lambda                                  Variable Type                           How to use it

s -> Integer.parseInt(s)                Function<String, Integer>               .apply("42")
p -> p.name()                           Function<Product, String>               .apply( the first product )
x -> System.out.println(x)              Consumer<String>                        .accept("hello")
() -> new ArrayList<String>()           Supplier<List<String>>                  .get(), then print the result
(a, b) -> a.compareToIgnoreCase(b)      Comparator<String>                      .compare("apple", "BANANA")
s -> "ADMIN".equals(s)                  Predicate<String>                       .test("ADMIN")



Part 2: Sorting with key extractors. For each sort, sort a fresh copy of the catalog, then print map(sorted, Product::name):

1) by price, ascending (comparingDouble)

2) by category, then by name (comparing + thenComparing)

3) by stock, descending (comparingInt + reversed)



Part 3: Your own methods as references.

*Write public static boolean isPremium(Product p), which returns true if price > 500 and stock > 0.
Print map(filter(catalog, MethodRefLab::isPremium), Product::name).

*Create a class PriceFormatter with a private final String currency field, a constructor public PriceFormatter(String currency),
and a method public String format(Product p) that returns, for example, "Laptop: 1500.0 TRY".
Create new PriceFormatter("TRY") and print map(catalog, formatter::format).

*Create public record ProductLabel(String text) {}. Print map(map(catalog, Product::name), ProductLabel::new).
*/

public class MethodRefLab {


    public static void main(String[] args){

        List<Product> catalog1 = new ArrayList<>();

        catalog1.add(new Product("Laptop", "ELECTRONICS", 1500.0, 3));
        catalog1.add(new Product("Mouse", "ELECTRONICS", 25.0, 0));
        catalog1.add(new Product("Desk", "FURNITURE", 650.0, 10));
        catalog1.add(new Product("Chair", "FURNITURE", 120.0, 2));
        catalog1.add(new Product("Headphones", "ELECTRONICS", 200.0, 15));

        /*
        The Four Kinds:

        Kind                                                Syntax                                  Equivalent Lambda

        Static method                                       Integer::parseInt                       s -> Integer.parseInt(s)
        Bound instance method (a specific object)           System.out::println	                    x -> System.out.println(x)
        Unbound instance method (any object of a type)      String::length                          s -> s.length()
        Constructor                                         ArrayList::new                          () -> new ArrayList<>()


        The one that confuses people: bound vs. unbound.

        Bound (object::method): the object is fixed when the reference is created. Every argument goes to the method.
        System.out::println always prints to the same System.out; the argument becomes println's parameter.

        Unbound (Type::method): there's no object yet. The first argument becomes the object the method is called on.
        String::length used as a Function<String, Integer> means s -> s.length(): the input string itself is the receiver.
        */

        //We are directly calling Integer wrapper class' parseInt() method. So it is static. Also, String is input here.
        // s -> Integer.parseInt(s); (s is String.)
        //static
        Function<String, Integer> parseInteger = Integer::parseInt;
        System.out.println("Integer::parseInt= " + parseInteger.apply("42"));

        //Unbound
        //Look at Product::name. Here, Product is an input (left side of lambda). It equals "p -> p.name();" (p is Product instance).
        //In this case, it is unbound.
        Function<Product, String> getName = Product::name;
        //prints "Laptop"
        System.out.println("Product::name= "+getName.apply(catalog1.get(0)));

        //Bound
        //Look at "System.out::println". println is bounded to System.out (right side of lambda). This equals "s -> System.out.println(s);". So it is bound.
        Consumer<String> consumerPrint = System.out::println;
        //"System.out.println("hello")" is called here.
        consumerPrint.accept("hello");

        //"ArrayList::new" equals to "() -> new ArrayList<>();"
        //Constructor
        Supplier<List<String>> listSupplier = ArrayList::new;
        System.out.println("ArrayList::new= "+listSupplier.get());

        //Look at "String::compareToIgnoreCase;". This equals to "(a, b) -> a.compareToIgnoreCase(b);". String is input here (left side of lambda).
        //Unbound
        Comparator<String> comparator = String::compareToIgnoreCase;
        System.out.println("String::compareToIgnoreCase= "+comparator.compare("apple", "BANANA"));

        //Look at "ADMIN::equals". This equals to "s -> ADMIN.equals(s);" "ADMIN" is a String instance here and "equals" is bound to an instance.
        //"ADMIN" is also on right side of the lambda. So it is Bound.
        //Bound
        Predicate<String> predicator = "ADMIN"::equals;
        System.out.println("\"ADMIN\"::equals= "+predicator.test("ADMIN"));


        //This is a good recall for Comparator usage.
        //by price, ascending (comparingDouble)
        catalog1.sort(Comparator.comparingDouble(Product::price));
        //"Product::name" equals to "p -> p.name();". It is passed to map function as lambda.
        System.out.println("Comparator.comparingDouble(Product::price)= "+map(catalog1, Product::name));


        /*
        You can also copy lists like this:

        List<Product> byPrice = new ArrayList<>(catalog);
        byPrice.sort(Comparator.comparingDouble(Product::price));
        */
        List<Product> catalog2 = new ArrayList<>();

        catalog2.add(new Product("Laptop", "ELECTRONICS", 1500.0, 3));
        catalog2.add(new Product("Mouse", "ELECTRONICS", 25.0, 0));
        catalog2.add(new Product("Desk", "FURNITURE", 650.0, 10));
        catalog2.add(new Product("Chair", "FURNITURE", 120.0, 2));
        catalog2.add(new Product("Headphones", "ELECTRONICS", 200.0, 15));

        //by category, then by name (comparing + thenComparing)
        catalog2.sort(Comparator.comparing(Product::category).thenComparing(Product::name));
        //"Product::name" equals to "p -> p.name();". It is passed to map function as lambda.
        System.out.println("Comparator.comparing(Product::category).thenComparing(Product::name)= "+ map(catalog2, Product::name));


        List<Product> catalog3 = new ArrayList<>();

        catalog3.add(new Product("Laptop", "ELECTRONICS", 1500.0, 3));
        catalog3.add(new Product("Mouse", "ELECTRONICS", 25.0, 0));
        catalog3.add(new Product("Desk", "FURNITURE", 650.0, 10));
        catalog3.add(new Product("Chair", "FURNITURE", 120.0, 2));
        catalog3.add(new Product("Headphones", "ELECTRONICS", 200.0, 15));

        //by stock, descending (comparingInt + reversed)
        catalog3.sort(Comparator.comparingInt(Product::stock).reversed());
        //"Product::name" equals to "p -> p.name();". It is passed to map function as lambda.
        System.out.println("Comparator.comparingInt(Product::stock).reversed()= "+ map(catalog3, Product::name));



        //Your own methods as references:

        //Static
        //Look at "MethodRefLab::isPremium". isPremium is a static method. You can pass your own method references as well.
        System.out.println(map(filter(catalog1, MethodRefLab::isPremium), Product::name));


        //Bound
        PriceFormatter priceFormatter = new PriceFormatter("TRY");
        //"priceFormatter::format" equals to p -> priceFormatter.format(p);
        System.out.println("map(catalog, priceFormatter::format)= " + map(catalog1, priceFormatter::format));


        //It first returns a list of Product instances' names, then creates a list of ProductLabel instances from each Products' name
        // -then returns the list. It seems ProductLabel record Overrides @toString.
        System.out.println(map(map(catalog1, Product::name), ProductLabel::new));

    }


    public static <T> List<T> filter(List<T> items, Predicate<? super T> condition){

        List<T> returnList = new ArrayList<>();

        for(T item: items){

            //.test is for predicates for executing their lambdas
            if(condition.test(item)){

                returnList.add(item);
            }
        }

        return returnList;
    }

    public static <T,R> List<R> map(List<T> items, Function<? super T, ? extends R> mapper){

        List<R> returnList = new ArrayList<>();

        for(T item: items){

            //.apply is for functions for executing their lambdas
            returnList.add(mapper.apply(item));
        }

        return returnList;
    }

    public static boolean isPremium(Product p){

        if((p.price() > 500) && (p.stock() > 0)){

            return true;
        }

        return false;
    }
}
