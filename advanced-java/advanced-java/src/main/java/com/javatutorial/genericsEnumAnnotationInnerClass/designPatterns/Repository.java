package com.javatutorial.genericsEnumAnnotationInnerClass.designPatterns;

/*
public interface Repository<T, ID> with:
void save(T entity);
T findById(ID id);
List<T> findAll();
*/

import java.util.List;

public interface Repository <T, ID>{

    public void save(T entity);

    public T findById(ID id);

    public List<T> findAll();
}
