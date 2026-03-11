package com.keshet.unittest.graph;

import java.util.*;

/**
 * GraphHelper是一个工具类，提供了一些静态方法来帮助处理图结构。它包含以下方法：
 * 1. findPredecessors：给定一个图和一个起始节点，返回该节点的所有前驱节点。
 * 2. dfs：使用深度优先搜索算法遍历图，从起始节点开始，返回访问过的节点列表。
 */
class GraphHelper {

    public static <N extends Node<?>, E extends Edge<N>> Set<N> findPredecessors(Graph<N, E> graph, N startNode) {
        Set<N> predecessors = new HashSet<>();
        Queue<N> queue = new LinkedList<>();
        queue.add(startNode);

        while (!queue.isEmpty()) {
            N current = queue.poll();
            for (E edge : graph.getEdges()) {
                if (edge.getTarget().equals(current) && !predecessors.contains(edge.getSource())) {
                    predecessors.add(edge.getSource());
                    queue.add(edge.getSource());
                }
            }
        }

        return predecessors;
    }

    public static <N extends Node<?>, E extends Edge<N>> List<N> dfs(Graph<N, E> graph, N startNode) {
        List<N> visited = new ArrayList<>();
        Stack<N> stack = new Stack<>();
        stack.push(startNode);

        while (!stack.isEmpty()) {
            N current = stack.pop();
            if (!visited.contains(current)) {
                visited.add(current);
                for (E edge : graph.getEdges()) {
                    if (edge.getSource().equals(current)) {
                        stack.push(edge.getTarget());
                    }
                }
            }
        }

        return visited;
    }

    public static <N extends Node<?>, E extends Edge<N>> List<N> bfs(Graph<N, E> graph, N startNode) {
        List<N> visited = new ArrayList<>();
        Queue<N> queue = new LinkedList<>();
        queue.add(startNode);

        while (!queue.isEmpty()) {
            N current = queue.poll();
            if (!visited.contains(current)) {
                visited.add(current);
                for (E edge : graph.getEdges()) {
                    if (edge.getSource().equals(current)) {
                        queue.add(edge.getTarget());
                    }
                }
            }
        }

        return visited;
    }
}