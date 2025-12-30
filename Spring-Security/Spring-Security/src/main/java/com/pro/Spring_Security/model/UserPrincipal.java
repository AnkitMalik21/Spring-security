package com.pro.Spring_Security.model;


import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class UserPrincipal implements UserDetails {
    //it means current user which is getting authenticate

    private User user;

    public UserPrincipal(User user){
         this.user=user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singleton(new SimpleGrantedAuthority("USER"));
    }

    @Override
    public @Nullable String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

}

//The Question: Spring asks, "What is this person allowed to do?"

//SimpleGrantedAuthority: In Spring, a "Role" or "Permission" is called an Authority. Here,
//we are creating a sticker that says "USER".

//Collections.singleton(...): This creates a list containing exactly one item.

//Translation: In this specific code, you are hardcoding that everyone who logs
//in has the role of ordinary "USER". (In a real app, you might
//check user.getRole() here instead).

//The Question: Spring has advanced features to lock people out if:
//They didn't pay their bill (isAccountNonExpired).
//They tried the wrong password 5 times (isAccountNonLocked).
//Their password is too old (isCredentialsNonExpired).
//Their account is banned (isEnabled).
//return true: By returning true for all of these, you are telling Spring:
//"Ignore these checks. Assume this user is always active, unlocked, and good to go."