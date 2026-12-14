package com.javatutorial.genericsEnumAnnotationInnerClass.nestedClasses;

import java.util.ArrayList;
import java.util.List;

/*
Part 1: Builder pattern (static nested class). Create an immutable Order class:

Fields: private final String orderId, private final String customerEmail, private final List<String> items, private final boolean giftWrap.

A private constructor private Order(Builder builder) that copies values from the builder. Use List.copyOf(...) for items.

public static Builder builder() returns a new Builder().

Override toString().


A public static class Builder with:
Private fields that mirror Order’s. items starts as new ArrayList<>(); giftWrap defaults to false.

Fluent methods: orderId(String), customerEmail(String), addItem(String), giftWrap(boolean). Each one returns this.

public Order build(): throw IllegalStateException if orderId or customerEmail is null or blank, or if items is empty.
Otherwise return new Order(this);.

The resulting usage:

Order order = Order.builder()
        .orderId("ORD-1")
        .customerEmail("necmettin@test.com")
        .addItem("Laptop")
        .addItem("Mouse")
        .giftWrap(true)
        .build();
*/

public class Order{

    private final String orderId;

    private final String customerEmail;

    private final List<String> items;

    private final boolean giftWrap;

    private Order(Builder builder){

        this.orderId = builder.orderId;
        this.customerEmail = builder.customerEmail;
        /*
        List.copyOf(list): returns an unmodifiable copy. Calling add on it throws UnsupportedOperationException.
        It’s an easy way to defensively copy a list into an immutable object.
        */
        this.items = List.copyOf(builder.items);

        this.giftWrap = builder.giftWrap;
    }

    public static Builder builder(){

        return new Builder();
    }

    public List<String> getItems(){

        return items;
    }

    /*Static Nested Class:
    static: NOT tied to any Order instance.

    It’s an ordinary class that lives inside another class’s namespace (Order.Builder).

    It has no outer instance, so it can’t touch Order’s instance fields directly. There’s no “current Order” to read them from.

    Private access goes both ways. Outer and nested classes can access each other’s private members. They’re considered one unit.
    This is what makes the Builder pattern work.

    Example instantiation: Order.Builder builder = new Order.Builder();   // no Order object needed
    */
    public static class Builder{

        private String orderId;

        private String customerEmail;

        private List<String> items = new ArrayList<>();

        private boolean giftWrap = false;


        public Builder orderId(String orderId){

            this.orderId = orderId;
            return this;
        }

        public Builder customerEmail(String customerEmail){


            this.customerEmail = customerEmail;
            return this;
        }

        public Builder addItem(String item){

            items.add(item);
            return this;
        }

        public Builder giftWrap(boolean giftWrap){

            this.giftWrap = giftWrap;
            return this;
        }

        public Order build(){

            if(orderId == null || customerEmail == null || items.isEmpty()){

                throw new IllegalStateException("orderId or customerEmail cannot be blank!");
            }

            return new Order(this);
        }

    }

    @Override
    public String toString(){

        return "Order Object [orderId: " + orderId + ", customerEmail: " + customerEmail + ", items: " + items + ", giftWrap: " + giftWrap +"]";
    }
}
