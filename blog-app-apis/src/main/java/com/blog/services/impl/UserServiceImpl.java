 package com.blog.services.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.blog.config.AppConstants;
import com.blog.entities.Role;
import com.blog.entities.User;
import com.blog.exceptions.EmailAlreadyExistsException;
import com.blog.exceptions.ResourceNotFoundException;
import com.blog.payloads.UserDto;
import com.blog.repositories.RoleRepo;
import com.blog.repositories.UserRepo;
import com.blog.services.UserService;

@Service
public class UserServiceImpl implements UserService {

	
	@Autowired
	private UserRepo userRepo;
	
	@Autowired
	private ModelMapper modelMapper;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private RoleRepo roleRepo; 
	
	@Override
	public UserDto CreateUser(UserDto userDto) {
		
		User user = dtoToUser(userDto);
		
		User savedUser= userRepo.save(user);
		
		return userToDto(savedUser);
		
		
		 
	}

	@Override
	public UserDto updateUser(UserDto userDto, Integer userId) {
		
		User user = userRepo.findById(userId).orElseThrow(()->new ResourceNotFoundException("User", "id", userId));
		
		user.setName(userDto.getName());
		user.setEmail(userDto.getEmail());
		user.setAbout(userDto.getAbout());
		user.setPassword(userDto.getPassword());
		
		User updatedUser = userRepo.save(user);
		
		
		return userToDto(updatedUser);
	}

	@Override
	public UserDto getUserById(Integer userId) {
		
		User getUser=userRepo.findById(userId).orElseThrow(()-> new ResourceNotFoundException("User", "id", userId));
		
		
		
		return userToDto(getUser);
	}

	@Override
	public List<UserDto> getAllUsers() {
		
		List<User> allUsers = userRepo.findAll();
		
		List<UserDto> userDto = allUsers.stream().map(user-> userToDto(user)).collect(Collectors.toList());
		 
		 return userDto;
	}

	@Override
	public void deleteUser(Integer userId) {
		
	User user=	userRepo.findById(userId).orElseThrow(()->new ResourceNotFoundException("User", "id", userId));
		
	userRepo.delete(user);

		
	}
	
	
	private User dtoToUser(UserDto userDto) {
		
		//use of model mapper
		User user = modelMapper.map(userDto, User.class);
		
//		User user = new User();
//		
//		user.setId(userDto.getId());
//		user.setAbout(userDto.getAbout());
//		user.setEmail(userDto.getEmail());
//		user.setName(userDto.getName());
//		user.setPassword(userDto.getPassword());
		
		return user;
		
	}
	
	private UserDto userToDto(User user) {
		
		UserDto userDto = modelMapper.map(user, UserDto.class);
		
		return userDto;
		
		
	}

	@Override
	public UserDto registerNewUser(UserDto userDto)  {
		
		if(userRepo.findByEmail(userDto.getEmail()).isPresent()) {
	        throw new EmailAlreadyExistsException("Email already exists: " + userDto.getEmail());
	    }
		
		User user = dtoToUser(userDto);
		
		//encode password
		user.setPassword(this.passwordEncoder.encode(user.getPassword()));
		
		//roles
		Role role = this.roleRepo.findById(AppConstants.NORMAL_USER).get();
		
		user.getRoles().add(role);
		
		User newUser = this.userRepo.save(user);
		
		return userToDto(newUser);
		
		
		
			
	}

}
