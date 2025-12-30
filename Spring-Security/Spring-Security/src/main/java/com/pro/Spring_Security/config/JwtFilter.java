package com.pro.Spring_Security.config;

import com.pro.Spring_Security.service.JwtService;
import com.pro.Spring_Security.service.MyUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private ApplicationContext context;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        String token = "";
        String userName=null;

        if(authHeader!=null && authHeader.startsWith("Bearer ")){
            token = authHeader.substring(7);
            userName = jwtService.extractUsername(token);
        }

        if(userName != null && SecurityContextHolder.getContext().getAuthentication()==null){
            UserDetails userDetails = context.getBean(MyUserDetailsService.class).loadUserByUsername(userName);
            if(jwtService.validateToken(token,userDetails)){
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        filterChain.doFilter(request,response);
    }
}

//SecurityContextHolder... == null: This checks: "Is this person already inside/authenticated?"
//If they are already authenticated, we don't need to check them again.
//We only proceed if they are not currently authenticated.



//UserDetails userDetails = context.getBean(MyUserDetailsService.class).loadUserByUsername(userName);
//The Logic: Even though the badge says "JohnDoe," we need to check our
//company directory (MyUserDetailsService) to make sure John Doe actually
//works here and what his permissions are.


//validateToken: The guard asks, "Is this badge expired? Is it fake?"

//UsernamePasswordAuthenticationToken: If the token is valid, the guard
//creates a new "Official Entry Pass" (authToken).

//SecurityContextHolder...setAuthentication: This is the most important
//line. The guard puts the "Official Entry Pass" into the system's security
//context. Now, Spring Security knows: "This user is officially logged in."

//filterChain.doFilter(request, response);
//Translation: "Okay, I'm done checking. You can move to the next step."