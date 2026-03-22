package com.ead.authuser.service.impl;

import com.ead.authuser.enums.RoleType;
import com.ead.authuser.exception.NotFoundException;
import com.ead.authuser.exception.RoleNotFoundException;
import com.ead.authuser.models.RoleModel;
import com.ead.authuser.repository.RoleRepository;
import com.ead.authuser.service.RoleService;
import org.springframework.stereotype.Service;

@Service
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    public RoleServiceImpl(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public RoleModel findByRoleName(RoleType roleType) {
        return roleRepository.findByRoleName(roleType)
                .orElseThrow(() -> new RoleNotFoundException("Role: Role is not Found."));
    }
}
