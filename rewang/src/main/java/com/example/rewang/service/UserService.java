package com.example.rewang.service;

import com.example.rewang.entity.Role;
import com.example.rewang.entity.User;
import com.example.rewang.repository.RoleRepository;
import com.example.rewang.repository.UserRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private static final int UKURAN_HALAMAN = 6;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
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
}