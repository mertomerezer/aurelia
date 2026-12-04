package structures;
import model.User;

import javax.management.StringValueExp;

public class UserLinkedList{
    private UserNode head;

    public UserLinkedList(){
        this.head = null;

    }

    public boolean addUser(User user){
        if(user == null || isBlank(user.getUsername())){
            return false;
        }

        String username = user.getUsername().trim();

        if (findByUsername(username) != null){
            return false;
        }

        user.setUsername(username);
        UserNode newNode = new UserNode(user);

        if (head == null){
            head = newNode;
            return true;
        }

        UserNode current = head;
        while (current.getNext() != null){
            current = current.getNext();
        }

        current.setNext(newNode);
        return true;
    }
    public User findByUsername(String username){
        if (isBlank(username)){
                return null;
        }

        String searchName = username.trim();
        UserNode current = head;

        while (current != null){
            User user = current.getUser();

            if(user != null && user.getUsername() != null && user.getUsername().trim().equalsIgnoreCase(searchName)){
                return user;
            }
            current = current.getNext();
        }
        return null;
    }
    private boolean isBlank(String value){
        return value == null || value.trim().isEmpty();
    }
}















