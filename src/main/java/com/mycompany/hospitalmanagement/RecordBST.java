package com.mycompany.hospitalmanagement;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public class RecordBST<T, K> {

    private static class Node<T> {
        T data;
        Node<T> left;
        Node<T> right;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> root;
    private final Function<T, K> keyExtractor;
    private final Comparator<K> keyComparator;

    public RecordBST(Function<T, K> keyExtractor, Comparator<K> keyComparator) {
        this.keyExtractor = Objects.requireNonNull(keyExtractor, "keyExtractor must not be null");
        this.keyComparator = Objects.requireNonNull(keyComparator, "keyComparator must not be null");
    }

    public void clear() {
        root = null;
    }

    public boolean isEmpty() {
        return root == null;
    }

    public void insert(T item) {
        if (item == null || keyExtractor.apply(item) == null) {
            return;
        }
        root = insertRec(root, item);
    }

    private Node<T> insertRec(Node<T> current, T item) {
        if (current == null) {
            return new Node<>(item);
        }

        K newKey = keyExtractor.apply(item);
        K currentKey = keyExtractor.apply(current.data);
        int cmp = keyComparator.compare(newKey, currentKey);

        if (cmp < 0) {
            current.left = insertRec(current.left, item);
        } else if (cmp > 0) {
            current.right = insertRec(current.right, item);
        } else {
            current.data = item;
        }
        return current;
    }

    public T search(K targetKey) {
        if (targetKey == null) {
            return null;
        }
        return searchRec(root, targetKey);
    }

    private T searchRec(Node<T> current, K targetKey) {
        if (current == null) {
            return null;
        }

        K currentKey = keyExtractor.apply(current.data);
        int cmp = keyComparator.compare(targetKey, currentKey);

        if (cmp == 0) {
            return current.data;
        } else if (cmp < 0) {
            return searchRec(current.left, targetKey);
        } else {
            return searchRec(current.right, targetKey);
        }
    }

    public void delete(K targetKey) {
        if (targetKey == null) {
            return;
        }
        root = deleteRec(root, targetKey);
    }

    private Node<T> deleteRec(Node<T> current, K targetKey) {
        if (current == null) {
            return null;
        }

        K currentKey = keyExtractor.apply(current.data);
        int cmp = keyComparator.compare(targetKey, currentKey);

        if (cmp < 0) {
            current.left = deleteRec(current.left, targetKey);
        } else if (cmp > 0) {
            current.right = deleteRec(current.right, targetKey);
        } else {
            if (current.left == null) {
                return current.right;
            }
            if (current.right == null) {
                return current.left;
            }
            Node<T> minNode = findMin(current.right);
            current.data = minNode.data;
            current.right = deleteRec(current.right, keyExtractor.apply(minNode.data));
        }
        return current;
    }

    private Node<T> findMin(Node<T> node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    public List<T> inOrderTraversal() {
        List<T> result = new ArrayList<>();
        inOrderRec(root, result);
        return result;
    }

    private void inOrderRec(Node<T> current, List<T> result) {
        if (current == null) {
            return;
        }
        inOrderRec(current.left, result);
        result.add(current.data);
        inOrderRec(current.right, result);
    }
}