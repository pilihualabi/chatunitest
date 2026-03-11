package com.keshet.unittest.graph;

/**
 * 节点的抽象类，表示图中的一个节点。它包含一个数据字段，并提供了获取该数据的方法。
 * @param <T>
 */
public abstract class Node<T> {
    private T data;

    public Node(T data) {
        this.data = data;
    }

    public T getData() {
        return data;
    }

}
