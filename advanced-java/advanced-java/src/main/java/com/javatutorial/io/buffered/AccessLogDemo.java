package com.javatutorial.io.buffered;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/*
Buffered I/O Challenge:

Put everything in one class, AccessLogDemo, with helper methods. main may declare throws IOException.


Part 1: Write a big log file with BufferedWriter. Write data/access.log containing 100,000 lines, for i from 1 to 100,000:

GET /products/1 200
GET /products/2 200
...

*Status code: 500 if i % 10 == 0; otherwise 404 if i % 7 == 0; otherwise 200.

*Use Files.newBufferedWriter inside try-with-resources, with write + newLine() for each line.

*Create the data directory first if needed.



Part 2: Stream it with BufferedReader. Read data/access.log line by line using the while ((line = reader.readLine()) != null) idiom.
Count how many lines have each status code in a Map<String, Integer>, and print the map along with the total line count.

Before running it, work out the expected counts for 200, 404, and 500 using arithmetic. Then check that your program agrees.


Part 3: Measure the difference. Write 1,000,000 bytes (out.write(65) in a loop) to data/bytes.bin twice:

*With the raw Files.newOutputStream(path).
*With new BufferedOutputStream(Files.newOutputStream(path)).

Use try-with-resources for both, time each with System.nanoTime(), and print both times in milliseconds.
*/

/*
**Buffering:

Every time your program reads from or writes to a file, the request goes through the operating system via a system call.
Compared with working in memory, a system call is very expensive, roughly thousands of times slower than reading a variable.

Writing a file one byte at a time means one system call per byte. A 1 MB file becomes a million round trips to the OS.


A buffer is a chunk of memory, 8 KB by default in Java, that sits between your code and the OS:


*Writing: your write calls fill the buffer in memory. Only when it’s full (or flushed or closed) is the whole chunk sent to the OS in one system call.

*Reading: the first read pulls a whole 8 KB chunk from the OS into the buffer. The following reads are served from memory until the buffer runs out.

*A million tiny calls become about 125 big ones!
*/

/*
**Bytes vs Characters:


*Bytes (binary: images, PDFs, ZIPs):

Read: InputStream

Write: OutputStream

Buffered: BufferedInputStream / BufferedOutputStream


*Characters (text, decoded with a charset):

Read: Reader

Write: Writer

Buffered: BufferedReader / BufferedWriter


*The Decorator Pattern:

buffered classes don’t open files themselves. They wrap another stream and add buffering on top. In legacy code you’ll see whole chains like this:

new BufferedReader(new InputStreamReader(new FileInputStream("orders.txt"), StandardCharsets.UTF_8))
//  adds buffering     converts bytes → chars      reads raw bytes from the file



**The NIO.2 Files:

The NIO.2 Files class gives you each fully assembled chain in one call. These are the methods you’ll actually use:

BufferedReader reader = Files.newBufferedReader(path);                 // buffered, UTF-8

BufferedWriter writer = Files.newBufferedWriter(path);                 // buffered, UTF-8, overwrites

BufferedWriter writer = Files.newBufferedWriter(path,
        StandardOpenOption.CREATE, StandardOpenOption.APPEND);         // buffered, appends

OutputStream out = Files.newOutputStream(path);                        // UNBUFFERED raw bytes



**Try-With-Resources: Closing Done Right

A file stream holds an OS file handle, and the OS gives each process only a limited number of them. If you forget to close a stream,
the handle leaks. On a server that runs for weeks, enough leaked handles eventually produce “Too many open files”, and the service stops working.

In the exceptions module you saw the old fix: close it in finally. The modern fix is try-with-resources:


try (BufferedWriter writer = Files.newBufferedWriter(path)) {   // declare the resource in parentheses
    writer.write("ORD-1");
    writer.newLine();
}   // writer.close() is called automatically here, whether the block succeeds or throws


It works with any class that implements AutoCloseable. All streams, readers, and writers do.

You can declare several resources, separated by semicolons: try (var in = ...; var out = ...).
They’re closed in reverse order: the last one opened is the first closed.

You can still add catch and finally blocks after it.

*Buffering raises the stakes:

with a BufferedWriter, your data sits in memory until the buffer fills up. Calling close() flushes the last partial buffer to disk.
If you don’t close it, that last chunk is lost, with no error.
You can also call writer.flush() manually to push the buffer to disk without closing.


**Reading line-by-line: Constant Memory:

Remember the warning that readAllLines loads the whole file(from Path/Files API lesson)? This is the alternative:


try (BufferedReader reader = Files.newBufferedReader(path)) {
    String line;
    while ((line = reader.readLine()) != null) {   // readLine() returns null at end of file
        // process ONE line; only this line (plus the 8 KB buffer) is in memory
    }
}

Pay attention to while loop. We first fetched a line and assigned it to line variable with (line = reader.readLine()) with using inner parentheses.
Then we checked this variable if it is null or not.

readLine() returns the line without its line break, and handles both \n and \r\n.

Whether the file is 1 MB or 50 GB, memory use stays the same. Internally, readAllLines uses this exact loop too;
the only difference is that it keeps every line in a list. (Java Streams add Files.lines(path), which comes later in the curriculum.)
*/
public class AccessLogDemo {

    public static void logWriter(Path file) throws IOException{

        try(BufferedWriter writer = Files.newBufferedWriter(file)){

            for(int i = 1; i<=100000; i++){

                if(i % 10 == 0){

                    writer.write("GET /products/"+ i + " 500");
                    writer.newLine();
                }

                else if (i % 7 == 0) {

                    writer.write("GET /products/"+ i + " 404");
                    writer.newLine();
                }

                else{

                    writer.write("GET /products/"+ i + " 200");
                    writer.newLine();
                }
                //We don't need to call close(). It will automatically be called in a compile-time finally block (compiler writes it).
            }
        }
    }

    public static void logReader(Path file) throws IOException{

        try(BufferedReader reader = Files.newBufferedReader(file)){

            String line = null;

            //Instead of putting counters like this, we can also perform count operation with Map:
            /*
            Counting with a Map: map.getOrDefault(key, 0) returns the value, or 0 if the key is missing.
            To count: counts.put(key, counts.getOrDefault(key, 0) + 1);.
            */
            Integer count200 = 0;
            Integer count500 = 0;
            Integer count404 = 0;

            Map<String, Integer> statusMap = new HashMap<>();

            while((line = reader.readLine()) != null){

                //The last word of a line: line.substring(line.lastIndexOf(' ') + 1). lastIndexOf finds the position of the last space;
                // the result is everything after it.
                if(line.substring(line.lastIndexOf(' ') + 1).equals("200")){

                    count200++;
                }
                else if (line.substring(line.lastIndexOf(' ') + 1).equals("500")) {

                    count500++;
                }
                else if(line.substring(line.lastIndexOf(' ') + 1).equals("404")){

                    count404++;
                }
            }
            statusMap.put("Status 200", count200);
            statusMap.put("Status 500", count500);
            statusMap.put("Status 404", count404);

            System.out.println("Map: " + statusMap + "\nTotal lines: " + (count200 + count404 + count500));
        }
    }

    public static void binWriter(Path fileBin) throws IOException{

        try(OutputStream out = Files.newOutputStream(fileBin)){

            //Timing: long start = System.nanoTime();, then later (System.nanoTime() - start) / 1_000_000 gives elapsed milliseconds.
            // Underscores in number literals (1_000_000) are just for readability, and the compiler ignores them.
            long start = System.nanoTime();

            for(long bytes = 1; bytes <= 1000000; bytes++){

                //raw byte: out.write(65) writes the character A.
                out.write(65);
            }
            long result = (System.nanoTime() - start)/1000000;

            System.out.println("Time result of Files.newOutputStream(): "+ result);
        }

        try(OutputStream out = new BufferedOutputStream(Files.newOutputStream(fileBin))){

            long start = System.nanoTime();

            for(long bytes = 1; bytes <= 1000000; bytes++){

                out.write(65);
            }
            long result = (System.nanoTime() - start)/1000000;

            System.out.println("Time result of new BufferedOutputStream(): "+ result);
        }
    }


    public static void main(String[] args) throws IOException {

        Path baseDir = Path.of("data");

        //We already had a directory called "data".
        Files.createDirectories(baseDir);

        Path file = baseDir.resolve("access.log");

        logWriter(file);

        logReader(file);

        Path fileBin = baseDir.resolve("bytes.bin");

        binWriter(fileBin);

    }
}
