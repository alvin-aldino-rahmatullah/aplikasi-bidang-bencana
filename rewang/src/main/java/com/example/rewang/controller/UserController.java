package com.example.rewang.controller;

import com.example.rewang.dto.UserForm;
import com.example.rewang.entity.User;
import com.example.rewang.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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

        isiDaftar(model, q, roleId, status, page);
        model.addAttribute("form", new UserForm());
        return "admin/user/index";
    }

    @PostMapping("/simpan")
    public String simpan(@Valid @ModelAttribute("form") UserForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        if (form.getPassword() == null || form.getPassword().length() < 6) {
            result.rejectValue("password", "password.pendek", "Password minimal 6 karakter");
        }
        if (!result.hasFieldErrors("email") && userService.emailSudahDipakai(form.getEmail())) {
            result.rejectValue("email", "email.dipakai", "Email sudah terdaftar");
        }
        if (result.hasErrors()) {
            isiDaftar(model, null, null, null, 0);
            model.addAttribute("bukaModal", true);
            model.addAttribute("edit", false);
            return "admin/user/index";
        }

        userService.tambah(form);
        redirectAttributes.addFlashAttribute("success", "User berhasil ditambahkan");
        return "redirect:/admin/user";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("form") UserForm form,
                         BindingResult result,
                         Authentication authentication,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        if (form.getPassword() != null && !form.getPassword().isBlank() && form.getPassword().length() < 6) {
            result.rejectValue("password", "password.pendek", "Password minimal 6 karakter");
        }
        if (result.hasErrors()) {
            isiDaftar(model, null, null, null, 0);
            model.addAttribute("bukaModal", true);
            model.addAttribute("edit", true);
            model.addAttribute("userId", id);
            return "admin/user/index";
        }

        userService.update(id, form, authentication.getName());
        redirectAttributes.addFlashAttribute("success", "User berhasil diperbarui");
        return "redirect:/admin/user";
    }

    @PostMapping("/status/{id}")
    public String ubahStatus(@PathVariable Integer id,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        try {
            boolean aktif = userService.ubahStatus(id, authentication.getName());
            redirectAttributes.addFlashAttribute("success",
                    aktif ? "Akun berhasil diaktifkan" : "Akun berhasil dinonaktifkan");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/user";
    }

    private void isiDaftar(Model model, String q, Integer roleId, String status, int page) {
        Page<User> hasil = userService.cari(q, roleId, status, page);
        model.addAttribute("page", hasil);
        model.addAttribute("daftarRole", userService.semuaRole());
        model.addAttribute("q", q);
        model.addAttribute("roleId", roleId);
        model.addAttribute("status", status);
    }
}