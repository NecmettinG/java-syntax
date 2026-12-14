package com.javatutorial.io.streams;

import java.io.*;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/*
Use one class, StreamsLab, with helper methods. main may declare throws IOException. Create data with createDirectories first.


Part 1: Byte anatomy. For each of "A", "ş", "€", print on one line:

*the length(),
*the UTF-8 byte count,
*Arrays.toString(bytes) (signed),
*the unsigned values (loop with b & 0xFF).


Part 2: The mojibake lab. Write "Şeker Çikolata Öğrenci" to data/turkish.txt using Files.writeString (UTF-8). Then read it back three ways:

1) Files.readString(path, StandardCharsets.UTF_8) → print it
2) new String(Files.readAllBytes(path), StandardCharsets.ISO_8859_1) → print it
3) Files.readString(path, StandardCharsets.US_ASCII) inside a try/catch for MalformedInputException → print the exception


Part 3: Copy a binary file the right way and the wrong way.

1) Create data/all-bytes.bin containing all 256 byte values: out.write(i) for i from 0 to 255, using an OutputStream.

2) Write copyBinary(Path source, Path target) using the 8192-byte buffer loop from section 4, with both streams in one try-with-resources.
Copy to data/copy-right.bin.

3) Write copyAsText(Path source, Path target) using InputStreamReader / OutputStreamWriter (UTF-8),
copying one character at a time with read()/write(int). Copy to data/copy-wrong.bin.

4) For each copy, print its size (Files.size) and whether it’s identical to the original:
Arrays.equals(Files.readAllBytes(a), Files.readAllBytes(b)).
*/

public class StreamsLab {

    //part 2:
    public static void mojibakeLab(Path file) throws IOException {

        Files.writeString(file, "Şeker Çikolata Öğrenci");

        System.out.println(Files.readString(file, StandardCharsets.UTF_8));

        /*Mojibake. Text written in UTF-8 and decoded as ISO-8859-1 turns “Şeker” into garbage like “Ã…Ÿeker”.
        ISO-8859-1 maps every possible byte to some character, so this decoding never fails. It’s silently wrong.*/
        System.out.println(new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1));

        try{

            System.out.println(Files.readString(file, StandardCharsets.US_ASCII));
        }
        catch(MalformedInputException e){

            System.out.println("Error: " + e);
        }
    }

    public static void copyBinary(Path source, Path target) throws IOException{

        /*Backend context: a Spring MultipartFile upload gives you an InputStream, which is bytes, because an upload could be an image.
        HTTP bodies are bytes too; the Content-Type: application/json; charset=UTF-8 header tells the server how to decode them.*/
        try(InputStream in = Files.newInputStream(source); OutputStream out = Files.newOutputStream(target)){

            //Reading Bytes Efficiently: The Copy Loop
            byte[] buffer = new byte[8192];
            int n;
            while((n = in.read(buffer)) != -1){ // returns how many bytes it read, or -1 at end of stream

                out.write(buffer, 0, n); // write ONLY the n bytes that were actually read
            }
        }

        System.out.println("The size of all-bytes.bin: " + Files.size(source));
        System.out.println("The size of copy-right.bin: " + Files.size(target));
        System.out.println("Are they identical to each other? (copyBinary): " + Arrays.equals(Files.readAllBytes(source), Files.readAllBytes(target)));
    }

    public static void copyAsText(Path source, Path target) throws IOException{

        /*Character streams (Reader / Writer) decode bytes into characters when reading, and encode characters into bytes when writing,
         using a charset.*/

        //The legacy bridge InputStreamReader silently replaces invalid bytes with � (U+FFFD, the “replacement character”).

        /*The binary rule: never read a binary file through a Reader. Bytes that aren’t valid text get replaced or misread,
        and the file is corrupted for good.*/

        /*Files.newBufferedReader(path, charset) and Files.newBufferedWriter(path, charset) build these bridges for you, already buffered.*/
        try(Reader reader = new InputStreamReader(Files.newInputStream(source), StandardCharsets.UTF_8);
            Writer writer = new OutputStreamWriter(Files.newOutputStream(target), StandardCharsets.UTF_8)
        ){

            int c;
            //one character as an int, or -1 at end of stream.
            //InputStream.read() returns an int, not a byte. It needs 256 possible byte values (returned as 0–255),
            //plus a 257th signal for “end of stream,” which is -1. A byte can’t represent all of those.
            while ((c = reader.read()) != -1) {

                // write one character
                writer.write(c);
            }

            /*
            copy-wrong.bin exactly 512 bytes. The real reason is UTF-8’s own rules:

            Step 1: Bytes 0–127 (128 bytes). In UTF-8, every byte below 128 is a complete single-byte character (ASCII).
            Each one decodes to a character and encodes back to exactly 1 byte.
            → 128 × 1 = 128 bytes, unchanged.

            Step 2: Bytes 128–255 (128 bytes). In UTF-8, these are never valid on their own:

            *128–191 are continuation bytes, valid only after a lead byte. Here they appear with no lead byte.
            *192–255 are lead bytes, which must be followed by continuation bytes. Here each one is followed by another lead byte (or is a value UTF-8 never uses at all).

            So each of these 128 bytes is invalid, and the lenient decoder replaces each one with � (U+FFFD). The writer then encodes � as 3 bytes.
            → 128 × 3 = 384 bytes.

            Total: 128 + 384 = 512.
            */
        }

        System.out.println("The size of all-bytes.bin: " + Files.size(source));
        System.out.println("The size of copy-wrong.bin: " + Files.size(target));
        System.out.println("Are they identical to each other? (copyAsText): " + Arrays.equals(Files.readAllBytes(source), Files.readAllBytes(target)));
    }

    public static void main(String[] args) throws IOException {

        Path baseDir = Path.of("data");

        Files.createDirectories(baseDir);

        Path file = baseDir.resolve("turkish.txt");


        Path fileBin = baseDir.resolve("all-bytes.bin");

        //Byte streams (InputStream / OutputStream) move raw bytes and never interpret them.
        //Use them for images, PDFs, ZIPs, and uploads; that is, anything that isn’t text.
        /*
        Getting the streams:

        InputStream in = Files.newInputStream(path);
        OutputStream out = Files.newOutputStream(path);
        byte[] all = Files.readAllBytes(path);    // whole file into memory, like readAllLines for bytes
        Files.write(path, bytes);                 // write a byte[]
        */
        try(OutputStream out = Files.newOutputStream(fileBin)){

            for(int i = 0; i<=255; i++){

                // write one character.
                out.write(i);
            }
        }

        //Part 1:
        String[] charList = {"A", "ş", "€"};

        byte[] bytes;

        for(String element : charList){

            System.out.println("For element " + element + ":");

            //It prints the count of the characters.
            System.out.println("length(): "+element.length());

            bytes = element.getBytes(StandardCharsets.UTF_8); // encode: String → bytes. Bytes stored in a bytes array.

            //The length of the character as bytes:
            System.out.println("the UTF-8 byte count: "+bytes.length);

            //A Java byte holds −128 to 127, not 0 to 255. So the byte C5 (197 unsigned) prints as −59:
            System.out.println("Arrays.toString(bytes) (signed):" + Arrays.toString(element.getBytes(StandardCharsets.UTF_8))); // [-59, -97]

            //To see the unsigned value, use b & 0xFF. That widens the byte to an int and keeps only the low 8 bits: (-59) & 0xFF gives 197.
            System.out.println("the unsigned values (loop with b & 0xFF):");
            for(byte b : bytes){

                int unsigned = b & 0xFF;
                System.out.print(unsigned + " ");
            }
            System.out.println();
        }

        mojibakeLab(file);

        copyBinary(fileBin, baseDir.resolve("copy-right.bin"));

        copyAsText(fileBin, baseDir.resolve("copy-wrong.bin"));
    }
}
