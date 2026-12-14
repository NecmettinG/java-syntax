package com.javatutorial.functional_programming.functional_interfaces;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/*
1) The Built-In Functional Interfaces:

Java offers built-in functional interfaces so we don't need to write our own interface with @FunctionalInterface.

Since almost every lambda fits one of a few shapes, Java standardized them. Learn the four core ones,
and you can read nearly every lambda-accepting signature in the JDK and in Spring.



2) The Core Four:

Interface           Method                  Shape               Think of it as

Predicate<T>        boolean test(T t)       T → boolean         a condition

Function<T, R>      R apply(T t)            T → R               a transformation

Supplier<T>         T get()                 nothing → T         a factory / lazy value

Consumer<T>         void accept(T t)        T → nothing         an action / side effect

Syntax:

Predicate<Product> inStock   = p -> p.stock() > 0;
Function<Product, String> label = p -> p.name() + " ($" + p.price() + ")";
Supplier<List<String>> newList = () -> new ArrayList<>();
Consumer<Product> printer    = p -> System.out.println(p.name());

inStock.test(laptop);    // you call the lambda by its method name...
label.apply(laptop);
newList.get();
printer.accept(laptop);



3. The Two-Argument and Same-Type Variants:

Interface               Method                          Shape

BiPredicate<T, U>       boolean test(T t, U u)          (T, U) → boolean

BiFunction<T, U, R>     R apply(T t, U u)               (T, U) → R

BiConsumer<T, U>        void accept(T t, U u)           (T, U) → nothing

UnaryOperator<T>        T apply(T t)                    T → T (a Function<T, T>)

BinaryOperator<T>       T apply(T t1, T t2)             (T, T) → T

There's no BiSupplier, because a supplier takes no arguments.



4. Primitive Specializations: Avoiding Boxing:

Function<Integer, Integer> boxes and unboxes on every call, the same cost as the Integer counters in the access-log challenge.
For primitives, the JDK provides versions that work on primitive types directly:

Boxed                                   Primitive version

Predicate<Integer>                      IntPredicate — boolean test(int value)

Function<Integer, Integer>              IntUnaryOperator — int applyAsInt(int operand)

Function<T, Integer>                    ToIntFunction<T> — int applyAsInt(T value)

Supplier<Integer>                       IntSupplier — int getAsInt()

Consumer<Integer>                       IntConsumer — void accept(int value)

The same families exist for long and double (DoublePredicate, ToDoubleFunction<T>, DoubleUnaryOperator, and so on).
In hot code, such as code applied millions of times, prefer the primitive versions.



5. Composition: Built-In Combinators:

The built-in interfaces come with default methods for combining lambdas. That's a big reason to use them instead of your own interfaces.
You usually pass them as method arguments!

*Predicates:

inStock.and(isElectronics)        // both must be true
inStock.or(isExpensive)           // either one
isExpensive.negate()              // the opposite
Predicate.not(inStock)            // static version of negate(); reads well at call sites


*Functions:

f.andThen(g)    // first f, then g:   g(f(x))
f.compose(g)    // first g, then f:   f(g(x))
Function.identity()   // returns its input unchanged: x -> x

andThen reads in execution order. compose reads like math notation, where f.compose(g) means f∘g. Mixing them up is a classic bug.


*Consumers:

printer.andThen(stockWarning)   // run printer, then stockWarning, on the same input


PECS in the wild. Here are the real signatures:

default Predicate<T> and(Predicate<? super T> other)
default <V> Function<T, V> andThen(Function<? super R, ? extends V> after)

A Predicate consumes its input, so it's ? super T. A Function's result is produced, so it's ? extends V.
The wildcards module explains every one of these signatures.



6. Supplier and Laziness:

A Supplier lets you delay a computation until it's actually needed, or skip it entirely:

//log is a method's you created name. It is not built in. It can be anything!
// Eager: buildReport() runs BEFORE the method is even called, whether it's needed or not
log(verbose, buildReport());

// Lazy: the method decides whether to call get(); if it doesn't, buildReport() never runs
log(verbose, () -> buildReport());



7. Two Everyday JDK APIs That Take These Interfaces:

list.forEach(p -> System.out.println(p));                 // Iterable.forEach(Consumer<? super T>)
map.forEach((key, value) -> System.out.println(key + "=" + value));   // Map.forEach(BiConsumer)


Map.computeIfAbsent(key, Function) is the standard grouping idiom. If the key is missing, it calls the function to create the value, stores it,
and returns it. If the key is present, it returns the existing value:

Map<String, List<String>> byCategory = new HashMap<>();
byCategory.computeIfAbsent("ELECTRONICS", key -> new ArrayList<>()).add("Laptop");
// first call: creates the list, stores it, returns it → "Laptop" is added
// next calls with the same key: return the SAME list → items accumulate

That replaces the clumsy if (!map.containsKey(k)) { map.put(k, new ArrayList<>()); } map.get(k).add(v);.


Suggestions for projects: You can use these built-in functional interfaces because they are compatible with every JDK and Spring API.
But you can write your own functional interfaces if you need to stick to Domain Driven Design!
*/

/*
Functional Interfaces Challenge:

In a class FunctionalLab, build this catalog with Products in main:

name	    category	    price	    stock

Laptop	    ELECTRONICS	    1500.0	    3
Mouse	    ELECTRONICS	    25.0	    0
Desk	    FURNITURE	    650.0	    10
Chair	    FURNITURE	    120.0	    2
Headphones  ELECTRONICS	    200.0	    15

All helper methods below are public static in FunctionalLab.



Part 1: Predicate

Write "public static <T> List<T> filter(List<T> items, Predicate<? super T> condition)". It returns a new ArrayList of the matching items.

Define "inStock (stock > 0)", "isExpensive (price > 500)", and "isElectronics" (category equals "ELECTRONICS").

Print the names of the products matching each of these:
    *inStock.and(isElectronics)
    *isElectronics.or(isExpensive)
    *Predicate.not(inStock)
    *isExpensive.negate()



Part 2: Function

Write "public static <T, R> List<R> map(List<T> items, Function<? super T, ? extends R> mapper)".
It returns a new ArrayList with mapper applied to every item.

Define:
    *Function<Product, String> toLabel: "Laptop ($1500.0)"
    *Function<Product, Double> priceOf: the product's price
    *Function<Double, Double> withTax: multiplies by 1.20

Print "map(catalog, toLabel)", and "map(catalog, priceOf.andThen(withTax))".



Part 3: Consumer

Define "Consumer<Product> printer", which prints the label (reuse toLabel), and "Consumer<Product> lowStockWarning", which prints-
" ⚠ LOW STOCK: <name>" if stock is below 5.

Run "catalog.forEach(printer.andThen(lowStockWarning));"



Part 4: Supplier and laziness

Write "public static String buildReport()", which prints "Computing report..." and returns "Full report: 5 products".

Write "public static String describeEager(boolean verbose, String details)", which returns details if verbose, otherwise "Summary only".

Write "public static String describeLazy(boolean verbose, Supplier<String> details)", which returns "details.get()" if verbose,
otherwise "Summary only".

Call and print:
    1)describeEager(false, buildReport())
    2)describeLazy(false, () -> buildReport())
    3)describeLazy(true, () -> buildReport())

Count how many times "Computing report..." appears, and from which calls.



Part 5: Grouping with computeIfAbsent

Build a "Map<String, List<String>> namesByCategory" by looping over the catalog with
"computeIfAbsent(category, key -> new ArrayList<>()).add(name)".

Print it with "namesByCategory.forEach((category, names) -> System.out.println(category + " -> " + names));"



Part 6: Predictions. Answer both before running.

a) What do these two lines print?

Function<Double, Double> addTen = x -> x + 10;
Function<Double, Double> doubleIt = x -> x * 2;

System.out.println(addTen.andThen(doubleIt).apply(5.0));
System.out.println(addTen.compose(doubleIt).apply(5.0));

Answer:
30.0
20.0

b) Does this compile with your Part 1 filter signature?

Predicate<Object> notNull = o -> o != null;
filter(catalog, notNull);

And would it still compile if the signature were filter(List<T> items, Predicate<T> condition), without the wildcard?

Answer:
The compiler doesn't see "two types for T." It works out T from the list: List<Product> is invariant, so T must be exactly Product.
Then it checks the predicate: is Predicate<Object> a Predicate<? super Product>? Yes, because Object is a supertype of Product.

filter only ever calls condition.test(item) with a Product. A predicate that can test any Object can certainly test a Product.
That's PECS: the predicate consumes Ts, so it's ? super T.

Without the wildcard, Predicate<T> must be exactly Predicate<Product>. Now T has two conflicting requirements:
Product from the list and Object from the predicate. This will throw an error.
*/

public class FunctionalLab {

    public static void main(String[] args){

        List<Product> catalog = new ArrayList<>();

        catalog.add(new Product("Laptop", "ELECTRONICS", 1500.0, 3));
        catalog.add(new Product("Mouse", "ELECTRONICS", 25.0, 0));
        catalog.add(new Product("Desk", "FURNITURE", 650.0, 10));
        catalog.add(new Product("Chair", "FURNITURE", 120.0, 2));
        catalog.add(new Product("Headphones", "ELECTRONICS", 200.0, 15));

        //Predicates (conditions, return boolean)
        Predicate<Product> inStock = p -> p.stock() > 0;
        Predicate<Product> isExpensive = p -> p.price() > 500.0;
        Predicate<Product> isElectronics = p -> p.category().equals("ELECTRONICS");

        //Predicate compositions (Combining lambdas):
        System.out.println("inStock.and(isElectronics): " + filter(catalog, inStock.and(isElectronics)));
        System.out.println("isElectronics.or(isExpensive): " + filter(catalog, isElectronics.or(isExpensive)));
        System.out.println("Predicate.not(inStock): " + filter(catalog, Predicate.not(inStock)));
        System.out.println("isExpensive.negate(): " + filter(catalog, isExpensive.negate()));


        //Functions (transformations, return second data type in generics.)
        Function<Product, String> toLabel = p ->  p.name() + "($" + p.price() + ")";
        Function<Product, Double> priceOf = p -> p.price();
        Function<Double, Double> withTax = p -> p * 1.20;


        System.out.println("map(catalog, toLabel): " + map(catalog, toLabel));
        //Function compositions (Combining lambdas):
        System.out.println("map(catalog, priceOf.andThen(withTax)): " + map(catalog, priceOf.andThen(withTax)));


        //Consumers (actions / side effects, return void.)
        Consumer<Product> printer = p -> System.out.println(p.name() + "($" + p.price() + ")");
        Consumer<Product> lowStockWarning = p -> {

            if(p.stock() < 5){

                System.out.println("  ⚠ LOW STOCK: "+ p.name());
            }
        };

        //Consumer compositions (Combining lambdas):
        //Consumers also have .andThen() just like Functions.
        catalog.forEach(printer.andThen(lowStockWarning)); // run printer, then stockWarning, on the same input (Product instances).


        //"Computing Report..." appears 2 times due to describeEager and describeLazy with true verbose (true verbose calls buildReport()).
        //describeEager directly calls buildReport before executing itself.

        /*describeLazy with true verbose first executes it's if block. buildReport is executed when details.get() is called.
        It'll first execute printing "Computing Report...", then returns "Full report: 5 products" and it will also printed in main block.
        We are simply waiting return value from buildReport for printing "Full report: 5 products".
        */
        System.out.println("describeEager(false, buildReport()): " + describeEager(false, buildReport()));
        System.out.println("describeLazy(false, () -> buildReport()): " + describeLazy(false, () -> buildReport()));
        System.out.println("describeLazy(true, () -> buildReport()): " + describeLazy(true, () -> buildReport()));



        Map<String, List<String>> namesByCategory = new HashMap<>();

        for(Product product: catalog){

            /*Map.computeIfAbsent(key, Function) is the standard grouping idiom. If the key is missing, it calls the function to create the value,
            stores it, and returns it. If the key is present, it returns the existing value:*/
            namesByCategory.computeIfAbsent(product.category(), key -> new ArrayList<>()).add(product.name());
            // first call: creates the list, stores it, returns it → product.name() is added
            // next calls with the same key: return the SAME list → items accumulate.
        }

        //forEach fetches all keys and their values. We are printing them using lambda.
        namesByCategory.forEach((category, names) -> System.out.println(category + " -> " + names)); // Map.forEach(BiConsumer)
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

    public static String buildReport(){

        System.out.println("Computing Report...");

        return "Full report: 5 products";
    }

    public static String describeEager(boolean verbose, String details){

        if(verbose){
            return details;
        }

        return "Summary only";
    }

    public static String describeLazy(boolean verbose, Supplier<String> details){

        if(verbose){

            //.get is for suppliers for executing their lambdas
            return details.get();
        }

        return "Summary only";
    }

}
