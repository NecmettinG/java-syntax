package com.javatutorial.functional_programming.streams;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/*
The Stream API

1. You've Already Built the Core of It

In the last two lessons you wrote these by hand:

public static <T> List<T> filter(List<T> items, Predicate<? super T> condition)
public static <T, R> List<R> map(List<T> items, Function<? super T, ? extends R> mapper)

and you chained them: map(filter(catalog, MethodRefLab::isPremium), Product::name). That works, but it reads inside-out,
each step builds a whole new ArrayList, and you'd need a new helper for every operation (sorting, counting, grouping...).

The Stream API is the JDK's complete version of this idea, written as a left-to-right pipeline:

List<String> premium = catalog.stream()
        .filter(MethodRefLab::isPremium)
        .map(Product::name)
        .toList();



2. The Shape of Every Stream Pipeline

source  →  intermediate operations (0 or more)  →  ONE terminal operation


Source: where elements come from:

catalog.stream()                     // any Collection
Stream.of("a", "b", "c")             // fixed values
Arrays.stream(array)                 // an array
IntStream.range(0, 10)               // 0, 1, ..., 9 (end exclusive)
map.entrySet().stream()              // a Map's entries
Files.lines(path)                    // lines of a file, lazily; use try-with-resources (it holds a file handle)


Intermediate operations return a new Stream, so they chain. They're lazy: they only describe work.

Terminal operation produces a result (a list, a number, a map...) or a side effect, and triggers the whole pipeline.
Without a terminal operation, nothing runs at all.

Important: A stream never modifies its source. Compare that with list.sort(...), which rearranged your catalog1 last lesson.
catalog.stream().sorted(...).toList() returns a new sorted list and leaves catalog untouched.



3. Intermediate Operations

Operation                                       Takes                                       Does

filter(Predicate<? super T>)                    condition                                   keeps matching elements

map(Function<? super T, ? extends R>)           transformation                              converts each element: Stream<T> → Stream<R>

sorted() / sorted(Comparator)                   — / comparator                              natural order / custom order

distinct()                                      —                                           removes duplicates (uses equals)

limit(n) / skip(n)                              count                                       keep the first n / drop the first n

peek(Consumer)                                  action                                      runs an action on each element as it passes (for debugging)

mapToDouble(ToDoubleFunction) / mapToInt(...)   primitive extractor                         converts to a primitive stream (section 6)

flatMap(Function<T, Stream<R>>)                 element → stream                            flattens: each element becomes 0..n elements


flatMap example: a list of orders, each with a list of item names, becomes one flat stream of all item names:
orders.stream().flatMap(o -> o.items().stream()).

Every one of these takes a functional interface from the last lesson, with exactly the PECS signatures you studied.



4. Laziness: Elements Flow One at a Time

A stream does not run filter over the whole list, then map over the whole result.
Each element travels through the entire pipeline before the next one starts:

Laptop → filter → map → collected
Mouse  → filter ✗ (dropped; map never sees it)
Desk   → filter → map → collected
...

That enables short-circuiting. With limit(2), once two elements have reached the end, the stream stops pulling from the source.
The rest are never filtered or mapped.
That's how Files.lines(hugeFile).filter(...).findFirst() can find a match in a 50 GB log without reading the rest of it.



5. Two Rules That Trip People Up

Single use. Once a terminal operation has run, the stream is spent:

Stream<Product> s = catalog.stream();
s.count();
s.count();   // IllegalStateException: stream has already been operated upon or closed

Store the source (the list), not the stream, and call .stream() again whenever you need one.


No side effects in the lambdas. Lambdas in a pipeline should compute from their input. They shouldn't modify outside state:

List<String> names = new ArrayList<>();
catalog.stream().forEach(p -> names.add(p.name()));   // ❌ works, but fights the design
List<String> names = catalog.stream().map(Product::name).toList();   // ✅

Important: The first version mutates shared state from inside a lambda. With a parallel stream (parallelStream()),
several threads would call names.add simultaneously on a non-thread-safe ArrayList, which is the race condition.
Also, never modify the source collection while a stream over it is running.



6. Terminal Operations

Collecting and acting:

.toList()                // Java 16+: returns an UNMODIFIABLE list (add() throws)
.collect(Collectors.toList())   // older style: in practice a modifiable ArrayList (not guaranteed)
.forEach(Consumer)       // side effect per element (printing is fine)
.count()                 // long


Questions (short-circuiting):

.anyMatch(Predicate)     // true if at least one matches: stops at the first match
.allMatch(Predicate)     // true if all match: stops at the first failure
.noneMatch(Predicate)    // true if none match
.findFirst()             // the first element, wrapped in an Optional (next sub-topic)
.min(Comparator) / .max(Comparator)   // also wrapped in Optional


Primitive streams (IntStream, DoubleStream, LongStream) avoid boxing and add numeric terminals:

double total = catalog.stream().mapToDouble(Product::price).sum();
OptionalDouble avg = catalog.stream().mapToDouble(Product::price).average();
double avgOrZero = avg.orElse(0.0);

average() returns an OptionalDouble, not a double.
The stream might be empty, and the average of nothing is undefined. .orElse(0.0) says "use this value if there's no result."
Optional is the next sub-topic; for now, .orElse(default) is all you need.



7. reduce: Combining Everything Into One Value

double total = catalog.stream()
        .map(Product::price)
        .reduce(0.0, (a, b) -> a + b);   // or: .reduce(0.0, Double::sum)

*0.0 is the identity, the starting value. It's also the result for an empty stream.
It must be neutral for the operation: 0 for addition, 1 for multiplication, "" for concatenation.

*The BinaryOperator combines the running result with the next element: ((0.0 + 1500) + 25) + 650....

*It must be associative, so the grouping doesn't change the result: (a + b) + c == a + (b + c).
Parallel streams split the work and combine partial results in any grouping.


For plain sums, mapToDouble(...).sum() is clearer and avoids boxing. reduce is the general tool behind sum, count, min, and max.
Use it when no specialized operation exists.



8. Collectors: Building Results

collect(...) takes a Collector, a recipe for assembling the result. The java.util.stream.Collectors class provides them:

Collectors.toList() / toSet()
Collectors.joining(", ")                          // Strings → "Laptop, Mouse, Desk"
Collectors.toMap(Product::name, Product::price)   // Map<String, Double>


toMap and duplicate keys: if two elements produce the same key, toMap throws IllegalStateException: Duplicate key ....
Java refuses to guess which value should win. A third argument, a merge function, resolves the conflict:

Collectors.toMap(Product::category, Product::name, (first, second) -> first + ", " + second)


Grouping, which replaces your whole computeIfAbsent loop from two lessons ago:

Map<String, List<Product>> byCategory =
        catalog.stream().collect(Collectors.groupingBy(Product::category));


Downstream collectors decide what each group becomes, instead of a List<Product>:

Collectors.groupingBy(Product::category, Collectors.counting())                            // Map<String, Long>
Collectors.groupingBy(Product::category, Collectors.mapping(Product::name, Collectors.toList()))  // Map<String, List<String>>
Collectors.groupingBy(Product::category, Collectors.summingDouble(Product::price))         // Map<String, Double>
Collectors.groupingBy(Product::category, Collectors.averagingDouble(Product::price))       // Map<String, Double>


Partitioning splits into exactly two groups, by a predicate:

Map<Boolean, List<Product>> split =
        catalog.stream().collect(Collectors.partitioningBy(p -> p.stock() < 5));
// {false=[...], true=[...]}

Important: partitioningBy accepts the same downstream collectors as groupingBy.


Note that groupingBy returns a HashMap, so the key order isn't guaranteed.
For sorted keys: groupingBy(Product::category, TreeMap::new, Collectors.toList()). That's a constructor reference serving as a Supplier of the map.



9. Streams in Spring Boot, and When Not to Use Them

The most common stream in a Spring service converts entities to DTOs:

return orderRepository.findAll().stream()
        .map(OrderDto::from)
        .toList();

Prefer a plain loop when you need to break early with complex conditions, update several variables at once, or handle checked exceptions.
Lambdas can't throw them, so file or network work inside map gets awkward fast. Streams are a tool for readability, not a requirement.
*/

/*
Stream API Challenge

Copy Product, create a class StreamLab, and use the same five-product catalog from the last two lessons.
Don't write any for loops in this challenge; every result should come from a stream.
Since streams never modify the source, you only need one catalog list.


Part 1: filter, map, sorted, limit. Print:

1) The names of in-stock electronics. (Compare with your Functional Interfaces result.)
2) All names sorted by price, descending.
3) The names of the 2 most expensive in-stock products.
4) The catalog's names in original order after the three pipelines above, to prove the source wasn't modified.



Part 2: Numbers and reduce. First, work out by hand the total inventory value (the sum of price × stock over all products). Then print:

1) The total inventory value, using mapToDouble(...).sum().
2) The same total, using map(...) and reduce(0.0, Double::sum).
3) The average price of electronics, using average().orElse(0.0).
4) How many products have stock below 5, using count().
5) Three answers: anyMatch (is any product out of stock?), allMatch (are all prices above 10?), noneMatch (is no price above 2000?).



Part 3: Collectors. Print:

1) All names in one string, joined with ", ".
2) groupingBy(Product::category), then the version with mapping(Product::name, toList()).
3) Product count per category (counting()).
4) Inventory value per category (summingDouble, with price × stock).
5) partitioningBy(p -> p.stock() < 5) with names only (mapping).
6) toMap(Product::name, Product::price).
*/

public class StreamLab {

    public static void main(String[] args){


        List<Product> catalog = new ArrayList<>();

        catalog.add(new Product("Laptop", "ELECTRONICS", 1500.0, 3));
        catalog.add(new Product("Mouse", "ELECTRONICS", 25.0, 0));
        catalog.add(new Product("Desk", "FURNITURE", 650.0, 10));
        catalog.add(new Product("Chair", "FURNITURE", 120.0, 2));
        catalog.add(new Product("Headphones", "ELECTRONICS", 200.0, 15));

        //Part 1:

        //"catalog.stream().collect(Collectors.partitioningBy(product -> product.stock() > 0)).get(true)" can also be used here.
        System.out.println("The names of in-stock electronics: "+catalog.stream().filter(p -> p.stock() > 0).filter(p -> p.category().equals("ELECTRONICS")).map(Product::name).toList());

        //we can write "Comparator.comparingDouble(Product::price).reversed()" instead of (p1, p2) -> Double.compare(p2.price(), p1.price()) in .sorted().
        System.out.println("All names sorted by price, descending: "+ catalog.stream().sorted((p1, p2) -> Double.compare(p2.price(), p1.price())).map(Product::name).toList());

        System.out.println("The names of the 2 most expensive in-stock products: "+ catalog.stream().filter(p -> p.stock() > 0).sorted((p1, p2) -> Double.compare(p2.price(), p1.price())).limit(2).map(Product::name).toList());

        //prove the source wasn't modified
        //toList() returns unmodifiable list. map(Product::name) returns another stream so you have to turn it into list.
        System.out.println("The catalog's names in original order after the three pipelines above: "+ catalog.stream().map(Product::name).toList());


        //Part 2:

        //Total inventory value is 14240.0.

        System.out.println("The total inventory value, using mapToDouble(...).sum(): "+catalog.stream().mapToDouble(p -> p.price() * p.stock()).sum());

        System.out.println("The total inventory value, using map(...) and reduce(0.0, Double::sum): "+ catalog.stream().map(p -> p.price() * p.stock()).reduce(0.0, Double::sum));

        System.out.println("The average price of electronics, using average().orElse(0.0) "+ catalog.stream().filter(p -> p.category().equals("ELECTRONICS")).mapToDouble(Product::price).average().orElse(0.0));

        System.out.println("How many products have stock below 5, using count(): " + catalog.stream().filter(p -> p.stock() < 5).count());

        System.out.println("anyMatch (is any product out of stock?): " + catalog.stream().anyMatch(p -> p.stock() == 0));

        System.out.println("allMatch (are all prices above 10?): "+ catalog.stream().allMatch(p -> p.price() > 10));

        System.out.println("noneMatch (is no price above 2000?: "+ catalog.stream().noneMatch(p -> p.price() > 2000));



        //Part 3:

        //Collectors

        System.out.println("All names in one string, joined with \", \": " + catalog.stream().map(Product::name).collect(Collectors.joining(", ")));

        System.out.println("groupingBy(Product::category): "+ catalog.stream().collect(Collectors.groupingBy(Product::category)));

        System.out.println("groupingBy(Product::category, Collectors.mapping(Product::name, Collectors.toList()))) version: "+ catalog.stream().collect(Collectors.groupingBy(Product::category, Collectors.mapping(Product::name, Collectors.toList()))));

        System.out.println("Product count per category (counting()): "+ catalog.stream().collect(Collectors.groupingBy(Product::category, Collectors.counting())));

        System.out.println("Inventory value per category (summingDouble, with price × stock): " + catalog.stream().collect(Collectors.groupingBy(Product::category, Collectors.summingDouble(p -> p.price() * p.stock()))));

        //.partitioningBy() can also take parameters like .groupingBy().
        System.out.println("partitioningBy(p -> p.stock() < 5) with names only (mapping): "+ catalog.stream().collect(Collectors.partitioningBy(p -> p.stock() < 5, Collectors.mapping(Product::name, Collectors.toList()))));


        System.out.println("toMap(Product::name, Product::price): "+ catalog.stream().collect(Collectors.toMap(Product::name, Product::price)));


    }
}

