package com.keshet.unittest.graph;

import java.util.ArrayList;
import java.util.List;

/**
 * 图的抽象类，表示一个由节点和边组成的图结构。它包含一个节点列表和一个边列表，并提供了添加节点和边的方法，以及获取这些列表的方法。
 * @param <N>
 * @param <E>
 */
public abstract class Graph<N extends Node<?>, E extends Edge<N>> {
    private List<N> nodes;
    private List<E> edges;

    public Graph() {
        this.nodes = new ArrayList<>();
        this.edges = new ArrayList<>();
    }

    public void addNode(N node) {
        nodes.add(node);
    }

    public void addEdge(E edge) {
        edges.add(edge);
    }

    public List<N> getNodes() {
        return nodes;
    }

    public List<E> getEdges() {
        return edges;
    }
}
