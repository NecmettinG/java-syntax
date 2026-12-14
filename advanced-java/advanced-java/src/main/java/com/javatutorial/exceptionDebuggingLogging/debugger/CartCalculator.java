package com.javatutorial.exceptionDebuggingLogging.debugger;

/*
This code is generated for using and learning debugger!

We have a logic bug. The code compiles perfectly, and it doesn't throw any exceptions, but the math is wrong.
You are going to use IntelliJ to hunt it down.

Step 1: Copy this code into IntelliJ
*Create a class named CartCalculator (We already copy-pasted).

Step 2: Set the Trap
*Click in the gutter next to line: total = total + prices[i];. You should see the red dot.

Step 3: Execute and Trace
*Click the Green Bug icon (not the Play button) to run main.

*The code will freeze at the line with red dot, and the line will be highlighted in blue.

*Look at the Variables pane at the bottom. Check the value of i, the value of total, and expand the prices array to see what is inside it.

*Press F8 (Step Over) once. Watch how the total variable changes.

*Press F8 again to go through the next loop iteration.

Your Mission:
*Use the debugger to find out exactly why the final printed total is wrong. (It starts from index 1 instead of 0)
*/

public class CartCalculator {

    public double calculateTotal(double[] prices) {
        double total = 0.0;

        // Loop through the array and add up the prices
        for (int i = 1; i < prices.length; i++) {
            total = total + prices[i];
        }

        return total;
    }

    public static void main(String[] args) {
        CartCalculator calc = new CartCalculator();
        double[] itemPrices = {45.0, 10.0, 25.0};

        double finalPrice = calc.calculateTotal(itemPrices);
        System.out.println("The total is: " + finalPrice);
    }
}

/*
The debugger allows you to freeze the JVM in time, inspect the exact state of the Heap memory, and step through your code line-by-line.

If you try to use System.out.println() to track data flow there, you will drown in console logs. You have to use the debugger.

The Breakpoint (The Stop Sign):
You click in the "gutter" (the gray space next to the line numbers) in IntelliJ. A red dot appears. This tells the JVM:
"Run at full speed until you hit this exact line, then freeze everything before executing it."


The Bug Icon (Debug Mode):
If you click the standard green "Play" triangle, IntelliJ ignores your breakpoints.
You must click the Green Bug icon next to it to attach the debugger to the JVM.


The Navigation Controls (The F-Keys):
Once the code freezes at your breakpoint, the Debug pane opens at the bottom. You control time with these keys:

*Step Over (F8): Executes the current line and moves to the next line in the same file. It does not dive into method calls.
(This is your most used key).

*Step Into (F7): If the current line calls a method like calculateTotal(),
pressing F7 teleports you inside that method so you can read its internal execution line-by-line.

*Resume Program (F9): Unfreezes the code and lets it run at full speed until it hits the next breakpoint (or finishes the program).


The Variables Pane:
When frozen, the bottom pane shows every variable currently alive in memory.
You don't need print() statements because you can physically see the value of every integer, string, and object.
Pro-tip: You can right-click a variable in this pane and select "Set Value" to change data mid-execution to test "what-if" scenarios without-
-restarting the app!
*/