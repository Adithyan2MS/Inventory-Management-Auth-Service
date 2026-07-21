package com.InventoryManagement.auth.controller;

import com.InventoryManagement.auth.dtos.LogoutRequest;
import com.InventoryManagement.auth.dtos.UserResponse;
import com.InventoryManagement.auth.entity.User;
import com.InventoryManagement.auth.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> fetchUser(@PathVariable Long id){
        return ResponseEntity.ok(userService.fetchUser(id));
    }

    @PostMapping("/logout")
    public String userLogout(@RequestBody LogoutRequest request){
        return userService.logout(request);
    }
}
