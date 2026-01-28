package org.example.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Ignore extra fields if you later unmarshal backend JSON (e.g., HAL _links)
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private Boolean active;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {this.id = id;}
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}