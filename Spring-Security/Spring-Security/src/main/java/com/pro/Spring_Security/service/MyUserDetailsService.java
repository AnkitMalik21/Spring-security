package com.pro.Spring_Security.service;

import com.pro.Spring_Security.dao.UserRepo;
import com.pro.Spring_Security.model.User;
import com.pro.Spring_Security.model.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepo repo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = repo.findByUsername(username);

        if(user == null){
            System.out.println("User 404");
            throw new UsernameNotFoundException("Username not found");
        }

        return new UserPrincipal(user);
    }
}

//implements UserDetailsService: This is a contract. You are promising
//Spring: "I know how to look up users. Whenever you need a user found, call me."

//UserRepo repo: This is the key to the filing cabinet. It allows this class to
//talk to the database.

//loadUserByUsername: This is the one and only method Spring Security calls during login.
//It passes the username typed into the login box.

//repo.findByUsername: The HR Manager opens the drawer and looks for the folder labeled "JohnDoe."
//The Check: If the drawer is empty (user == null), we scream "404!" and stop the process. Login fails immediately here.


//We take the raw user (Database object).
//We put it inside the new UserPrincipal(...) (The Adapter/Wrapper we discussed earlier).
//The UserPrincipal acts like a translator. It hides the "favColor" and exposes the "Password" and "Authorities" that Spring needs.


//Login Request: User sends "JohnDoe" / "password123".
//Authentication Manager: Asks MyUserDetailsService (This Class): "Find JohnDoe."
//This Class: Asks UserRepo: "Select * from users where username = 'JohnDoe'."
//Database: Returns the raw User data.
//This Class: Wraps the raw data into a UserPrincipal.
//Authentication Manager: Takes the UserPrincipal, grabs the password from it, and compares it to "password123"