package com.ram.jwt_auto.service;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import com.ram.jwt_auto.config.JwtUtil;
import com.ram.jwt_auto.model.User;
import com.ram.jwt_auto.repository.UserRepository;
import com.ram.jwt_auto.security.CustomUserDetails;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    final private ObjectMapper objectMapper = new ObjectMapper();




    @Transactional
    public JsonNode login(JsonNode jsonObject) throws DataAccessException,Exception{

        ObjectNode response = objectMapper.createObjectNode();

        if (!jsonObject.has("userName") || !jsonObject.has("password")){
            return objectMapper.createObjectNode()
                    .put("status","error")
                    .put("message","userName or password is missing");

        }

        String userName = jsonObject.get("userName").asText();
        String password = jsonObject.get("password").asText();

        // Step 2: Fetch User from Database
        Optional<User> optionalUser = userRepository.findByUserName(userName);
        if (optionalUser.isEmpty()) {
            System.out.println("User not found in database!");
            return objectMapper.createObjectNode().put("status", "error")
                    .put("message", "Invalid userName or password");
        }
        User user = optionalUser.get();

        CustomUserDetails customUserDetails = new CustomUserDetails(user);
        System.out.println("User found: " + user.getUserName());
        System.out.println("Stored Password (Encrypted): " + user.getPassword());
        System.out.println("Entered Password: " + password);

        try {
            if (!passwordEncoder.matches(password, user.getPassword())) {
                System.out.println("❌ Password Match Failed!");
                return objectMapper.createObjectNode()
                        .put("status", "error")
                        .put("message", "Invalid userName or password");
            } else {
                System.out.println("✅ Password Matched Successfully!");
            }
        } catch (Exception e) {
            System.out.println("❌ Error during password verification: " + e.getMessage());
            e.printStackTrace();
            return objectMapper.createObjectNode()
                    .put("status", "error")
                    .put("message", "Error during password verification");
        }



        try {
            System.out.println("🔄 Generating JWT token for user: " + userName);
            String token = jwtUtil.generateToken(customUserDetails);
            System.out.println("✅ JWT Token Generated: " + token);
            response.put("token", token);
        } catch (Exception e) {
            System.out.println("❌ Error while generating JWT Token: " + e.getMessage());
            e.printStackTrace();
            return objectMapper.createObjectNode()
                    .put("status", "error")
                    .put("message", "Error while generating token");
        }

        String token = jwtUtil.generateToken(customUserDetails);
        System.out.println("Password Match Status: TRUE");
        response.put("status", "success");
        response.put("message", "Login successful");
        response.put("userName", user.getUserName());
        response.put("emailId", user.getEmailId());
        response.put("Role", user.getRole().getRoleName());
        response.put("token",token);
        return response;

    }
}
