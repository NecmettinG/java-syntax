package com.javatutorial.genericsEnumAnnotationInnerClass.designPatterns;

/*

Part 3: main (put it in a class named ShopApp)

Create an InMemoryRepository<Product, Long>, save two products with IDs 1L and 2L.
Look up ID 1L. If found, wrap it in ApiResponse.ok(...); otherwise use ApiResponse.error("Product not found: " + id). Do the same for ID 99L. Print both responses.
Print ApiResponse.ok(productRepo.findAll()), stored in a variable of type ApiResponse<List<Product>>.
Create an InMemoryRepository<Customer, String>, save one customer with ID "C-1", find them, and print the result.
*/

import java.util.List;

public class ShopApp {

    public static void main(String[] args){

        InMemoryRepository<Product, Long> repository = new InMemoryRepository<>();

        repository.save(new Product(1L, "Phone", 100.0));
        repository.save(new Product(2L, "Computer", 200.0));

        Product returnValue = repository.findById(1L);


        if(returnValue != null){

            System.out.println(ApiResponse.ok(returnValue));
        }

        else{

            System.out.println(ApiResponse.error("Product not found: " + 1L));
        }

        Product returnValue2 = repository.findById(99L);


        if(returnValue2 != null){

            System.out.println(ApiResponse.ok(returnValue2));
        }

        else{

            System.out.println(ApiResponse.error("Product not found: " + 99L));
        }

        ApiResponse<List<Product>> returnList = ApiResponse.ok(repository.findAll());

        System.out.println(returnList);


        InMemoryRepository<Customer, String> memoryRepository = new InMemoryRepository<>();

        Customer customer = new Customer("C-1", "test@test.gmail.com");

        memoryRepository.save(customer);

        Customer returnedCustomer = memoryRepository.findById("C-1");

        if(returnedCustomer != null){

            System.out.println(ApiResponse.ok(returnedCustomer));
        }

        else{

            System.out.println(ApiResponse.error("Customer not found with the id: " + "C-1"));
        }
    }
}
