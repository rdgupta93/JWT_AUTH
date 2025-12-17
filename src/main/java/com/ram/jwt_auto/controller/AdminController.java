package com.ram.jwt_auto.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.ram.jwt_auto.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // CREATE DOCTOR / RECEPTIONIST USER
    @PostMapping("/create-user")
    public ResponseEntity<JsonNode> createUser(@RequestBody JsonNode jsonNode) {
        try {
            JsonNode response = adminService.saveUser(jsonNode);
            return ResponseEntity.ok(response);
        } catch (DataAccessException dae) {
            return ResponseEntity.status(500).body(
                    error("Database error while creating user")
            );
        } catch (Exception e) {
            return ResponseEntity.status(500).body(
                    error(e.getMessage())
            );
        }
    }

    private JsonNode error(String msg) {
        return new com.fasterxml.jackson.databind.ObjectMapper()
                .createObjectNode()
                .put("status", "error")
                .put("message", msg);
    }
}

