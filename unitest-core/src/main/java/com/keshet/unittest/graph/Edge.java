package com.keshet.unittest.graph;

/**
 * 边的抽象类，表示图中的一条连接两个节点的边。它包含源节点和目标节点的信息，并提供了获取这些节点的方法。
 * @param <N>
 */
public abstract class Edge<N extends Node<?>>  {
    private N source;
    private N target;

    public Edge(N source, N target) {
        this.source = source;
        this.target = target;
    }

    public N getSource() {
        return source;
    }

    public N getTarget() {
        return target;
    }
}
