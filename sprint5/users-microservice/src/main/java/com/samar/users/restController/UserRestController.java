package com.samar.users.restController;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.samar.users.entities.User;
import com.samar.users.service.UserService;
import com.samar.users.service.register.RegistrationRequest;

@RestController
@CrossOrigin(origins="*")
public class UserRestController {
	@Autowired
	UserService userServ;
	
	//@RequestMapping(path="all",method=RequestMethod.GET)
	@GetMapping("all")
	public List<User> getAllUsers(){
		return userServ.findAllUsers();
	}
	@PostMapping("/register")
	
	public User  register(@RequestBody RegistrationRequest request) {
		return userServ.registerUser(request);
	}
	@GetMapping("/verifyEmail/{token}")
	 public User verifyEmail(@PathVariable("token") String token){
	return userServ.validateToken(token);
	 }
}
