package com.javaschool;

import java.util.Set;

public interface MatrixGraph<T> extends Graph<T> {
    double[][] matrix();
    DynamicArray<T> neighbors(T vertex);
    DynamicArray<T>  vertexList();
    HashTable<T, Integer> indexMap();
}
