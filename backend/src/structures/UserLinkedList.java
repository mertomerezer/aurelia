package structures;

import model.Operation;
import model.User;

public class UserLinkedList {
    private UserNode head;

    public UserLinkedList() {
        this.head = null;
    }

    public boolean isEmpty() {
        return head == null;
    }


    public boolean addUser(User user) {
        
        if (user == null
                || user.getUserId() <= 0
                || isBlank(user.getUsername())) {
            return false;
        }
        String username = user.getUsername().trim();

        if (findByUserId(user.getUserId()) != null
                || findByUsername(username) != null) {
            return false;
        }
        user.setUsername(username);
        UserNode newNode = new UserNode(user);

        if (head == null) {
            head = newNode;
            return true;
        }
        UserNode current = head;
        while (current.getNext() != null) {
            current = current.getNext();
        }
        current.setNext(newNode);
        return true;
    }


    public User findByUserId(int userId) {
        if (userId <= 0) {
            return null;
        }
        UserNode current = head;
        while (current != null) {
            User user = current.getUser();

            if (user != null && user.getUserId() == userId) {
                return user;
            }

            current = current.getNext();
        }
        return null;
    }


    public User findByUsername(String username) {
        if (isBlank(username)) {
            return null;
        }

        String searchName = username.trim();
        UserNode current = head;

        while (current != null) {
            User user = current.getUser();

            if (user != null
                    && user.getUsername() != null
                    && user.getUsername().trim().equalsIgnoreCase(searchName)) {
                return user;
            }

            current = current.getNext();
        }

        return null;
    }


    public boolean removeByUserId(int userId) {
        if (userId <= 0 || head == null) {
            return false;
        }

        if (head.getUser().getUserId() == userId) {
            head = head.getNext();
            return true;
        }

        UserNode previous = head;
        UserNode current = head.getNext();

        while (current != null) {
            if (current.getUser().getUserId() == userId) {
                previous.setNext(current.getNext());
                return true;
            }

            previous = current;
            current = current.getNext();
        }

        return false;
    }
    public UserNode getHead() {
        return head;
    }


    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
    public int size() {
        int count = 0;
        UserNode current = head;

        while (current != null) {
            count++;
            current = current.getNext();
        }

        return count;
    }

}