package com.javatutorial.io.files;

/*
Part 1: Path playground (no disk). In main, using Path.of("data") as the base, print:

base.resolve("orders.txt"), along with its getFileName(), getParent(), and toAbsolutePath()
Path.of("data/reports/../orders.txt").normalize()
*/

/*
Path: Building Locations (No Disk Access)

*Path is a description of a location, like data/orders.txt. It’s an immutable value object, and creating one never touches the disk.
The file doesn’t need to exist.


Methods:
import java.nio.file.Path;

Path base = Path.of("data");                       // relative path
Path file = Path.of("data", "orders.txt");         // joins segments with the OS separator (/ or \)
Path same = base.resolve("orders.txt");            //  data/orders.txt //adding the file to the base folder.

file.getFileName();     // orders.txt
file.getParent();       // data
file.toAbsolutePath();  // e.g. C:\Users\...\java-tutorial\data\orders.txt
Path.of("data/reports/../orders.txt").normalize();   // data/orders.txt  (removes the ".." or "." from the path)

*Relative paths are resolved against the working directory. When you run from IntelliJ, that’s your project root by default.
So data/orders.txt appears in a data folder next to your pom.xml.

*getParent() can return null. Path.of("orders.txt").getParent() is null, because a bare file name has no parent component.

*You’ll see Paths.get(...) in older code. It’s equivalent to Path.of(...), which is the Java 11+ form.
*/

import java.nio.file.Path;

public class PathPlayground {

    public static void main(String[] args){

        Path base = Path.of("data");

        // data/orders.txt is the location currently.
        Path baseFinal = base.resolve("orders.txt");

        // data\orders.txt
        System.out.println(baseFinal);

        // orders.txt
        System.out.println(baseFinal.getFileName());

        // data
        System.out.println(baseFinal.getParent());

        //to.AbsolutePath() returns the whole path.
        // C:\Users\Asus\Downloads\docker-example\docker-example\data\orders.txt
        System.out.println(baseFinal.toAbsolutePath());

        // data\orders.txt (removes the path between "data" and "orders.txt")
        System.out.println(Path.of("data/reports/../orders.txt").normalize());
    }
}
