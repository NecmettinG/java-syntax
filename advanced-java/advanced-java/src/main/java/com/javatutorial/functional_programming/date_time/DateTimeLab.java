package com.javatutorial.functional_programming.date_time;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/*
1. The Legacy API, and Why It Was Replaced

Before Java 8, java.util.Date and Calendar were used for date operations. You'll still see them in old code and some libraries.
They had three serious problems, and each one ties to something you've already learned:

Mutable: date.setTime(...) changes the object in place. If a Date was passed into a constructor and stored, the caller could change it later.
That's the defensive-copying problem from the immutability lesson.

Not thread-safe: The old formatter, SimpleDateFormat, keeps internal state while it works.
A static final SimpleDateFormat shared by all requests in a server produces corrupted dates under load.
That's the static-shared-state race condition from the utility class lesson, and it was a common production bug.

Confusing design: Calendar months start at 0, so January is 0 and December is 11. A Date has no time zone,
but its toString() prints in the server's zone anyway.



2. The Types: Pick the One That Matches the Question:

java.time splits "a date or time" into separate types, so each type says exactly what it represents:

Type                                                Example                                                     Meaning

LocalDate                                           2026-12-08                                                  a calendar date, no time, no zone

LocalTime                                           16:14                                                       a wall-clock time, no date, no zone

LocalDateTime                                       2026-12-08T16:14                                            date + time, no zone

ZonedDateTime                                       2026-12-08T16:14+03:00[Europe/Istanbul]                     date+time in a named zone, with its rules

OffsetDateTime                                      2026-12-08T16:14+03:00                                      date + time + a fixed offset

Instant                                             2026-12-08T13:14:00Z                                        one exact point on the global timeline (UTC)

Duration                                            PT26H35M                                                    an amount of time: hours, minutes, seconds

Period                                              P1Y2M3D                                                     an amount of calendar: years, months, days


"Local" means "without a time zone," not "in my local zone." A LocalDateTime of 2026-12-08T16:14 doesn't say where, so it isn't a specific moment.
It's 16:14 in Istanbul, and also 16:14 in Tokyo, nine hours apart in real time.

How to choose:

*A birthday, a delivery date, a holiday → LocalDate
*Opening hours (09:00) → LocalTime
*When something happened (an order was placed, a payment was made) → Instant
*Showing a moment to a user in their zone → ZonedDateTime



3. Creating Values, and Immutability

LocalDate date = LocalDate.of(2026, 12, 8);                // months are 1-based: 12 = December
LocalDate same = LocalDate.of(2026, Month.DECEMBER, 8);    // Month is an enum (from the enum lesson)
LocalDate today = LocalDate.now();                          // today, in the system default zone
LocalDate parsed = LocalDate.parse("2026-12-08");          // ISO-8601 format
LocalDateTime dt = LocalDateTime.of(2026, 12, 8, 16, 14);   //2026-12-08T16:14
Instant moment = Instant.parse("2026-12-08T13:14:00Z");    // the Z means UTC
Instant nowUtc = Instant.now();


Invalid values fail at once. LocalDate.of(2026, 2, 30) throws DateTimeException, which is unchecked.

Printing uses ISO-8601. toString() gives 2026-12-08 and 2026-12-08T16:14. Seconds are left out when they're zero.


Immutability catches people out the same way String does:

date.plusDays(5);            // ❌ returns a NEW date, which is thrown away; 'date' is unchanged
date = date.plusDays(5);     // ✅ keep the result

The with... methods return a copy with one field changed: date.withDayOfMonth(1) gives the first day of that month.



4. Arithmetic and Comparison

date.plusDays(3);  date.minusWeeks(1);  date.plusMonths(1);  date.plusYears(1);

date.isBefore(other);  date.isAfter(other);  date.isEqual(other);
date.compareTo(other);                       // LocalDate implements Comparable

date.getDayOfWeek();                         // a DayOfWeek enum: MONDAY ... SUNDAY
date.getMonth();  date.getYear();  date.getDayOfMonth();


Month-end clamping: Months have different lengths, so plusMonths adjusts to the last valid day:
LocalDate.of(2026, 1, 31).plusMonths(1) is 2026-02-28, not an error.


Measuring the gap between two dates:

long days = ChronoUnit.DAYS.between(start, end);   // TOTAL days between them (a long)
Period p = Period.between(start, end);             // split into years, months, AND days
p.getMonths();
p.getDays();                                        // only the "days" PART, not the total

That last line is a classic bug. Period.between(Jan 1, Mar 5) is P2M4D: 2 months and 4 days. getDays() returns 4, not 63.
For "how many days until...", use ChronoUnit.DAYS.between.


Duration works with exact time units:

Duration d = Duration.between(startInstant, endInstant);
d.toMinutes();          // total minutes
d.toHours();            // total whole hours
d.toMinutesPart();      // the minutes left after removing whole hours (Java 9+)
Duration.ofMinutes(90); Duration.ofHours(2);



5. Time Zones

An Instant is what happened. A zone only decides how it's displayed:

Instant placed = Instant.parse("2026-12-08T13:14:00Z");

placed.atZone(ZoneId.of("Europe/Istanbul"));    // 2026-12-08T16:14+03:00[Europe/Istanbul]
placed.atZone(ZoneId.of("America/New_York"));   // 2026-12-08T08:14-05:00[America/New_York]


Same instant, different local times. Two conversion methods sound similar but do different things:

zdt.withZoneSameInstant(otherZone);   // SAME moment, shown in another zone (the clock reading changes)
zdt.withZoneSameLocal(otherZone);     // SAME clock reading, in another zone (a DIFFERENT moment)


Use region IDs like "Europe/Istanbul", not abbreviations like "EST". A region ID carries the zone's full history of rules,
including daylight saving time (DST).


Daylight Saving Time: Duration vs. Period

Turkey has stayed on +03:00 all year since 2016, but most of Europe and North America change their clocks.
In 2026, Berlin springs forward on March 29: at 02:00 the clocks jump to 03:00, so that day is only 23 hours long.
That's where the two amount types differ:

*Duration.ofDays(1) is exactly 24 hours of real time.
*Period.ofDays(1) is one calendar day: the same clock time on the next day, however many real hours that takes.

Both can be added to a ZonedDateTime with zdt.plus(...). Across a DST change, the results differ by an hour (Prediction b).


The Backend Rule:

Store moments as Instant (UTC). Convert to the user's zone only for display.

*ZoneId.systemDefault() is the server's zone. It's often UTC in Docker containers and something else on your laptop,
so never rely on it for business logic.

*Two servers in different zones storing LocalDateTime.now() produce values that can't be compared.

*With Hibernate 6, Instant maps to a timestamp column with time zone, and LocalDate maps to a DATE column.


Testability:

LocalDate.now() inside a method gives a different answer every day, so you can't write a fixed test for it.
The usual solutions are to pass "today" in as a parameter (as the challenge does), or to inject a java.time.Clock and call LocalDate.now(clock).
In tests, Clock.fixed(...) freezes time. Spring services often have a Clock bean for exactly this reason.



6. Formatting and Parsing (Formatting turns date into String with a certain format, Parsing vice versa.)

private static final DateTimeFormatter TR = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

String text = dt.format(TR);                       // "08.12.2026 16:14"
LocalDateTime back = LocalDateTime.parse(text, TR);


DateTimeFormatter is immutable and thread-safe, so a static final formatter is exactly the right design. That's the opposite of SimpleDateFormat.


Pattern letters (they're case-sensitive, and that matters):

Letters                                                Meaning                                                              Example

dd / d                                                 day of month (padded / not padded)                                   08 / 8

MM / MMMM                                              month number / full month name                                       12 / December

yyyy or uuuu                                           year                                                                 2026

HH                                                     hour, 0–23                                                           16

hh + a                                                 hour, 1–12, plus AM/PM                                               04 PM

mm                                                     minute                                                               14

ss                                                     second                                                               00

EEEE                                                   day-of-week name                                                     Tuesday

xxx                                                    offset                                                               +03:00


MM is month and mm is minute. Mixing them up compiles fine and produces wrong dates (Prediction c).


Localized names: pass a Locale:

DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale.forLanguageTag("tr"))
// LocalDate.of(2026, 12, 8) → "8 Aralık 2026, Salı"


Parsing failures throw DateTimeParseException, which is unchecked (a subclass of DateTimeException).


Strict Parsing

By default, parsing uses the SMART resolver style, which quietly "fixes" some impossible dates. With the pattern dd.MM.yyyy,
the input 31.02.2026 doesn't fail. It becomes 2026-02-28. For user input, silently changing the date is worse than rejecting it.

To reject impossible dates:

DateTimeFormatter strict = DateTimeFormatter.ofPattern("dd.MM.uuuu")
        .withResolverStyle(ResolverStyle.STRICT);


Use uuuu, not yyyy, with STRICT. yyyy means "year of era," and in strict mode that needs an era (AD/BC) in the pattern too.
Without one, every input fails. uuuu is the plain year, and it works. (ResolverStyle is in java.time.format.)



7. In Spring Boot:

Spring Boot configures Jackson to read and write java.time types as ISO-8601 strings, such as "2026-12-08" and "2026-12-08T13:14:00Z".
That's the standard for JSON APIs. For a different format on one field, Jackson provides @JsonFormat(pattern = "dd.MM.yyyy"),
which is another runtime annotation read by reflection.
*/

/*
Date/Time Challenge

All methods are public static in a class DateTimeLab, except the formatters, which are private static final fields of the same class.


Part 1: Basics and immutability. In main:

1) Create LocalDate.of(2026, 12, 8) and print it, its getDayOfWeek(), and its getMonth().
2) Call date.plusDays(5); without assigning the result, then print date. Then assign it properly and print again.
3) Print LocalDate.of(2026, 1, 31).plusMonths(1).
4) Call LocalDate.of(2026, 2, 30) in a try/catch for DateTimeException, and print the exception.



Part 2: Business rules.

*public static LocalDate estimateDelivery(LocalDate orderDate, int businessDays): returns the date that is businessDays working days after orderDate,
skipping Saturdays and Sundays.
Hint: move forward one day at a time with a loop, counting only weekdays (compare getDayOfWeek() with DayOfWeek.SATURDAY and DayOfWeek.SUNDAY).

*public static boolean isReturnable(LocalDate deliveredOn, LocalDate today): returns true if today is within 14 days after delivery,
including day 14. (It takes today as a parameter instead of calling LocalDate.now(), so you can test it with fixed dates.)

Print:
*estimateDelivery for Tue 2026-12-08 + 3, Fri 2026-12-11 + 3, and Sat 2026-12-12 + 1. Work out the expected dates by hand first.
*isReturnable(2026-11-24, 2026-12-08) and isReturnable(2026-11-24, 2026-12-09).



Part 3: Zones and durations.

*A field private static final DateTimeFormatter USER_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm xxx");

*public static String formatForUser(Instant instant, ZoneId zone): converts the instant to that zone and formats it with USER_FORMAT.

*public static String formatDuration(Duration duration): returns a string like "26h 35m" (use toHours() and toMinutesPart()).


With Instant placed = Instant.parse("2026-12-08T13:14:00Z") and Instant shipped = Instant.parse("2026-12-09T15:49:00Z"):
1)Print formatForUser(placed, ...) for Europe/Istanbul, America/New_York, and Asia/Tokyo.
2)Print formatDuration(Duration.between(placed, shipped)).



Part 4: Formatting and parsing.

*A field private static final DateTimeFormatter TR_DATE, using the strict pattern from section 6.
(DateTimeFormatter strict = DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);)

*public static LocalDate parseTurkishDate(String text):
parses with TR_DATE. Catch DateTimeParseException and rethrow it as IllegalArgumentException("Invalid date: " + text, e), chaining the cause.


Then:
1) Print parseTurkishDate for "08.12.2026". Call it in separate try/catch blocks for "2026-12-08" and "31.02.2026", and print each message.
2) Parse "31.02.2026" again, this time with a plain DateTimeFormatter.ofPattern("dd.MM.yyyy") (the default SMART style), and print the result.
3) Print LocalDate.of(2026, 12, 8) formatted with the Turkish long pattern from section 6.
(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale.forLanguageTag("tr")) // LocalDate.of(2026, 12, 8) → "8 Aralık 2026, Salı")
*/

public class DateTimeLab {

    //Part 3
    private static final DateTimeFormatter USER_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm xxx");


    //Part 4
    //TR_DATE is in strict mode. It rejects impossible dates like "31.02.2026". You have to use uuuu instead of yyyy in strict mode.
    private static final DateTimeFormatter TR_DATE = DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args){

        System.out.println("LocalDate.now(): "+LocalDate.now()); //2026-12-09

        //Part 1.1
        LocalDate date = LocalDate.of(2026, 12, 8);

        System.out.println(date); //2026-12-08

        System.out.println(date.getDayOfWeek()); //TUESDAY (Enum)

        System.out.println(date.getMonth()); //DECEMBER (Enum)


        //Part 1.2

        //without assigning the result:
        date.plusDays(5); //this creates a new LocalDate. LocalDate is immutable.
        System.out.println(date); //2026-12-08

        //with assigning the result:
        LocalDate datePlusFiveDays = date.plusDays(5); //This time, we assign the newly created LocalDate to a LocalDate variable.
        System.out.println(datePlusFiveDays); //2026-12-13


        //Part 1.3

        //Month-end clamping
        System.out.println(LocalDate.of(2026, 1, 31).plusMonths(1)); //2026-02-28


        //Part 1.4
        try{

            //Actually, February is not 30 days. Throws DateTimeException.
            System.out.println(LocalDate.of(2026, 2, 30));
        }
        catch(DateTimeException e){

            System.out.println("Error for February= " + e); //Error for February= java.time.DateTimeException: Invalid date 'FEBRUARY 30'
        }


        //Part 2.1

        //Calculated as 11/12/2026
        System.out.println(estimateDelivery(LocalDate.of(2026, 12, 8), 3)); //2026-12-11

        //Calculated as 16/12/2026
        System.out.println(estimateDelivery(LocalDate.of(2026, 12, 11), 3)); //2026-12-16

        //Calculated as 14/12/2026
        System.out.println(estimateDelivery(LocalDate.of(2026, 12, 12), 1)); //2026-12-14


        //Part 2.2

        //14 days
        System.out.println(isReturnable(LocalDate.of(2026, 11, 24), LocalDate.of(2026, 12, 8)));

        //15 days
        System.out.println(isReturnable(LocalDate.of(2026, 11, 24), LocalDate.of(2026, 12, 9)));


        //Part 3
        Instant placed = Instant.parse("2026-12-08T13:14:00Z"); //The Z means UTC.

        Instant shipped = Instant.parse("2026-12-09T15:49:00Z");

        //Europe/Istanbul: 08.12.2026 16:14 +03:00
        System.out.println("Europe/Istanbul: "+formatForUser(placed, ZoneId.of("Europe/Istanbul")));

        //America/New_York: 08.12.2026 08:14 -05:00
        System.out.println("America/New_York: "+formatForUser(placed, ZoneId.of("America/New_York")));

        //Asia/Tokyo: 08.12.2026 22:14 +09:00
        System.out.println("Asia/Tokyo: "+formatForUser(placed, ZoneId.of("Asia/Tokyo")));

        //Duration between placed and shipped: 26h 35m
        System.out.println("Duration between placed and shipped: "+formatDuration(Duration.between(placed, shipped)));


        //Part 4

        //Turkish date of 08.12.2026: 2026-12-08
        System.out.println("Turkish date of 08.12.2026: "+parseTurkishDate("08.12.2026"));

        try{

            System.out.println("Turkish date of 2026-12-8: "+parseTurkishDate("2026-12-8"));
        }
        catch(IllegalArgumentException e){

            //Error for 2026-12-8: java.lang.IllegalArgumentException: Invalid date: 2026-12-8
            System.out.println("Error for 2026-12-8: " + e);
        }

        try{

            System.out.println("Turkish date of 31.02.2026: "+parseTurkishDate("31.02.2026"));
        }
        catch(IllegalArgumentException e){

            //Error for 31.02.2026: java.lang.IllegalArgumentException: Invalid date: 31.02.2026
            System.out.println("Error for 31.02.2026: " + e);
        }

        //ofPattern is using SMART resolving and can accept impossible dates like "31.02.2026" and turns the into something like "2026-02-28".
        //31.02.2026 with SMART resolving: 2026-02-28
        System.out.println("31.02.2026 with SMART resolving: " + LocalDate.parse("31.02.2026", DateTimeFormatter.ofPattern("dd.MM.yyyy")));

        //LocalDate.of(2026, 12, 8) with turkish long pattern: 8 Aralık 2026, Salı
        System.out.println("LocalDate.of(2026, 12, 8) with turkish long pattern: "+ LocalDate.of(2026, 12, 8)
                .format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale.forLanguageTag("tr"))
                ));
    }


    //Part 2.1
    public static LocalDate estimateDelivery(LocalDate orderDate, int businessDays){

        //Alternative solution:
        /*
        LocalDate current = orderDate;
        int counted = 0;
        while (counted < businessDays) {
            current = current.plusDays(1);
            DayOfWeek day = current.getDayOfWeek();
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
                counted++;
            }
        }
        return current;
        */

        for(int x = 0; x < businessDays; x++){

            if(orderDate.getDayOfWeek() != DayOfWeek.SATURDAY && orderDate.getDayOfWeek() != DayOfWeek.SUNDAY){

                orderDate = orderDate.plusDays(1);

                if(orderDate.getDayOfWeek() == DayOfWeek.SATURDAY){

                    orderDate = orderDate.plusDays(2);
                }
            }
            else if (orderDate.getDayOfWeek() == DayOfWeek.SATURDAY){

                orderDate = orderDate.plusDays(2);
            }
            else if(orderDate.getDayOfWeek() == DayOfWeek.SUNDAY){

                orderDate = orderDate.plusDays(1);
            }
        }
        return orderDate;
    }

    //Part 2.2
    public static boolean isReturnable(LocalDate deliveredOn, LocalDate today){

        if(ChronoUnit.DAYS.between(deliveredOn, today) <= 14){

            return true;
        }

        return false;
    }

    //Part 3
    //converts the instant to that zone and formats it with USER_FORMAT.
    public static String formatForUser(Instant instant, ZoneId zone){

        ZonedDateTime zonedInstant = instant.atZone(zone);

        String text = zonedInstant.format(USER_FORMAT);

        //LocalDateTime back = LocalDateTime.parse(text, TR); //for parsing text to LocalDateTime.

        return text;
    }

    //Part 3
    //returns a string like "26h 35m"
    public static String formatDuration(Duration duration){

        return duration.toHours() + "h " + duration.toMinutesPart() + "m";
    }


    //Part 4
    public static LocalDate parseTurkishDate(String text){

        try{

            LocalDate parseTurkish = LocalDate.parse(text, TR_DATE);
            return parseTurkish;
        }
        catch(DateTimeParseException e){

            throw new IllegalArgumentException("Invalid date: "+ text, e);
        }

    }
}
/*
Predictions. Answer all three before running them.

a) What do these two lines print?

LocalDate start = LocalDate.of(2026, 1, 15);
LocalDate end = LocalDate.of(2026, 12, 8);
System.out.println(Period.between(start, end).getDays());
System.out.println(ChronoUnit.DAYS.between(start, end));

Answer:
Period.between(start, end).getDays() will return 23. When we calculate the time between them, it equals 10 months and 23 days.
It only gets the days part.
ChronoUnit.DAYS.between(start, end) directly returns total days between start and end. So, it will return 327.


b) What do these two lines print? (Remember: Berlin moves its clocks from 02:00 to 03:00 on 2026-03-29.)

ZonedDateTime beforeDst = ZonedDateTime.of(2026, 3, 28, 12, 0, 0, 0, ZoneId.of("Europe/Berlin"));
System.out.println(beforeDst.plus(Duration.ofDays(1)));
System.out.println(beforeDst.plus(Period.ofDays(1)));

Answer:
Duration.ofDays(1) is exactly 24 hours of real time. Period.ofDays(1) is one calendar day, the same clock time on the next day.
Hours don't matter in Period.
So, Duration.ofDays(1) is supposed to return "2026-03-29T13:00+02:00[Europe/Berlin]".
Period.ofDays(1) returns "2026-03-29T12:00+02:00[Europe/Berlin]".
Seconds are left out because they're zero


c) What does this print?

LocalDateTime dt = LocalDateTime.of(2026, 12, 8, 16, 14);
System.out.println(dt.format(DateTimeFormatter.ofPattern("dd.mm.yyyy")));

Answer: It Prints "08.14.2026". mm is minute of hour. Month number is represented as MM.
*/
