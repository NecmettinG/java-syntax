package com.javatutorial.io.serialization;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/*
Part 2: Built-in serialization (in a class SerializationLab; main may declare throws IOException, ClassNotFoundException):

1) Create a Customer (with a password, some loyalty points, and two favorites) and a List<Product> with two products.

2) Write each one to its own file, data/customer.ser and data/products.ser, using ObjectOutputStream.

3) Print a separator line like "--- reading ---", then read both back, cast them, and print them.

4) Watch the console: which constructor messages appear after the separator?


Part 3:
Look at the bytes. Print the size of customer.ser, and its first 2 bytes as hex using String.format("%02X", ...).
Every Java serialization stream starts with the same two bytes, the format’s “magic number.”
(Then open customer.ser in IntelliJ, just to see what binary looks like as text.)


Part 4: Hand-written CSV.

1) Write toCsv(Product p) and fromCsv(String line) as in section 6.

2) Save your two products to data/products.csv (one line each, with Files.write), read them back with readAllLines + fromCsv, and print them.

3) Now try a product whose name contains a comma: new Product(3L, "Cable, USB-C", 9.99). Round-trip it through toCsv and fromCsv inside a try/catch,
and print what happens.
*/

/*
What Serialization Is

Serialization turns an object in memory into bytes or text, so you can store it in a file or send it over a network.
Deserialization rebuilds the object from those bytes or text.

You already do this constantly in Spring Boot without calling it that. When a controller returns a Product, Jackson serializes it to JSON,
and when a request arrives, Jackson deserializes the JSON back into an object.


There are two broad approaches:

*Java built-in serialization:

Output -> Binary, Java-only

Used for -> Legacy systems, some caches


*Text formats (CSV, JSON):

Output -> Human-readable, language-neutral

Used for -> APIs, files, data exchange (almost everything)


*/
public class SerializationLab {

    // Pure conversion method: turn a Product into one CSV line without touching the filesystem.
    public static String toCsv(Product p){

        return p.id() + "," + p.name() + "," + p.price(); // serialize: "1,Laptop,1499.99"
    }

    public static Product fromCsv(String line){

        String[] parts = line.split(",");// deserialize: split returns a String[];

        Long id = Long.parseLong(parts[0]);
        String name = parts[1];
        double price = Double.parseDouble(parts[2]);

        return new Product(id, name, price);
    }

    public static void main (String[] args) throws IOException, ClassNotFoundException {

        List<Product> productList = new ArrayList<>();

        //Or you can use Long.valueOf(1) etc instead of using 1L etc. 1L and 2L are autoboxed from long to Long.
        productList.add(new Product(1L, "Gaming computer", 1999.0));
        productList.add(new Product(2L, "Game Console", 899.0));

        List<String> favouritesList = new ArrayList<>();

        favouritesList.add("Gaming Computer");
        favouritesList.add("Game Console");

        Customer customer = new Customer("necmettin@gmail.com", "12345", 55, favouritesList);

        Path baseDir = Path.of("data");

        Files.createDirectories(baseDir);

        Path customerPath = baseDir.resolve("customer.ser");

        Path productsPath = baseDir.resolve("products.ser");


        //write and read with object streams. These are decorators again, wrapping a byte stream:
        //Write
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(customerPath)))) {

            /*
            The whole object graph is written. writeObject follows every reference: the favorites list, each String inside it, and so on.
            Every object it reaches must be Serializable. Otherwise you get NotSerializableException, naming the class that wasn’t.

            static fields are never serialized. They belong to the class, not to the object.
            */
            out.writeObject(customer);   // writes the object AND everything it references. Writes binary.
        }

        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(productsPath)))) {

            out.writeObject(productList);   // writes the object AND everything it references. Writes binary.
        }

        System.out.println("--- reading ---");

        // Read
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(customerPath)))) {

            /*
            readObject() throws ClassNotFoundException (checked) as well as IOException.
            The stream names a class, and the JVM must be able to find it. So main can declare throws IOException, ClassNotFoundException.

            transient fields are skipped. After deserialization they hold the type’s default value: null, 0, or false.
            Use it for passwords, caches, and anything that shouldn’t leave memory.
            */
            Customer restoredCustomer = (Customer) in.readObject();   // returns Object, so you must cast

            System.out.println(restoredCustomer);
        }

        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(productsPath)))) {

            /*
            Unchecked cast warning: (List<Product>) in.readObject() produces an “unchecked cast” warning. Because of type erasure,
            the runtime can confirm the object is a List, but not that it contains Products. That’s the heap-pollution risk from the generics module.
            When you know the data is correct because you wrote it yourself, you can silence the warning on that one declaration, and only there:
            */
            @SuppressWarnings("unchecked")
            List<Product> restoredProducts = (List<Product>) in.readObject();   // returns Object, so you must cast

            System.out.println(restoredProducts);
        }

        try{

            byte[] bytes = Files.readAllBytes(customerPath);

            System.out.println("The size of customer.ser: " +Files.size(customerPath));

            System.out.println("First byte of customer.ser as hex: " + String.format("%02X", bytes[0] & 0xFF));
            System.out.println("Second byte of customer.ser as hex: " +String.format("%02X", bytes[1] & 0xFF));
        }
        catch(IOException e){

            System.out.println("Error: "+ e);
        }

        Path productPath = baseDir.resolve("products.csv");

        // File I/O is one concern; CSV conversion is another. Build the lines first, then write once.
        List<String> csvLines = new ArrayList<>();
        for (Product product : productList) {
            csvLines.add(toCsv(product));
        }

        //StandardOpenOption.TRUNCATE_EXISTING: It truncates the file if write operation is opened for a file and it has contents
        Files.write(productPath, csvLines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        System.out.println("--- CSV round trip ---");
        List<String> lines = Files.readAllLines(productPath);
        for (String line : lines) {
            Product restored = fromCsv(line);
            System.out.println("Product from Csv -> id: " + restored.id() + ", name:" + restored.name() + ", price: " + restored.price());
        }

        try {
            Files.delete(productPath);
        } catch (NoSuchFileException e) {
            System.out.println("Error while deleting products.csv: " + e);
        }

        try {
            Files.writeString(productPath, toCsv(new Product(3L, "Cable, USB-C", 9.99)) + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            List<String> singleLine = Files.readAllLines(productPath);
            Product restored = fromCsv(singleLine.get(0));
            System.out.println("Product from Csv -> id: " + restored.id() + ", name:" + restored.name() + ", price: " + restored.price());
        }
        catch (NumberFormatException e){

            System.out.println("Error for toCsv-fromCsv: " + e);
        }
        catch (IOException e){

            System.out.println("Error for toCsv-fromCsv: " + e);
        }
    }
}
