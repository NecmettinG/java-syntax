package com.javatutorial.concurrency.threads;

/*

Threads and Runnable


1. What a Thread Is

A thread is an independent path of execution inside your program. You've been running on one all along:
every main method runs on a thread called main, which is why your stack traces say Exception in thread "main".


You already know the memory model that makes threads tricky:

*Each thread has its own stack: Its own stack frames, local variables, and parameters.
Two threads calling the same method each get separate copies of its locals.

*All threads share one heap: Every object, every field, every static variable is visible to every thread.


So local variables are naturally safe, and shared objects are where the trouble starts.
That's why "shared mutable state is the enemy" has been your rule since the utility class lesson.
In this module it stops being a style rule and becomes a correctness rule.



2. Creating a Thread: Runnable

The task a thread runs is described by java.lang.Runnable. You met it in the lambda lesson: a functional interface with one method, void run().


Runnable task = () -> System.out.println("Hello from " + Thread.currentThread().getName());

Thread worker = new Thread(task, "worker-1");   // the task, plus a name for logs and stack traces
worker.start();                                  // a new thread begins running task.run()


*Thread.currentThread() returns the thread that is executing this line right now. .getName() gives its name.

*Always name your threads. "worker-1" in a log or stack trace tells you something; the default "Thread-7" doesn't.



3. start() vs. run(): The Classic Mistake

worker.run();     // ❌ just a normal method call: runs task on the CURRENT thread (main)
worker.start();   // ✅ asks the JVM to create a new thread, which then calls run()

run() is an ordinary method, so calling it directly creates no new thread.
It compiles, it runs, and it prints the right text, just on the wrong thread. It's easy to miss because nothing fails.

Important: A thread can only be started once. Calling start() a second time throws IllegalThreadStateException, even after the thread has finished.
To run the task again, create a new Thread.



4. The Thread Lifecycle

thread.getState() returns a Thread.State enum:

STATE                                       MEANING

NEW                                         created, start() not called yet

RUNNABLE                                    running, or ready to run and waiting for a CPU core

BLOCKED                                     waiting to enter a locked section (next sub-topics).

WAITING                                     waiting indefinitely, for example in join()

TIMED_WAITING                               waiting with a time limit, for example in sleep(500)

TERMINATED                                  run() has finished (normally or with an exception)


thread.isAlive() is true from start() until the thread is terminated.



5. Core Tools: sleep, join, Daemon Threads

Thread.sleep(500);        // pause the CURRENT thread for ~500 ms; throws InterruptedException (checked)
worker.join();            // the current thread waits until 'worker' has finished; also throws InterruptedException
worker.join(1000);        // wait at most 1000 ms


InterruptedException inside a Runnable. run() declares no checked exceptions, so a Runnable lambda can't let InterruptedException escape.
It must catch it. That's the checked-exceptions-in-lambdas rule from the lambda lesson. Section 7 shows the correct way to catch it.
In main, you can simply declare throws InterruptedException.

join() is how one thread waits for another's result.
Without it, main carries on immediately after start() and may print results before the workers have produced them.


Daemon threads: The JVM keeps running as long as any non-daemon thread is still alive.
Threads you create are non-daemon by default, so a forgotten worker in an infinite loop keeps your program running forever.
A daemon thread is a background helper: when only daemon threads remain, the JVM exits and stops them immediately, mid-task.

helper.setDaemon(true);   // must be called BEFORE start()


Use daemon threads only for work that may be abandoned without harm (a cache-refresh ticker, for example), never for writing files,
since a daemon can be cut off mid-write.



6. Order Is Not Guaranteed

Once several threads are running, the operating system's scheduler decides which one runs when, and on which core.
The interleaving changes from run to run:

new Thread(() -> System.out.println("A"), "a").start();
new Thread(() -> System.out.println("B"), "b").start();
// prints A then B ... or B then A. Both are correct.


The order of start() calls is not the order of execution. If one step must happen after another, you have to coordinate it explicitly
(join() for now; better tools come later in this module).
A program that "always worked" on your laptop can behave differently on a server with more cores.



7. Stopping a Thread: Interruption

Java has no safe way to force-kill a thread.
(Thread.stop() was deprecated for decades because it could leave objects half-updated. Since Java 20 it just throws UnsupportedOperationException.)
Stopping is cooperative: you ask a thread to stop, and the thread decides how to clean up and exit.

worker.interrupt();   // sets the worker's "interrupted" flag


The worker notices in one of two ways:

1) If it's blocked in sleep, join, or wait, that method immediately throws InterruptedException and clears the flag.

2) If it's busy computing, it must check the flag itself: Thread.currentThread().isInterrupted().

The standard pattern for a long-running task:

Runnable task = () -> {
    while (!Thread.currentThread().isInterrupted()) {
        // do one unit of work
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();   // restore the flag that the exception cleared
            break;                                // then leave the loop and finish
        }
    }
    System.out.println("Cleaned up, stopping");
};


Never swallow InterruptedException with an empty catch. The exception cleared the flag, so if you ignore it, the stop request is lost.
Code further up the call stack (a loop, a thread pool) will never learn that someone asked this thread to stop.
If you can't stop right there, at least restore the flag with Thread.currentThread().interrupt().



8. Exceptions in Threads

An uncaught exception ends only the thread it happened in. The JVM prints its stack trace, headed Exception in thread "<name>",
and every other thread, including main, keeps running.
(That's the correction from the beginning of our sessions: an uncaught exception is never silent; the trace is printed.)

The consequence: main doesn't find out unless it checks. A worker can die while main carries on and reports success.
Production code catches exceptions inside the task (try-catch inside lambda),
or registers a handler with thread.setUncaughtExceptionHandler((t, e) -> log.error(...)) so failures reach the logs.



9. Preview: Why Shared State Breaks

count++;


looks like one step, but it's three: read count from memory, add 1, write it back. Two threads can interleave those steps:

Thread A reads 5
Thread B reads 5
Thread A writes 6
Thread B writes 6     ← one increment lost


This is a race condition: the result depends on the timing of the threads. It produces no exception and no warning.
The numbers are just wrong, by different amounts on different runs. You'll see it in Part 5 of the challenge, and fixing it is the next sub-topic.



10. Threads in Spring Boot

You'll rarely create Thread objects in a Spring application, but threads are everywhere:

*Every HTTP request runs on its own thread from the embedded Tomcat server's thread pool (up to 200 threads by default).
Fifty simultaneous requests means fifty threads running your controller and service code at the same time.

*Spring beans are singletons, so those fifty threads share one instance of each @Service.
A mutable field in a service (private int requestCount;) is exactly the shared counter from section 9. That's why services should be stateless.

*Creating a thread is expensive. A platform thread is backed by an OS thread with its own stack (typically around 1 MB reserved).
Production code reuses threads through thread pools (ExecutorService), and Java 21 adds lightweight virtual threads. Both come later in this module.
Spring Boot 3.2+ can switch request handling to virtual threads with one property, spring.threads.virtual.enabled=true.
*/

/*
Thread/Runnable Challenge

All methods are public static in a class ThreadLab. main may declare throws InterruptedException.



Helper (write this first; Parts 2–4 use it):

*public static void pause(long millis): calls Thread.sleep(millis). If it's interrupted,
restore the flag with Thread.currentThread().interrupt() and return (don't rethrow, don't print).



Part 1: run() vs. start().

*public static Runnable printerTask(String label): returns a Runnable that prints label + " running on " + Thread.currentThread().getName().

*In main:
    1)Create Thread t = new Thread(printerTask("A"), "worker-A");
    2)Call t.run(). Then call t.start() and t.join(). Compare the two printed lines.
    3)Call t.start() again in a try/catch for IllegalThreadStateException, and print the exception.



Part 2: Lifecycle.

*Create a thread named "sleeper" whose task is () -> pause(500).

*Print its getState(): before start(); right after start() followed by pause(100) in main; and after join(). Also print isAlive() after join().



Part 3: Sequential vs. parallel.

*public static Runnable orderTask(String orderId, long workMillis):
returns a Runnable that prints "start " + orderId + " on " + <thread name>, calls pause(workMillis), then prints "done " + orderId.

*Sequential: for ORD-1, ORD-2, ORD-3 (300 ms each), create each thread, start() it, and join() it before creating the next.
Measure the total time with System.nanoTime() and print it in ms.

*Parallel: create all three threads, start() all three, then join() all three. Measure and print the time.

*Name the threads "order-1", "order-2", "order-3".
Run the program two or three times and compare the order of the start/done lines in the parallel section.



Part 4: Interruption and an uncaught exception.

*public static Runnable heartbeatTask():
returns a Runnable that loops while the current thread isn't interrupted, printing "heartbeat on " + <thread name> and then sleeping 200 ms.
Use Thread.sleep directly here, not pause, with the try/catch pattern from section 7, and print "heartbeat stopping" after the loop ends.

    *In main: start it on a thread named "heartbeat", pause(700), call interrupt(), then join(). Print isAlive().

*Create a thread named "payment-worker" whose task throws new IllegalStateException("payment gateway down").
Start it, join() it, then print "main is still running".



Part 5: The race condition.

*A nested class public static class Counter with a private int count field, public void increment() (does count++), and public int get().

*public static int raceExperiment(int incrementsPerThread) throws InterruptedException:
creates one Counter, starts two threads that each call increment() incrementsPerThread times, joins both, and returns counter.get().

*In main, call raceExperiment(1_000_000) five times in a loop, and print each result.
*/

public class ThreadLab {


    //Part 5:
    public static class Counter{

        private int count = 0;

        public void increment(){

            count++;
        }

        public int get(){

            return count;
        }
    }


    public static void main(String[] args) throws InterruptedException{

        //Part 1:

        //Thread creation
        //printerTask(...) returns a Runnable lambda, so we are going to use it in thread t. Also that thread's name will be "worker-A".
        //Always name your threads. "worker-A" in a log or stack trace tells you something; the default "Thread-7" doesn't.
        Thread t = new Thread(printerTask("A"), "worker-A"); // a runnable, plus a name for logs and stack traces

        //Output: A running on main
        t.run(); // ❌ just a normal method call: runs task on the CURRENT thread (main)

        //Output: A running on worker-A
        t.start(); // ✅ asks the JVM to create a new thread, which then calls run()

        t.join(); // the current thread waits until 'worker' has finished; also throws InterruptedException


        try{

            /*A thread can only be started once. Calling start() a second time throws IllegalThreadStateException,-
            -even after the thread has finished. To run the task again, create a new Thread.*/
            t.start();
        }
        catch(IllegalThreadStateException e){

            System.out.println("Error for thread t: "+ e);
        }


        //Part 2:

        //Thread creation. Thread's constructor takes lambda as first parameter, name as second parameter.
        Thread sleeper = new Thread(() -> pause(500), "sleeper");

        //State: NEW: created, start() not called yet
        System.out.println("State of sleeper before start(): "+sleeper.getState());

        sleeper.start(); //Schedules this thread to begin execution. The thread will execute independently of the current thread.

        //State: RUNNABLE: running, or ready to run and waiting for a CPU core
        System.out.println("State of sleeper after start(): "+sleeper.getState());

        pause(100);

        //State: TIMED_WAITING: waiting with a time limit, for example in sleep(500).
        System.out.println("State of sleeper after pause(100): "+sleeper.getState());

        sleeper.join(); //waits for this thread to terminate.

        //State: TERMINATED: run() has finished (normally or with an exception)
        System.out.println("State of sleeper after join(): "+sleeper.getState());

        //thread.isAlive() is true from start() until the thread is terminated.
        System.out.println("Is sleeper alive after join(): "+sleeper.isAlive()); //false



        //Part 3:

        //Sequential Creation-Execution:
        long start = System.nanoTime();


        Thread order1S = new Thread(orderTask("ORD-1S", 300), "order-1S");

        //start ORD-1S on order-1S
        //done ORD-1S
        order1S.start();

        order1S.join();


        Thread order2S = new Thread(orderTask("ORD-2S", 300), "order-2S");

        //start ORD-2S on order-2S
        //done ORD-2S
        order2S.start();

        order2S.join();


        Thread order3S = new Thread(orderTask("ORD-3S", 300), "order-3S");

        //start ORD-3S on order-3S
        //done ORD-3S
        order3S.start();

        order3S.join();


        //916 ms. As you can see, all prints are ordered and sequential.
        System.out.println("Sequential thread creation total time: "+ (System.nanoTime() - start)/1000000 + " ms");


        //Parallel creation-execution:
        start = System.nanoTime();

        Thread order1P = new Thread(orderTask("ORD-1P", 300), "order-1P");
        Thread order2P = new Thread(orderTask("ORD-2P", 300), "order-2P");
        Thread order3P = new Thread(orderTask("ORD-3P", 300), "order-3P");

        /*
        Once several threads are running, the operating system's scheduler decides which one runs when, and on which core.
        The order of start() calls is not the order of execution. If one step must happen after another, you have to coordinate it explicitly.
        A program that "always worked" on your laptop can behave differently on a server with more cores.
        */
        //start ORD-1P on order-1P
        //start ORD-2P on order-2P
        //start ORD-3P on order-3P
        //done ORD-1P
        //done ORD-3P
        //done ORD-2P
        order1P.start();
        order2P.start();
        order3P.start();

        order1P.join();
        order2P.join();
        order3P.join();

        //316 ms. As you can see, order is not sequential while printing "done ORD-<N>P"
        System.out.println("Parallel thread creation total time: "+ (System.nanoTime() - start)/1000000 + " ms");



        //Part 4:

        Thread heartbeat = new Thread(heartbeatTask(), "heartbeat");

        heartbeat.start();

        pause(700);

        heartbeat.interrupt();

        heartbeat.join();

        System.out.println("is heartbeat alive: "+ heartbeat.isAlive());



        Thread paymentWorker = new Thread(()-> {throw new IllegalStateException("payment gateway down");}, "payment-worker");

        //We can still see "main is still running" output after paymentWorker throws IllegalStateException:
        /*
        main is still running
        Exception in thread "payment-worker" java.lang.IllegalStateException: payment gateway down
	        at com.javatutorial.concurrency.threads.ThreadLab.lambda$main$1(ThreadLab.java:144)
	        at java.base/java.lang.Thread.run(Thread.java:1583)
        */
        paymentWorker.start();
        paymentWorker.join();
        System.out.println("main is still running");

        /*If you pay attention, order of the exception and "main is still running" is inverse. Exception was supposed to come first. Why is that?

        The stack trace goes to System.err, and your println goes to System.out. They're two separate output streams,
        and IntelliJ's console merges them as they arrive.
        (Error output is the red text.) The order you see on screen doesn't reliably show the order in which things happened.

        The exception came first; it was just displayed second.
        */



        //Part 5:

        for(int x = 0; x < 5; x++){

            System.out.println("counter: " + raceExperiment(1000000));
        }
    }

    //Helper:
    public static void pause(long millis){


        try{
            // pause the CURRENT thread for demanded ms; throws InterruptedException (checked)
            Thread.sleep(millis);
        }
        catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }

    }

    //Part 1:
    public static Runnable printerTask(String label){

        //Runnable task = () -> System.out.println(label + " running on " + Thread.currentThread().getName());

        //Thread.currentThread() returns the thread that is executing this line right now. .getName() gives its name.
        return () -> System.out.println(label + " running on " + Thread.currentThread().getName());
    }

    public static Runnable orderTask(String orderId, long workMillis){

        return () -> {
            System.out.println("start " + orderId + " on " + Thread.currentThread().getName());

            pause(workMillis);

            System.out.println("done " + orderId);
        };
    }

    //Part 4:
    public static Runnable heartbeatTask(){

        return () -> {

            while(!Thread.currentThread().isInterrupted()){

                try{

                    System.out.println("heartbeat on " + Thread.currentThread().getName());

                    Thread.sleep(200);
                }
                catch (InterruptedException e) {

                    Thread.currentThread().interrupt();
                    break;
                }
            }
            System.out.println("heartbeat stopping");
        };
    }

    //Part 5:
    public static int raceExperiment(int incrementsPerThread) throws InterruptedException{

        Counter counter = new Counter();

        Thread counterThread1 = new Thread(()->{
            for(int i = 0; i < incrementsPerThread; i++) counter.increment();}, "counter-thread1");

        Thread counterThread2 = new Thread(()->{
            for(int i = 0; i < incrementsPerThread; i++) counter.increment();}, "counter-thread2");

        counterThread1.start();
        counterThread2.start();

        counterThread1.join();
        counterThread2.join();

        return counter.get();
    }
}

/*
Part 6: Predictions. Answer both before running them.

a) In Part 5, what number should the experiment return if there were no race condition? Will it print that number?
Will all five runs print the same value? Explain why.

Answer: It would return 2000000 for every loop. Because there won't be any race condition. Such as if we initally start counterThread1, then join it,
main thread will wait for counterThread1 to finish. So count will be 1000000. If we repeat it with counterThread2, count will be 2000000.

The underlying misunderstanding: join() makes only the calling thread wait. counterThread1.join() blocks main until thread 1 finishes.
It has no effect on thread 2, which keeps running the whole time, interleaving its count++ steps with thread 1's (section 9).


b) What happens when this runs as the whole of main? Does the program end? Roughly how many tick lines appear?
And what changes if you delete the setDaemon(true) line?

Thread ticker = new Thread(() -> {
    while (true) {
        System.out.println("tick");
        pause(100);
    }
}, "ticker");
ticker.setDaemon(true);
ticker.start();

pause(350);
System.out.println("main done");


Answer: ticker is set as daemon. JVM keeps running until there is no non-daemon threads running.
There is no non-daemon threads in the code snippet so after the "System.out.println("main done");",
program will be finished and ticker will be terminated even if it is in middle of a task. There will be some "tick" outputs as well.
If we delete "ticker.setDaemon(true);", ticker will be a non-daemon. And while loop's condition is always true. So it will print "tick" forever.

One precise point: main is a non-daemon thread. The JVM exits because when main finishes, it was the last non-daemon thread,
leaving only the daemon ticker. Without setDaemon(true), main done still prints and the main thread ends,
but the non-daemon ticker keeps the JVM alive, and it prints tick until you press Stop in IntelliJ.
*/
