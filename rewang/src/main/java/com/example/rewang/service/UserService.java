package com.example.rewang.service;

import com.example.rewang.dto.UserForm;
import com.example.rewang.entity.Role;
import com.example.rewang.entity.User;
import com.example.rewang.repository.RoleRepository;
import com.example.rewang.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private static final int UKURAN_HALAMAN = 6;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Page<User> cari(String q, Integer roleId, String status, int halaman) {
        String keyword = (q == null || q.isBlank()) ? null : q.trim();

        Boolean active = null;
        if ("aktif".equals(status)) {
            active = true;
        } else if ("nonaktif".equals(status)) {
            active = false;
        }

        Pageable pageable = PageRequest.of(Math.max(halaman, 0), UKURAN_HALAMAN, Sort.by("id").ascending());
        return userRepository.cari(keyword, roleId, active, pageable);
    }

    public List<Role> semuaRole() {
        return roleRepository.findAll();
    }

    public User ambil(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User tidak ditemukan: " + id));
    }

    public boolean emailSudahDipakai(String email) {
        return userRepository.existsByEmail(email.trim().toLowerCase());
    }

    public void tambah(UserForm form) {
        User user = new User();
        user.setNama(form.getNama().trim());
        user.setEmail(form.getEmail().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setActive(form.isActive());
        user.setCreatedAt(LocalDateTime.now());
        user.setRole(cariRole(form.getRoleId()));
        userRepository.save(user);
    }

    public void update(Integer id, UserForm form, String emailPelaku) {
        User user = ambil(id);
        boolean akunSendiri = user.getEmail().equalsIgnoreCase(emailPelaku);

        user.setNama(form.getNama().trim());
        if (!akunSendiri) {
            user.setRole(cariRole(form.getRoleId()));
            user.setActive(form.isActive());
        }
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        }
        userRepository.save(user);
    }

    public boolean ubahStatus(Integer id, String emailPelaku) {
        User user = ambil(id);
        if (user.getEmail().equalsIgnoreCase(emailPelaku)) {
            throw new IllegalStateException("Anda tidak bisa menonaktifkan akun sendiri");
        }
        boolean aktifBaru = !Boolean.TRUE.equals(user.getActive());
        user.setActive(aktifBaru);
        userRepository.save(user);
        return aktifBaru;
    }

    private Role cariRole(Integer roleId) {
        return roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role tidak ditemukan: " + roleId));
    }
}