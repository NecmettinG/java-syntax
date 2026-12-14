package com.javatutorial.functional_programming.optional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/*
Part 1: The types. Each goes in its own file.

public class ProductCatalog with the field private final List<Product> products,
the constructor public ProductCatalog(List<Product> products) (store a defensive copy with List.copyOf),
and two methods, both implemented with streams:

*public Optional<Product> findByName(String name): the product with that exact name (filter + findFirst).

*public Optional<Product> findCheapestInCategory(String category): the cheapest product in that category
(filter + min with Comparator.comparingDouble).
*/

public class ProductCatalog {

    private final List<Product> products;

    public ProductCatalog(List<Product> products){

        this.products = List.copyOf(products);
    }


    public Optional<Product> findByName(String name){

        //findFirst return Optional.
        return products.stream().filter(p -> p.name().equals(name)).findFirst();
    }

    public Optional<Product> findCheapestInCategory(String category){

        //min(Comparator.comparingDouble(Product::price) also returns Optional.
        //If no products remain after filter, .min(...) will return "Optional.empty".
        return products.stream().filter(p -> p.category().equals(category)).min(Comparator.comparingDouble(Product::price));
    }
}
