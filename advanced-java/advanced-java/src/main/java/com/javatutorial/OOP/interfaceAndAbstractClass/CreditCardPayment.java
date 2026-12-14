package com.javatutorial.OOP.interfaceAndAbstractClass;

/*

3. The Concrete Implementation: CreditCardPayment (Class)

*Make this class extends BasePayment AND implements ReceiptGenerator.

*Write a constructor that takes the amount. (Remember the super() rule!).

*The compiler will force you to override two methods: processPayment() and printReceipt().

*In processPayment(), print "Processing credit card payment of $" + amount.

*In printReceipt(), print "Receipt generated for $" + amount.

*The Proof:
**Write a main method in CreditCardPayment. Instantiate it with an amount of 250.50, then call .processPayment() and .printReceipt().

*/

//"extends" keyword needs to come first!
//Example: public class CryptoPayment extends BasePayment implements SecureTransaction, Notifiable { ... }
public class CreditCardPayment extends BasePayment implements ReceiptGenerator{


    public CreditCardPayment(double amount){

        super(amount);
    }

    @Override
    public void printReceipt(){


        System.out.println("Receipt generated for $"+ amount);
    }

    @Override
    public void processPayment(){

        System.out.println("Processing credit card payment of $"+ amount);
    }

    public static void main(String[] args){

        CreditCardPayment creditCardPayment = new CreditCardPayment(250.50);

        creditCardPayment.printReceipt();
        creditCardPayment.processPayment();
    }
}
