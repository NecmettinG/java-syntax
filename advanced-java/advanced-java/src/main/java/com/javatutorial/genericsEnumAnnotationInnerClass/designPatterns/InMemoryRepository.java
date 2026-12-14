package com.javatutorial.genericsEnumAnnotationInnerClass.designPatterns;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
public class InMemoryRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID>:
Field: private final Map<ID, T> storage = new HashMap<>();
save puts the entity in the map, using entity.id() as the key.
findById returns the entity, or null if it’s missing. (Spring returns an Optional<T> here; that’s a later topic.)
findAll returns a new ArrayList copy of the values.
*/

//extends keyword on "T extends Identifiable<ID>" works like "implements".
public class InMemoryRepository <T extends Identifiable<ID>, ID> implements Repository<T, ID>{

    private final Map<ID, T> storage = new HashMap<>();

    @Override
    public void save(T entity){

        //.id() method comes from Identifiable but when T is Customer or Product, they will also have id() method because record keyword creates-
        //-them as getters. So these id() methods automatically override Identifiable's id() method. They will also have same data type.
        //Check for Product and Customer. They implement Identifiable, they put their id's datatype to Identifiable's generic. Which makes the methods-
        //-in same return type.
        storage.put(entity.id(), entity);
    }

    @Override
    public T findById(ID id){

        if(storage.get(id) == null){

            return null;
        }

        return storage.get(id);
    }

    @Override
    public List<T> findAll(){

        return new ArrayList<>(storage.values());
    }





}
