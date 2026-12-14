package com.javatutorial.functional_programming.method_reference;

/*
Create a class PriceFormatter with a private final String currency field, a constructor public PriceFormatter(String currency),
and a method public String format(Product p) that returns, for example, "Laptop: 1500.0 TRY".
Create new PriceFormatter("TRY") and print map(catalog, formatter::format) (in MethodRefLab).
*/

public class PriceFormatter {

    private final String currency;

    public PriceFormatter(String currency){

        this.currency = currency;
    }

    public String format(Product p){

        return p.name() + ": "+ p.price() + " " + this.currency;
    }
}
