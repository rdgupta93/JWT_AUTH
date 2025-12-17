package com.ram.jwt_auto.service;



import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ram.jwt_auto.model.Role;
import com.ram.jwt_auto.model.User;
import com.ram.jwt_auto.repository.RoleRepository;
import com.ram.jwt_auto.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RoleRepository roleRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public JsonNode saveUser(JsonNode jsonObject) {

        ObjectNode response = objectMapper.createObjectNode();
        User user;

        // UPDATE
        if (jsonObject.has("userId")) {
            Integer userId = jsonObject.get("userId").asInt();
            user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
        } else {
            user = new User(); // CREATE
        }

        user.setUserName(jsonObject.get("userName").asText());
        user.setEmailId(jsonObject.get("emailId").asText());

        // ROLE
        Integer roleId = jsonObject.get("roleId").asInt();
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Invalid roleId"));
        user.setRole(role);

        // PASSWORD
        if (jsonObject.has("password")) {
            user.setPassword(
                    passwordEncoder.encode(jsonObject.get("password").asText())
            );
        }

        User saved = userRepository.save(user);

        response.put("status", "success");
        response.put("message", "User created successfully");
        response.put("userId", saved.getUserId());
        response.put("role", saved.getRole().getRoleName());

        return response;
    }
}

