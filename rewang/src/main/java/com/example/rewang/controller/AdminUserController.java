package com.example.rewang.controller;

import com.example.rewang.entity.User;
import com.example.rewang.repository.RoleRepository;
import com.example.rewang.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {
    private final UserRepository users; private final RoleRepository roles; private final PasswordEncoder encoder;
    public AdminUserController(UserRepository users, RoleRepository roles, PasswordEncoder encoder) { this.users=users; this.roles=roles; this.encoder=encoder; }
    @GetMapping public String index(Model model) { model.addAttribute("users", users.findAll()); return "admin/users"; }
    @PostMapping public String create(@RequestParam String nama, @RequestParam String email, @RequestParam String password,
            @RequestParam String role, RedirectAttributes ra) {
        if (users.findByEmail(email.trim()).isPresent()) { ra.addFlashAttribute("error", "Email sudah digunakan."); return "redirect:/admin/users"; }
        var r=roles.findByNamaRoleIgnoreCase(role).orElse(null);
        if (r==null || (!role.equalsIgnoreCase("admin") && !role.equalsIgnoreCase("petugas"))) { ra.addFlashAttribute("error", "Role tidak valid."); return "redirect:/admin/users"; }
        User u=new User(); u.setNama(nama.trim()); u.setEmail(email.trim().toLowerCase()); u.setPasswordHash(encoder.encode(password)); u.setRole(r); u.setActive(true); u.setCreatedAt(java.time.LocalDateTime.now()); users.save(u);
        ra.addFlashAttribute("sukses", "Akun berhasil dibuat."); return "redirect:/admin/users";
    }
    @PostMapping("/{id}/toggle") public String toggle(@PathVariable Integer id, RedirectAttributes ra) {
        User u=users.findById(id).orElse(null); if(u!=null){u.setActive(!Boolean.TRUE.equals(u.getActive()));users.save(u);} ra.addFlashAttribute("sukses","Status akun diperbarui."); return "redirect:/admin/users";
    }
}
