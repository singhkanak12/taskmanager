package com.kanak.TaskManager.repositories;

import com.kanak.TaskManager.models.AppUser;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface UserRepository extends CrudRepository<AppUser, Long> {        // Since it is a generic, we are passing the type (AppUser) and the ID type (which is long)
    // We are just providing the interface, Spring will provide us with the implementation

    // if we want some special operations which are not there in CrudRepository, then we can include it here

    Optional<AppUser> findByEmail(String email);
    
    // Keep for backward compatibility (maps to email)
    default Optional<AppUser> findByUsername(String email) {
        return findByEmail(email);
    }
}
