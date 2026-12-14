package com.javatutorial.io.files;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/*
Part 2: OrderFileStore (utility class: final, private constructor). All three methods declare throws IOException:

*public static void saveOrders(Path file, List<String> orderIds): create the parent directories with Files.createDirectories(file.getParent()),
then overwrite the file with the IDs, one per line.

*public static void appendOrder(Path file, String orderId): add one line to the end of the file, creating the file if needed.

*public static List<String> loadOrders(Path file): if the file doesn’t exist, return List.of() (an empty list); otherwise return all lines.



Part 3: Traversal guard.

Add public static Path safeResolve(Path baseDir, String fileName) to OrderFileStore.

Normalize baseDir to an absolute path, resolve and normalize the target, and throw IllegalArgumentException("Invalid file name: " + fileName) if the target escapes the base.

Otherwise return the target.
*/

/*
Files: Doing Things on Disk

*Every Files method that touches the disk throws IOException, which is a checked exception. You must either catch it or declare throws IOException.

*That’s the checked-exception contract from the exceptions module. Disk operations fail for reasons outside your control
(missing file, no permission, full disk), and Java forces you to plan for that.


Methods for Files:

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

Files.exists(path);                          // boolean (doesn't throw)
Files.createDirectories(dir);                // creates all missing parent folders; no error if it already exists
Files.createDirectory(dir);                  // creates ONE folder; throws FileAlreadyExistsException if present

Files.writeString(path, "text");             // write a String (creates or OVERWRITES the file)
Files.write(path, lines);                    // write a list of lines, each followed by a line break
Files.readString(path);                      // read the whole file as one String
Files.readAllLines(path);                    // read the whole file as a List<String>, one element per line

Files.size(path);                            // file size in bytes (long)
Files.delete(path);                          // throws NoSuchFileException if missing
Files.deleteIfExists(path);                  // returns boolean, no error if missing


*Overwrite vs. append. By default, writeString and write replace the file’s contents. To add to the end instead, pass options:

//System.lineSeparator() returns the operating system’s line break (\n on Linux/macOS, \r\n on Windows).
Files.writeString(path, "ORD-3" + System.lineSeparator(),
        StandardOpenOption.CREATE,    // create the file if it doesn't exist
        StandardOpenOption.APPEND);   // add to the end instead of overwriting

The same append can be implemented to Files.write too.

*Memory warning: readString and readAllLines load the entire file into memory. That’s fine for a config file or a small CSV,
but dangerous for a 5 GB log file. Streaming line by line is a later sub-topic.
*/
public final class OrderFileStore {

    private OrderFileStore(){


    }

    public static void saveOrders(Path file, List<String> orderIds) throws IOException {


        if(orderIds == null || orderIds.isEmpty()){

            throw new IllegalArgumentException("Order ID list cannot be empty or null.");
        }

        // creates all missing parent folders; no error if it already exists.
        //file.getParent() will return "data".
        Files.createDirectories(file.getParent());

        //file indicates "order.txt".
        // write a list of lines, each followed by a line break.
        Files.write(file, orderIds);
    }

    public static void appendOrder(Path file, String orderId) throws IOException{

        if(orderId == null || orderId.isBlank()){

            throw new IllegalArgumentException("orderId cannot be empty or blank.");
        }

        //*Overwrite vs. append. By default, writeString and write replace the file’s contents. To add to the end instead, pass options:
        //System.lineSeparator() returns the operating system’s line break (\n on Linux/macOS, \r\n on Windows).
        Files.writeString(file, orderId + System.lineSeparator(),
                StandardOpenOption.CREATE, // create the file if it doesn't exist
                StandardOpenOption.APPEND); // add to the end instead of overwriting
    }

    public static List<String> loadOrders(Path file) throws IOException{

        // boolean (doesn't throw)
        if(!Files.exists(file)){

            return new ArrayList<>();
        }

        //read the whole file as a List<String>, one element per line
        return Files.readAllLines(file);
    }


    /*
    Backend Security: Path Traversal

    *Suppose your API lets users download their reports: GET /reports?file=march.txt, and your code does uploadsDir.resolve(fileName).
    An attacker sends file=../../config/application.properties, and your server returns your database password.

    *This attack is called path traversal. The defense: resolve the path, normalize it, then verify it’s still inside the allowed folder:


    Path baseDir = Path.of("data").toAbsolutePath().normalize();
    Path target = baseDir.resolve(userInput).normalize();

    if (!target.startsWith(baseDir)) {
        throw new IllegalArgumentException("Invalid file name: " + userInput);
    }


    Path.startsWith(Path) compares path segments, not raw characters. So data2/x does not start with data,
    which a plain String.startsWith check would get wrong.
    */
    public static Path safeResolve(Path baseDir, String fileName){

        //toAbsolutePath() fetches the whole path in your C drive, normalize removes ".." or "." from the path.
        Path base = baseDir.toAbsolutePath().normalize();

        // .resolve(file) is adding the file to the base folder. Eventually, we will get the complete path of the "fileName".
        Path target = base.resolve(fileName).normalize();

        //System.out.println("From inside of OrderFileStore.safeResolve: target is: " +target);

        if(!target.startsWith(base)){

            throw new IllegalArgumentException("Invalid filename: "+ fileName);
        }

        //We will return the complete path of the fileName.
        return target;
    }
}
