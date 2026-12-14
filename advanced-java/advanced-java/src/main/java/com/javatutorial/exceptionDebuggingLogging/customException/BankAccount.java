package com.javatutorial.exceptionDebuggingLogging.customException;

/*
Class 2: The Business Logic (BankAccount.java)

*Add a private double balance field and a constructor to initialize it.

*Write a method: public void withdraw(double amount).

*(Crucial: Do not put throws InsufficientFundsException in the signature, because it is unchecked!)

*Inside withdraw, if the amount is greater than the balance, throw new InsufficientFundsException("Not enough money in the account!");.

*Otherwise, subtract the amount from the balance and print "Withdrawal successful. Remaining balance: " + balance.

*The Proof:
**Write a main method in BankAccount.

**Instantiate a BankAccount with 100.0 dollars.

**Open a try/catch block.

**Try to .withdraw(150.0).

**Catch your custom InsufficientFundsException e and print e.getMessage().
*/
public class BankAccount {

    private double balance;

    public BankAccount(double balance){

        this.balance = balance;
    }

    //We are not required to use "throws" because we are throwing unchecked exception.
    public void withdraw(double amount){

        if(amount > balance){

            throw new InsufficientFundsException("Not enough money in the account.");
        }

        else{

            balance = balance - amount;
            System.out.println("Withdrawal successful. Remaining balance: " + balance);
        }
    }

    public static void main(String[] args){

        BankAccount account = new BankAccount(100.0);

        //This time IDE lets us use it alone.
        //account.withdraw(150.0); //we immediately get error and code execution stops on this line when we use this without try-catch.

        try{

            //But code continues to be executed when it handled by try-catch.
            account.withdraw(150.0);
        } catch (InsufficientFundsException e) {
            System.out.println("Error: "+e);
        }
        finally {
            System.out.println("Program has been stopped.");
        }


    }
}
