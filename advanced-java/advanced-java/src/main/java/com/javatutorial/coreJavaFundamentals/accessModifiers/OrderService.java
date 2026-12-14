package com.javatutorial.coreJavaFundamentals.accessModifiers;

/*
File 2: OrderService.java

*Declare the package at the top.

*Create a public class OrderService.

*Create a private instance variable of OrderRepository named repository. (Don't worry about initializing it, just declare it).

*Create a public method named createOrder that returns void.

*Inside createOrder, call repository.saveToDatabase();.

*/

public class OrderService {

    //@Autowired (Let's perform field injection imaginary :D)
    //private OrderRepository repository;

    private OrderRepository repository = new OrderRepository();

    public void createOrder(){

        repository.saveToDatabase();
    }

    public static void main(String[] args){

        OrderService orderService = new OrderService();

        orderService.createOrder();
    }
}
