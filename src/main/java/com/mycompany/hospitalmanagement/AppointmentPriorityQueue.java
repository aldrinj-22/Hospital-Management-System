package com.mycompany.hospitalmanagement;

import java.util.LinkedList;

/**
 * Priority Queue for appointments.
 * Critical = 1 (first), Urgent = 2, Normal = 3 (last).
 * Same urgency = first come, first served.
 */
public class AppointmentPriorityQueue {

    private LinkedList<String[]> queue;

    public AppointmentPriorityQueue() {
        queue = new LinkedList<>();
    }

    public static int getPriority(String urgency) {
        if (urgency.equals("Critical")) {
            return 1;
        } else if (urgency.equals("Urgent")) {
            return 2;
        } else {
            return 3;
        }
    }

    public void enqueue(String[] row) {
        int newPriority = getPriority(row[4]);

        for (int i = 0; i < queue.size(); i++) {
            if (newPriority < getPriority(queue.get(i)[4])) {
                queue.add(i, row);
                return;
            }
        }
        queue.addLast(row);
    }

    public String[] dequeue() {
        if (queue.isEmpty()) {
            return null;
        }
        return queue.removeFirst();
    }

    public String[] find(String appointmentID) {
        for (int i = 0; i < queue.size(); i++) {
            if (queue.get(i)[0].equals(appointmentID)) {
                return queue.get(i);
            }
        }
        return null;
    }

    public String[] remove(String appointmentID) {
        for (int i = 0; i < queue.size(); i++) {
            if (queue.get(i)[0].equals(appointmentID)) {
                return queue.remove(i);
            }
        }
        return null;
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public int size() {
        return queue.size();
    }

    public String[] get(int index) {
        return queue.get(index);
    }
}
