package org.example.mapping;

import org.example.model.IncomingUser;
import org.example.model.User;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class UserMapperBean {

    /**
     * Split rule: first token -> firstName; remaining tokens (if any) -> lastName.
     * Adjust this logic if you prefer "last token as lastName", or want to handle particles.
     */
    public User toUser(IncomingUser in) {
        if (in == null) return null;

        String full = in.getFullName() == null ? "" : in.getFullName().trim().replaceAll("\\s+", " ");

        String first = "";
        String last  = "";

        if (!full.isEmpty()) {
            String[] parts = full.split(" ");
            if (parts.length == 1) {
                first = parts[0];
            } else {
                first = parts[0];
                last  = String.join(" ", Arrays.copyOfRange(parts, 1, parts.length));
            }
        }

        User u = new User();
        u.setFirstName(first);
        u.setLastName(last);
        u.setEmail(in.getEmail());
        u.setActive(in.getActive());
        return u;
    }
}