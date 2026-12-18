package com.example.rewang.controller;

import com.example.rewang.entity.User;
import com.example.rewang.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String index(@RequestParam(required = false) String q,
                        @RequestParam(required = false) Integer roleId,
                        @RequestParam(required = false) String status,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {

        Page<User> hasil = userService.cari(q, roleId, status, page);

        model.addAttribute("page", hasil);
        model.addAttribute("daftarRole", userService.semuaRole());
        model.addAttribute("q", q);
        model.addAttribute("roleId", roleId);
        model.addAttribute("status", status);
        return "admin/user/index";
    }
}