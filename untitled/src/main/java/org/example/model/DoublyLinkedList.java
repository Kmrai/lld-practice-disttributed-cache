package org.example.model;

public class DoublyLinkedList<K> {

    public static class Node<K> {
        public K key;
        public Node<K> prev, next;
        public Node(K key) { this.key = key; }
    }

    private Node<K> head, tail;

    public void addLast(Node<K> node) {
        node.prev = tail;
        node.next = null;
        if (tail != null) tail.next = node;
        else head = node;
        tail = node;
    }

    public void detach(Node<K> node) {
        if (node.prev != null) node.prev.next = node.next;
        else head = node.next;
        if (node.next != null) node.next.prev = node.prev;
        else tail = node.prev;
        node.prev = node.next = null;
    }

    public K getFirstKey() {
        return head == null ? null : head.key;
    }
}