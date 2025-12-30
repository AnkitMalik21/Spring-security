package com.pro.Spring_Security.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    private static final String SECRET = "tmdosioajIJAOJDFOJAmajfdljl2312324413434134";

    private String secretKey;

    public JwtService(){
        secretKey = generateSecretKey();
    }

    //this part generates a new random code every time ok
    public String generateSecretKey(){
        try{
            KeyGenerator keyGen = KeyGenerator.getInstance("HmacSHA256");
            SecretKey secretKey = keyGen.generateKey();
            return Base64.getEncoder().encodeToString(secretKey.getEncoded());
        }catch (NoSuchAlgorithmException e){
            throw new RuntimeException("Error generating secret key", e);
        }
    }

    public String generateToken(String username) {
        Map<String,Object> claims = new HashMap<>();  //claims means payload data
        return Jwts.builder()
                .setClaims(claims) // This add payload like email ,roles
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000*60*3))
                .signWith(getKey(), SignatureAlgorithm.HS256).compact();
    }

    private Key getKey(){
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUsername(String token) {
        //extract the username from jwt token
        return extractClaim(token, Claims::getSubject);
    }

    private<T> T extractClaim(String token, Function<Claims,T> claimResolver){
        final Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }

    private Claims extractAllClaims(String token){
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build().parseClaimsJws(token).getBody();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token){
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token){
         return extractClaim(token,Claims::getExpiration);
    }
}


//claims
//setClaims: This is the data section. Currently empty, but you could put
//"Role: Admin" or "Email:..." here.
//setSubject: Who is this token for? (The username).

//setIssuedAt: Time of creation (Now).
//setExpiration: Time of death = 1000 * 60 * 3 = 3 minutes.

//Logic: This token is a "short-lived pass." After 3 minutes, the user must log in again.

//signWith: This is the magic. It takes the Secret Key and "locks" the data. If a hacker
//changes the username inside the token, the signature won't match, and the token becomes invalid.

//compact(): Compresses everything into that long string (eyJhbG...).

//Jwts.parserBuilder()  - You use it when a request comes with a JWT and you want to check if it’s valid.



//Read the JWT
//Verify the signature
//Extract data (claims)


//extractAllClaims
//setSigningKey(getKey()): It uses the Secret Key to verify the "Wax Seal."
//parseClaimsJws(token): If the token was faked or tampered with, this line will crash (throw an exception),
// effectively stopping the hacker.
//getBody(): If the signature is valid, it rips open the envelope and returns the data (Claims) inside.

//What it does: This method does the heavy lifting. It takes the encrypted string,
// verifies the signature, and converts it into a Claims object.
//The Claims Object: Think of this as a Map or Dictionary. It holds all the data hidden inside the token.
//Example Data: { "sub": "JohnDoe", "exp": 1715623, "iat": 1715000 }

//extractUsername
//These are just convenience methods. Instead of getting all the data every time, extractUsername
//specifically asks for the "Subject" (the name).

//extractClaims
//It uses Java functional programming (Function<Claims, T>), which looks scary but just means:
//"Go get the claims, and then apply this specific rule to get the one piece of data I want."


//Inside extractClaim, this happens:
//Step A: It calls extractAllClaims(token).
//Result: We get the whole pile: { "sub": "JohnDoe", "exp": 12345 }.
//Step B: It executes your instruction (claimResolver.apply(claims)). resolver is getSubject
//It effectively runs: claims.getSubject().
//Result: "JohnDoe"
//Step C: It returns "JohnDoe".

//validateToken
//Identity Check: Does the name inside the token (username) match the user we found in the database
//(userDetails.getUsername())? This prevents someone from using "Alice's" token to access "Bob's" account.
//Time Check: !isTokenExpired(token). Is the token still fresh?

//expiry check
//It looks at the Expiration date stamped on the token.
//If that date is before the current time (new Date()), the token is dead.