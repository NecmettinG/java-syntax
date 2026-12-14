package com.javatutorial.functional_programming.optional;

import java.util.*;

/*
Optional:

1. The Problem: null Hides in Return Types

Remember your InMemoryRepository:

T findById(ID id);   // returns null if the ID doesn't exist

Nothing in that signature tells a caller that null is possible. They have to read the implementation or the docs,
or find out from a NullPointerException in production, often several layers away from where the null came from.
Its inventor, Tony Hoare, famously called the null reference his "billion-dollar mistake."


In that lesson I noted that Spring returns an Optional<T> from findById. This is that topic. Spring Data's real signature is:

Optional<T> findById(ID id);

Now the signature itself says: "there may be no result, and you must decide what to do about it."



2. Creating an Optional

Optional<String> a = Optional.of("Laptop");        // must not be null; Optional.of(null) throws NullPointerException
Optional<String> b = Optional.ofNullable(maybe);   // null → empty Optional; otherwise wraps the value
Optional<String> c = Optional.empty();             // explicitly empty

Use of when a null would be a bug, so it fails immediately at the source. Use ofNullable to wrap the result of old APIs that return null,
like Map.get.

Printing shows the box: Optional[Laptop] or Optional.empty.



3. Getting the Value Out

Defaults:

String name = opt.orElse("Unknown");                // the value, or this default
String name = opt.orElseGet(() -> loadDefault());   // the value, or call the Supplier to make one

orElse is eager and orElseGet is lazy. This is the describeEager vs. describeLazy lesson again.
Java evaluates every argument before calling a method, so orElse(loadDefault()) runs loadDefault() even when the Optional has a value,
and then throws the result away. Use orElse for constants, and orElseGet whenever the default is expensive or has side effects.


Failing Loudly:

Product p = opt.orElseThrow();   // the value, or NoSuchElementException
Product p = opt.orElseThrow(() -> new ProductNotFoundException("Product not found: " + id));

The second form is everywhere in Spring services. A typical controller lookup is repository.findById(id).orElseThrow(...),
and a @ControllerAdvice turns the exception into a 404. The lambda is a Supplier, so the exception object is only created when it's actually needed.


get(): Avoid It

opt.get() does the same thing as orElseThrow() (it throws NoSuchElementException when empty), but the name hides that it can fail.
That's why Java 10 added orElseThrow() as the honest name. And this pattern is a null check with extra steps:

if (opt.isPresent()) {          // ❌ the old null check, wrapped in a box
    use(opt.get());
}


Acting on the Value:

opt.isPresent();   // true if there's a value
opt.isEmpty();     // true if there isn't (Java 11+)

opt.ifPresent(p -> System.out.println(p.name()));          // Consumer: runs only if present
opt.ifPresentOrElse(
        p -> System.out.println("Found: " + p.name()),     // Consumer: if present
        () -> System.out.println("Not found"));            // Runnable: if empty



4. Transforming Without Unwrapping

Optional has map, filter, and flatMap, which work like the stream versions on a box of 0 or 1 elements. If the box is empty,
they do nothing and pass the empty box along. That's what lets you chain steps without a single null check:

String label = catalog.findByName("Laptop")    // Optional<Product>
        .filter(p -> p.stock() > 0)            // empty if out of stock
        .map(Product::name)                    // Optional<String>
        .map(String::toUpperCase)              // Optional<String>
        .orElse("UNAVAILABLE");                // String
        //1) .findByName(...) returns Optional<Product>. Then this box is passed to .filter(...).
        //2) Optional<Product> is unwrapped to Product and .filter(...) filters that Product. If it passes, it is wrapped back to Optional<Product>.
        //3) Optional<Product> is unwrapped to Product and passed to .map(Product::name). name returns String. So String output is wrapped to Optional<String>
        //4) Optional <String> is unwrapped to String and passed to .map(String::toUpperCase) and returns String. Output is wrapped to Optional<String> again.
        //5) orElse(...) is the method that finally extracts the value (or supplies the fallback) and returns a plain String.

If any step leaves the box empty, every later step is skipped and orElse supplies the result.


map vs. flatMap. Suppose a method already returns an Optional:

public Optional<String> coupon() { ... }   // on Customer

map wraps whatever the function returns, so customerOpt.map(Customer::coupon) produces an Optional<Optional<String>>, a box inside a box.
flatMap expects a function that returns an Optional and doesn't add another layer: customerOpt.flatMap(Customer::coupon) produces an Optional<String>.
The rule:

*The function returns a plain value → map
*The function returns an Optional → flatMap

This is the same idea as flatMap on streams: flattening one level of nesting.


More tools:

*opt.or(() -> otherOptional) (Java 9+): if empty, try another Optional-returning lookup. Example: look in the cache, then in the database.
*opt.stream() (Java 9+): a stream of 0 or 1 elements.


Where Optionals Come From in Streams:

You've already met them. findFirst(), min(Comparator), and max(Comparator) return Optional<T>, because the stream might be empty.
average() returned OptionalDouble, a primitive specialization like IntPredicate (there are also OptionalInt and OptionalLong).
Their getters are getAsDouble() and getAsInt(), plus the familiar orElse.



5. The Rules: Where Optional Belongs:

Optional was designed for one job: a method's return type, when "no result" is a normal outcome. The other uses cause problems:

*Fields (private Optional<String> coupon;): Optional is not Serializable, it adds an extra object per field, and the field itself can still be null.
Instead: a nullable field, plus a getter that returns Optional.ofNullable(field).

*Method Parameters (void apply(Optional<String> coupon)): callers must wrap values, and can still pass null instead of an Optional.
Instead: overloads, or a nullable parameter documented as such.

*Collections (Optional<List<Product>>): an empty list already means "nothing".
Instead: return an empty list.

*Returning null from an Optional method: destroys the whole point: callers trust that the box itself is never null.
Instead: return Optional.empty()


Records follow the field rule too: keep a component nullable, and add a separate method that returns the Optional.

Two more details:

*Optional.equals compares the contents: Optional.of("A").equals(Optional.of("A")) is true, and two empty Optionals are equal.
*Don't use Optional just to replace a short null check inside one method. It's for communicating through signatures, not for avoiding if statements.
*/

/*
Your Optional Challenge:

Copy Product, and use the same five-product catalog.

Part 1 is written to other classes. It was a setup phase.



Part 2: Helper methods. All are public static, in a class OptionalLab.

*public static Product getOrThrow(ProductCatalog catalog, String name):
returns the product, or throws ProductNotFoundException("Product not found: " + name) using orElseThrow.

*public static String availability(ProductCatalog catalog, String name):
returns "<name> is available" if the product exists and has stock > 0; otherwise "<name> is unavailable". Use filter, map, and orElse, with no if.

*public static Product fallback():
prints "Creating fallback product..." and returns new Product("Unknown", "NONE", 0.0, 0).

*public static Optional<Customer> findCustomer(Map<String, Customer> customers, String id):
wraps customers.get(id) safely.

*public static String couponFor(Map<String, Customer> customers, String id): (This one is important)
returns the customer's coupon in uppercase, or "NO COUPON" if the customer doesn't exist or has no coupon. One chain, no if.



Part 3: main. Build the ProductCatalog, then:

1) Creating. Print Optional.of("Laptop"), Optional.ofNullable(null), and Optional.empty().
Then call Optional.of(null) in a try/catch for NullPointerException, and print the exception.

2) Searching. For findByName("Laptop") and findByName("Tablet"), use ifPresentOrElse to print "Found: <name> (<price>)" or "Not found: <name>".
Then print findCheapestInCategory("FURNITURE") and findCheapestInCategory("TOYS") directly, to see the Optional[...] and Optional.empty forms.

3) Failing loudly. Call getOrThrow for "Laptop" and print the result. Call it for "Tablet" in a try/catch for ProductNotFoundException,
and print the message.

4) Eager vs. lazy. Print catalog.findByName("Laptop").orElse(fallback()), then catalog.findByName("Laptop").orElseGet(OptionalLab::fallback).
Then the same two calls for "Tablet". Count how many times "Creating fallback product..." appears, and which calls produced it.

5) Chaining. Print availability for "Laptop", "Mouse", and "Tablet".

6) flatMap. Create a Map<String, Customer> with:
*"C-1": new Customer("C-1", "necmettin@test.com", "welcome10")
*"C-2": new Customer("C-2", "ali@shop.com", null)
Print couponFor for "C-1", "C-2", and "C-3" (which doesn't exist).
*/

public class OptionalLab {

    public static void main(String[] args){

        List<Product> catalog = new ArrayList<>();

        catalog.add(new Product("Laptop", "ELECTRONICS", 1500.0, 3));
        catalog.add(new Product("Mouse", "ELECTRONICS", 25.0, 0));
        catalog.add(new Product("Desk", "FURNITURE", 650.0, 10));
        catalog.add(new Product("Chair", "FURNITURE", 120.0, 2));
        catalog.add(new Product("Headphones", "ELECTRONICS", 200.0, 15));

        ProductCatalog productCatalog = new ProductCatalog(catalog);

        //Part 3.1
        System.out.println(Optional.of("Laptop")); //Output: Optional[Laptop]
        System.out.println(Optional.ofNullable(null)); //Output: Optional.empty
        System.out.println(Optional.empty()); //Output: Optional.empty

        try{

            System.out.println(Optional.of(null));
        }
        catch(NullPointerException e){

            System.out.println("Error for Optional.of(null): " + e);
        }


        //Part 3.2
        String laptopStr = "Laptop";
        productCatalog.findByName(laptopStr).ifPresentOrElse(p -> System.out.println("Found: "+ p.name() + " (" + p.price() + ")"),
                () -> System.out.println("Not Found: "+laptopStr)); //Output: Found: Laptop (1500.0)

        String tabletStr = "Tablet";
        productCatalog.findByName(tabletStr).ifPresentOrElse(p -> System.out.println("Found: "+ p.name() + " (" + p.price() + ")"),
                () -> System.out.println("Not Found: "+tabletStr)); //Output: Not Found: Tablet

        System.out.println(productCatalog.findCheapestInCategory("FURNITURE")); //Output: Optional[Product[name=Chair, category=FURNITURE, price=120.0, stock=2]]
        System.out.println(productCatalog.findCheapestInCategory("TOYS")); //Output: Optional.empty



        //Part 3.3

        //getOrThrow returns Product. That's why output is not something like Optional[Product[name=Laptop, category=ELECTRONICS, price=1500.0, stock=3]]
        System.out.println(getOrThrow(productCatalog, "Laptop")); //Output: Product[name=Laptop, category=ELECTRONICS, price=1500.0, stock=3]

        try{

            System.out.println(getOrThrow(productCatalog, "Tablet"));
        }
        catch (ProductNotFoundException e) {

            System.out.println("Error of getOrThrow(productCatalog, \"Tablet\"): "+ e);
        }


        //Part 3.4

        //fallback will be executed for 3 times.

        //Eager, fallback() will be executed even if Optional has value. But it will only print "Creating fallback product...".
        //Although it will build a fallback Product, it will throw it away because Optional value is present.
        System.out.println(productCatalog.findByName("Laptop").orElse(fallback()));

        //Lazy, fallback will be executed if Optional is empty.
        System.out.println(productCatalog.findByName("Laptop").orElseGet(OptionalLab::fallback));


        //Eager. It will print fallback Product object.
        System.out.println(productCatalog.findByName("Tablet").orElse(fallback()));

        //Lazy. It will also print fallback Product object.
        System.out.println(productCatalog.findByName("Tablet").orElseGet(OptionalLab::fallback));



        //Part 3.5
        System.out.println(availability(productCatalog, "Laptop"));
        System.out.println(availability(productCatalog, "Mouse"));
        System.out.println(availability(productCatalog, "Tablet"));


        //Part 3.6
        Map<String, Customer> customerMap = new HashMap<>();

        customerMap.put("C-1", new Customer("C-1", "necmettin@test.com", "welcome10"));
        customerMap.put("C-2", new Customer("C-2", "ali@shop.com", null));

        System.out.println(couponFor(customerMap, "C-1"));
        System.out.println(couponFor(customerMap, "C-2"));
        System.out.println(couponFor(customerMap, "C-3"));
    }

    public static Product getOrThrow(ProductCatalog catalog, String name){

        //Returned Optional<Product> is unwrapped to Product because of .orElseThrow().
        return catalog.findByName(name).orElseThrow(() -> new ProductNotFoundException("Product not found: " + name));
    }

    public static String availability(ProductCatalog catalog, String name){

        return catalog.findByName(name).filter(p -> p.stock() > 0).map(p -> p.name()+ " is available").orElse(name+ " is not available");
    }

    public static Product fallback(){

        System.out.println("Creating fallback product...");
        return new Product("Unknown", "NONE", 0.0, 0);
    }

    public static Optional<Customer> findCustomer(Map<String, Customer> customers, String id){

        // null → empty Optional; otherwise wraps the value
        //wraps customers.get(id) safely.
        return Optional.ofNullable(customers.get(id));
    }

    public static String couponFor(Map<String, Customer> customers, String id){

        /*
        Comment for map:

        .map(String::toUpperCase) returns an Optional<String>.

        Why:
        *Before map, the Optional contains a String (because of flatMap. It is not Optional<Optional<String>>)

        *map applies toUpperCase() to that contained value

        *It wraps the result back in an Optional.

        So the chain is:

        Optional<Customer>
            .flatMap(Customer::coupon) // Optional<String>
            .map(String::toUpperCase)  // Optional<String>
            .orElse("NO COUPON")      // plain String

        orElse(...) is the method that finally extracts the value (or supplies the fallback) and returns a plain String.
        */

        //flatMap keeps the result inside one box: Optional<String>, not Optional<Optional<String>>.
        //orElse(...) is the method that finally extracts the value (or supplies the fallback) and returns a plain String.
        return findCustomer(customers, id).flatMap(Customer::coupon).map(String::toUpperCase).orElse("NO COUPON");
    }
}

/*
Part 4: Predictions.

a) What is the exact type of this expression, and why does couponFor need flatMap instead of map?

findCustomer(customers, "C-1").map(Customer::coupon)

Answer: findCustomer returns an Optional<Customer>. This Customer is unwrapped and used in .map(Customer::coupon) but coupon returns Optional<String>.
Optional<String> will be wrapped to Optional again and we will get Optional<Optional<String>>. We need to use flatMap instead of map to get rid of-
-inner Optional.

b)Recall the serialization lesson.
A teammate decides that Customer should implement Serializable and changes the component to Optional<String> couponCode,
"to make it null-safe." What happens when you write a Customer with ObjectOutputStream.writeObject, and why? What's the better design?

Answer: it will throw an NotSerializableException because Optional is not serializable.
The true implementation is creating a getter that returns "Optional.ofNullable(field)".

Two details:
*It compiles without any warning. The compiler doesn't check whether a field's type is Serializable.
That's checked at runtime, when writeObject walks the object graph and reaches the field (as in the serialization lesson).

*It fails even for customers without a coupon. Optional.empty() is still an Optional object, so serializing it fails too.
The "null-safe" version would break for every customer, while the original version with a nullable String worked for all of them.
*/
