package org.example.mapping;

import org.example.model.IncomingUser;
import org.example.model.User;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class UserMapperBean {
    public User toUser(IncomingUser in) {
        if (in == null) return null;
        String full = in.getFullName() == null ? "" : in.getFullName().trim().replaceAll("\\s+", " ");
        String first = "", last = "";
        if (!full.isEmpty()) {
            String[] p = full.split(" ");
            if (p.length == 1) { first = p[0]; }
            else { first = p[0]; last = String.join(" ", Arrays.copyOfRange(p, 1, p.length)); }
        }
        User u = new User();
        u.setId(in.getId());
        u.setFirstName(first);
        u.setLastName(last);
        u.setEmail(in.getEmail());
        u.setActive(in.getActive());
        return u;
    }
}