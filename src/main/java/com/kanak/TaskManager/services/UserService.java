package com.kanak.TaskManager.services;

import com.kanak.TaskManager.models.AppUser;
import com.kanak.TaskManager.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserService{
    private final UserRepository userRepo;

    public UserService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public List<AppUser> getUsers(){
        List<AppUser> allUsers = new ArrayList<AppUser>();

        userRepo.findAll().forEach(allUsers::add);

        return allUsers;
    }

    public AppUser getUser(Long id){
        Optional<AppUser> res = userRepo.findById(id);
        return res.orElse(null);
    }

    public Long addUser(AppUser appUser){
        AppUser newUser = userRepo.save(appUser);
        return newUser.getId();
    }

    public void updateUser(Long id, AppUser appUser){
        appUser.setId(id);
        userRepo.save(appUser);
    }

    public void deleteUser(Long id){
        userRepo.delete(getUser(id));
    }
}
