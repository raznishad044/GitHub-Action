package com.mct.dms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.entities.User;
import com.mct.dms.services.AdminUserService;

@RequestMapping("/adminUser")
@RestController
public class AdminUserController {


    @Autowired
    private  AdminUserService adminUserService;


    @GetMapping("/get")
    public List<User> getAlUsers()
    {
        return adminUserService.getAllUser();
    }



}
