package com.ram.jwt_auto.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ram.jwt_auto.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    final private ObjectMapper objectMapper = new ObjectMapper();

    // LOGIN API (Admin / Doctor / Receptionist)
    @PostMapping("/login")
    public ResponseEntity<JsonNode> login(@RequestBody JsonNode jsonNode){
        try{
            JsonNode result = authService.login(jsonNode);
            return ResponseEntity.ok(result);
        }catch (DataAccessException ds){
            return ResponseEntity.status(500).body(createErrorResponse("Database access error during login"));
        }catch (Exception e){
            return ResponseEntity.status(500).body(createErrorResponse("Unexpected error during login"));
        }
    }

    public ObjectNode createErrorResponse(String message){
        ObjectNode errorResponse = objectMapper.createObjectNode();
        errorResponse.put("status","error");
        errorResponse.put("message",message);

        return errorResponse;
    }
}

