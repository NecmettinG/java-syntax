package com.javatutorial.genericsEnumAnnotationInnerClass.nestedClasses;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/*
Part 2: Inner class. Create ShoppingCart implements Iterable<String>:

Field: private final List<String> items = new ArrayList<>();

public void add(String item).

A private inner class CartIterator implements Iterator<String> with an int index field. Its hasNext() and next() read the outer items directly.

iterator() returns new CartIterator().
*/

/*
Iterable<T>: an interface with one method, Iterator<T> iterator(). Any class that implements Iterable<T> works in a for-each loop.
That’s the whole mechanism behind for (String s : list).
*/
public class ShoppingCart implements Iterable<String>{

    private final List<String> items = new ArrayList<>();

    public void add(String item){

        items.add(item);
    }

    @Override
    public Iterator<String> iterator(){

        return new CartIterator();
    }

    /*
    Inner Class (Non-Static):

    Every inner class instance carries a hidden reference to the outer instance that created it. That’s how it can read items without any parameter.
    If a name is shadowed, you reach the outer instance explicitly with ShoppingCart.this.items.

    Creating one from outside uses odd syntax, outerInstance.new Inner(), because it must be bound to an outer object.
    From inside the outer class’s own instance methods, plain new CartIterator() works, and it’s bound to this automatically.

    The why, and the danger: that hidden reference keeps the outer object alive. If an inner object lives long, say it’s stored in a cache,
    registered as a listener, or running as a background task, the garbage collector can’t free the outer object either,
    even after nothing else uses it. That’s a memory leak. The rule:

    Make nested classes static by default. Use an inner class only when it genuinely needs the outer instance.

    IntelliJ enforces this with a warning: “Inner class may be ‘static’.”
    */
    // no 'static'
    private class CartIterator implements Iterator<String> {

        private int index = 0;

        @Override
        public boolean hasNext(){

            // reads the OUTER object's 'items' directly.
            return index < items.size();
        }

        @Override
        public String next(){

            if (!hasNext()) {
                throw new NoSuchElementException();
            }

            int tempIndex = index;

            ++index;

            return items.get(tempIndex);
        }


    }
}
