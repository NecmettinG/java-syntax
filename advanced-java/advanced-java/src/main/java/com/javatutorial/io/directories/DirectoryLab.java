package com.javatutorial.io.directories;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;

/*
Use one class, DirectoryLab, with helper methods. main may declare throws IOException.

Part 1: Build a test tree. Create this structure, using createDirectories and Files.writeString with any short text content:

data/shop/
├── readme.txt
├── orders/
│   ├── 2026-10.csv
│   └── 2026-11.csv
└── logs/
    ├── app.log
    ├── error.log
    └── archive/
        └── old.log


Part 2: List folders. Write listDirectory(Path dir) using a DirectoryStream. For each entry, print [DIR] name or [FILE] name (N bytes).
Call it on data/shop. Then list data/shop/logs with the glob "*.log", and notice which .log file does not appear.



Part 3: Measure a tree. Write a private static class SizeCounter extends SimpleFileVisitor<Path> with fileCount and totalBytes fields, getters,
and an overridden visitFile. Walk data/shop and print both values.



Part 4: Copy a tree. Write copyTree(Path source, Path target) using walkFileTree with an anonymous SimpleFileVisitor<Path>:
*preVisitDirectory: create the matching folder under target (createDirectories + relativize + resolve).
*visitFile: copy the file to its matching path under target, with REPLACE_EXISTING.

Copy data/shop to data/shop-backup. Then run SizeCounter on the backup and confirm the numbers match Part 3.



Part 5: Delete a tree, safely.

1) Call Files.delete(Path.of("data", "shop-backup")) in a try/catch for DirectoryNotEmptyException, and print the exception.

2) Write deleteTree(Path dir). First, guard it: if dir (absolute and normalized) doesn’t start with Path.of("data") (absolute and normalized),
throw IllegalArgumentException("Refusing to delete outside data: " + dir).
Then walk the tree with an anonymous visitor: delete each file in visitFile, and delete each folder in postVisitDirectory.

3) Delete data/shop-backup, then print Files.exists(...) for it. You should get false.

4) Call deleteTree(Path.of("src")) in a try/catch, and print the message. The guard must stop it before anything is touched.
Write and check the guard before you ever run this line.
*/

/*
Directory Operations:

*List one folder: Files.newDirectoryStream(dir)

*Filter by pattern: Files.newDirectoryStream(dir, "*.log")

*Walk a whole tree: Files.walkFileTree(start, visitor)

*Copy a tree: You build it with walkFileTree

*Delete a tree: You build it with walkFileTree

(Files.list() and Files.walk() also exist, but they return a Java Stream, which is a later topic. Everything here works without Streams.)



Copying, Moving, Deleting:

*Files.copy(source, target);                                          // throws FileAlreadyExistsException if target exists
*Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);     // overwrite
*Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);     // move or rename; works for whole folders too
*Files.delete(path);                                                  // file or EMPTY folder

Two traps:

*Files.copy on a folder copies only the folder itself, empty, not its contents. Copying a tree means walking it.

*Files.delete on a non-empty folder throws DirectoryNotEmptyException. Deleting a tree means emptying it bottom-up.



Mapping paths between trees: relativize. To copy data/shop/logs/app.log into data/shop-backup, you need the part after data/shop:

Path source = Path.of("data", "shop");
Path file = Path.of("data", "shop", "logs", "app.log");

Path relative = source.relativize(file);           // logs/app.log
Path target = Path.of("data", "shop-backup").resolve(relative);   // data/shop-backup/logs/app.log

relativize is the inverse of resolve: it answers “how do I get from source to file?”
*/
public class DirectoryLab {


    public static void listDirectory(Path dir) throws IOException{


        //DirectoryStream<Path> implements Iterable<Path>, so for-each works on it.
        //It holds an open OS handle on the folder, so always use try-with-resources.
        //you get only the folder’s direct children, both files and subfolders.
        try(DirectoryStream<Path> entries = Files.newDirectoryStream(dir)){


            for(Path entry: entries) {

                //Files.isDirectory(path); true if it's a folder
                if(Files.isDirectory(entry)){

                    System.out.println("[DIR] "+ entry.getFileName());
                }
                //Files.isRegularFile(path);    // true if it's an ordinary file
                if(Files.isRegularFile(entry)){

                    System.out.println("[FILE] "+ entry.getFileName() + " (" + Files.size(entry) +" bytes)");
                }
            }
        }

        //Glob filtering: pass a pattern as the second argument:
                                                                                // names ending in .log
        try(DirectoryStream<Path> logEntries = Files.newDirectoryStream(Path.of(dir.toString(),"logs"), "*.log")){

            for(Path entry: logEntries) {

                System.out.println("filename with .log: "+entry.getFileName());
            }
        }

    }

    public static void copyTree(Path source, Path target) throws IOException{

        //Walking a Tree: The Visitor Pattern
        /*Files.walkFileTree(start, visitor) visits every folder and file under start. You decide what happens at each step by passing a visitor:
        an object whose methods Java calls as it walks. Extend SimpleFileVisitor<Path> and override only the methods you need:*/
        Files.walkFileTree(source, new SimpleFileVisitor<Path>(){ // anonymous class

            // called when ENTERING a folder, before its contents
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException{

                Path relative = source.relativize(dir);
                Path newTarget = target.resolve(relative);
                Files.createDirectories(newTarget);

                /*
                Return values steer the walk: CONTINUE (keep going), SKIP_SUBTREE (from preVisitDirectory: don’t enter this folder),
                TERMINATE (stop the whole walk).
                */
                return FileVisitResult.CONTINUE;
            }

            // called for each FILE; attrs.size() gives its size in bytes
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException{

                Path newTarget = target.resolve(source.relativize(file));

                //Files.copy(source, target);// throws FileAlreadyExistsException if target exists.

                // overwrite
                Files.copy(file, newTarget, StandardCopyOption.REPLACE_EXISTING);

                //Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);// move or rename; works for whole folders too

                return FileVisitResult.CONTINUE;
            }

            /*For a tree shop/ → logs/ → app.log, the call order is:
            preVisitDirectory(shop)
                    preVisitDirectory(logs)
                        visitFile(app.log)
                    postVisitDirectory(logs)
            postVisitDirectory(shop)
            */


        });
    }

    public static void deleteTree(Path dir) throws IOException{

        // Convert to absolute + normalized first so startsWith compares canonical path segments
        // (not raw relative text), preventing traversal tricks like ".." from bypassing the guard.
        Path base = Path.of("data").toAbsolutePath().normalize();
        Path target = dir.toAbsolutePath().normalize();

        if(!target.startsWith(base)){

            throw new IllegalArgumentException("Refusing to delete outside data: " + dir);
        }

        Files.walkFileTree(dir, new SimpleFileVisitor<Path>() {


            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {

                // file or EMPTY folder.
                Files.delete(file);

                return FileVisitResult.CONTINUE;
            }

            // called when LEAVING a folder, after ALL its contents were visited
            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {

                Files.delete(dir);

                return FileVisitResult.CONTINUE;
            }
        });
    }

    public static void main(String[] args) throws IOException {


        Path baseDir = Path.of("data", "shop");

        Files.createDirectories(baseDir);

        Path readMe = baseDir.resolve("readme.txt");

        Files.writeString(readMe, "You read me :D");

        Path ordersDir = Path.of(baseDir.toString(), "orders");

        Files.createDirectories(ordersDir);

        Files.writeString(ordersDir.resolve("2026-10.csv"), "Today is 10th November.");
        Files.writeString(ordersDir.resolve("2026-11.csv"), "Tomorrow is 11th November.");

        Path logsDir = Path.of(baseDir.toString(), "logs");

        Files.createDirectories(logsDir);

        Files.writeString(logsDir.resolve("app.log"), "you are currently reading a text inside app.log");
        Files.writeString(logsDir.resolve("error.log"), "you are currently reading an error inside error.log");

        Path logsArchiveParent = Path.of(logsDir.toString(), "archive");


        Path logsArchive = logsArchiveParent.resolve("old.log");
        Files.createDirectories(logsArchiveParent);

        Files.writeString(logsArchive, "You are currently reading an archived log");

        listDirectory(baseDir);

        SizeCounter sizeCounter = new SizeCounter();

        Files.walkFileTree(baseDir, sizeCounter);

        System.out.println("Total Bytes of data/shop: "+ sizeCounter.totalBytes);
        System.out.println("File count of data/shop: "+ sizeCounter.fileCount);

        Path backup = Path.of("data", "shop-backup");

        copyTree(baseDir, backup);

        SizeCounter backupCounter = new SizeCounter();

        Files.walkFileTree(backup, backupCounter);

        System.out.println("Backup files: " + backupCounter.getFileCount());
        System.out.println("Backup bytes: " + backupCounter.getTotalBytes());

        try{

            Files.delete(Path.of("data", "shop-backup"));
        }
        catch(DirectoryNotEmptyException e){

            System.out.println("Error: " + e);
        }

        deleteTree(backup);

        System.out.println(Files.exists(backup));

        try{

            deleteTree(Path.of("src"));
        }
        catch(IllegalArgumentException e){

            System.out.println("Error: " + e);
        }

    }

    /*
    Collecting results from a visitor: an anonymous class can’t modify the surrounding method’s local variables (the effectively-final rule).
    When the visitor needs to accumulate something, like a count or a total, write a named static nested class with its own fields and getters:
    */
    private static class SizeCounter extends SimpleFileVisitor<Path>{

        private long fileCount = 0;
        private long totalBytes;


        // override visitFile to add to totalBytes; add a getter
        @Override
        public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException{

            ++fileCount;

            totalBytes += attrs.size();

            return FileVisitResult.CONTINUE;
        }


        private long getFileCount(){

            return fileCount;
        }

        private long getTotalBytes(){

            return totalBytes;
        }
    }

}
