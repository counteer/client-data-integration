package org.example.model;

public class IncomingUser {
    private Long id;
    private String fullName;
    private String email;
    private Boolean active;
    public Long getId() {return id;}

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}