package com.javatutorial.io.files;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/*

Part 4: main (in a class FileDemo; main may declare throws IOException, which is acceptable for a demo):

*saveOrders with ["ORD-1", "ORD-2"] to data/orders.txt, then appendOrder with "ORD-3". Print loadOrders(...) and the file’s size in bytes.


*Print loadOrders(Path.of("data", "missing.txt")).


*Print safeResolve(Path.of("data"), "report.txt"), then call safeResolve(Path.of("data"), "../../secret.txt") in a try/catch and print the message.


*Call Files.readString(Path.of("data", "nope.txt")) in a try with two catch blocks: NoSuchFileException first, then IOException.
Print which one caught it.


*Afterwards, check that the data folder actually appeared in your project root in IntelliJ, and open orders.txt.
(You may need to right-click the project and choose Reload from Disk.)
*/

public class FileDemo {

    public static void main(String[] args) throws IOException {

        List<String> orderList = new ArrayList<>();

        orderList.add("ORD-1");
        orderList.add("ORD-2");

        //We declared data/orders.txt file currently and assigned it to file variable.
        Path file = Path.of("data", "orders.txt");


        try{

            // file called orders.txt will be created in data folder and elements of orderList will be written inside the file. Each element will be-
            //-seperated with \n.
            OrderFileStore.saveOrders(file, orderList);
        } catch (IllegalArgumentException e) {
            System.out.println(e);
        }

        try{

            //"ORD-3" will be appended to orders.txt file without overriding.
            OrderFileStore.appendOrder(file, "ORD-3");
        } catch (IllegalArgumentException e) {
            System.out.println(e);
        }

        try{

            //loadOrders(file) will return all lines inside of orders.txt in a List.
            System.out.println(OrderFileStore.loadOrders(file));

            //It will return orders.txt's size in bytes (long)
            System.out.println(Files.size(file));
        } catch (IOException e) {
            System.out.println(e);
        }

        try{

            //It will print an empty ArrayList because missing.txt is not present in data folder.
            System.out.println(OrderFileStore.loadOrders(Path.of("data", "missing.txt")));
        } catch (IOException e) {
            System.out.println(e);
        }

        try{

            //we will print the complete path of the report.txt. But it is not in the disk.
            //Path is currently this: C:\Users\Asus\Downloads\docker-example\docker-example\data\report.txt
            System.out.println(OrderFileStore.safeResolve(Path.of("data"), "report.txt"));
        }
        catch (IllegalArgumentException e){

            System.out.println(e);
        }

        try{
            //"../../secret.txt" is a bad format for fileName. When we normalize it, I guess parent folder "data" will also be normalized.
            //This will trigger the IllegalArgumentException we wrote in OrderFileStore.safeResolve.
            //The path is currently this: C:\Users\Asus\Downloads\docker-example\secret.txt. As you can see, data folder is normalized.
            System.out.println(OrderFileStore.safeResolve(Path.of("data"), "../../secret.txt"));
        }
        catch (IllegalArgumentException e){

            //java.lang.IllegalArgumentException: Invalid filename: ../../secret.txt
            System.out.println(e);
        }

        try{
            //We have no file called nope.txt and we are trying to read it's contents as one string. This will throw NoSuchFileException which is-
            //-a subclass if IOException. We put catch(NoSuchFileException e) because of it.
            System.out.println(Files.readString(Path.of("data", "nope.txt")));

        }
        catch (NoSuchFileException e){

            System.out.println("NoSuchFileException block: "+e);
        }
        catch (IOException e) {
            System.out.println("IOException block: "+e);
        }



    }
}
