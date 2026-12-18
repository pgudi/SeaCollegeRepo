package com.gentech.usermanagement.service;

import com.gentech.usermanagement.entity.MyUser;
import com.gentech.usermanagement.exception.DuplicateResourceException;
import com.gentech.usermanagement.repository.MyUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class MyUserService {
	
	@Autowired
	private MyUserRepository repository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	public MyUser registerUser(MyUser user)
	{
        if (repository.existsByUsername(user.getUsername())) {
            throw new DuplicateResourceException(
                    "User with Username already exists: " + user.getUsername()
            );
        }
		user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setApproved(false);
		return repository.save(user);
	}

    public MyUser approveUser(Long id)
    {
        MyUser existingUser=repository.findById(id).orElseThrow(() -> new RuntimeException("User has not found"));
        existingUser.setApproved(true);
        return repository.save(existingUser);
    }
}
