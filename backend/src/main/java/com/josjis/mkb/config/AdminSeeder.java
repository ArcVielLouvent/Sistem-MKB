package com.josjis.mkb.config;

import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.exception.InvalidStateException;
import com.josjis.mkb.service.StaffService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Membuat akun Admin pertama (bootstrap) bila tabel staff masih kosong dan ADMIN_USERNAME/ADMIN_PASSWORD diisi.
 * Setelah itu Admin membuat staff lain lewat POST /api/staff.
 */
@Component
public class AdminSeeder implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(AdminSeeder.class);

    private final StaffService staffService;
    private final String username;
    private final String password;

    public AdminSeeder(StaffService staffService, @Value("${app.seed.admin-username:}") String username,
            @Value("${app.seed.admin-password:}") String password) {
        this.staffService = staffService;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) throws InvalidStateException {
        if (username.isBlank() || password.isBlank() || staffService.jumlah() > 0) {
            return;
        }
        staffService.buat(RoleStaff.ADMIN, "Administrator", username, password);
        LOG.info("Akun admin awal '{}' dibuat", username);
    }
}
