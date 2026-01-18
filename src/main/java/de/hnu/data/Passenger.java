package de.hnu.data;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;

/* Represents a passenger in the system. 
 +---------------------------+
 |        Passenger          |
 +---------------------------+
 | - userId: long            |
 | - nickName: String        |
 +---------------------------+
*/

@Entity
public class Passenger {
    @Id
    private long userId;
    @Column(length = 30, nullable = false)
    private String nickName;

    @OneToOne
    @MapsId
    @JoinColumn(name = "USERID") // This creates the actual Foreign Key column in the Passenger table
    private User user;

    public Passenger() {
        // Default constructor for JPA
    }

    public long getUserId() {
        return userId;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
