package com.samar.users.service;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.samar.users.entities.Role;
import com.samar.users.entities.User;
import com.samar.users.repos.RoleRepository;
import com.samar.users.repos.UserRepository;
import com.samar.users.service.exceptions.EmailAlreadyExistsException;
import com.samar.users.service.exceptions.ExpiredTokenException;
import com.samar.users.service.exceptions.InvalidTokenException;
import com.samar.users.service.register.RegistrationRequest;
import com.samar.users.service.register.VerificationToken;
import com.samar.users.service.register.VerificationTokenRepository;
import com.samar.users.util.EmailSender;

@Transactional
@Service
public class UserServiceImpl implements UserService {
	@Autowired
	UserRepository userRepo;
	
	@Autowired
	RoleRepository roleRepo;
	 
	@Autowired
	VerificationTokenRepository  VerificationTokenRep;
	
	@Autowired
	BCryptPasswordEncoder bCryptPasswordEncoder;
	
	@Autowired
	 EmailSender emailSender;
	
	@Override
	public User saveUser(User user) {
		user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
		return userRepo.save(user);
	}

	@Override
	public User findUserByUsername(String username) {
		return userRepo.findByUsername(username);
	}

	@Override
	public Role addRole(Role role) {
		return roleRepo.save(role);
	}

	@Override
	public User addRoleToUser(String username, String rolename) {
	    User user = userRepo.findByUsername(username);
	    Role role = roleRepo.findByRole(rolename);

	    if (user == null || role == null) {
	        System.out.println("❌ [DEBUG] User or Role not found.");
	        return null;
	    }

	    System.out.println("🔄 [DEBUG] Adding role: " + rolename + " to user: " + username);
	    user.getRoles().add(role);
	    User savedUser = userRepo.save(user); // Save it!
	    System.out.println("✅ [DEBUG] Role added and user saved!");

	    return savedUser;
	}


	@Override
	public List<User> findAllUsers() {
		return userRepo.findAll();
	}

	@Override
	public User registerUser(RegistrationRequest request) {
		Optional<User> optionaluser = userRepo.findByEmail(request.getEmail());
		if(optionaluser.isPresent())
		throw new EmailAlreadyExistsException("email déjà existant!");
		User newUser = new User();
		 newUser.setUsername(request.getUsername());
		 newUser.setEmail(request.getEmail());

		newUser.setPassword(bCryptPasswordEncoder.encode(request.getPassword()));
		 newUser.setEnabled(false);
		 userRepo.save(newUser);
		 //ajouter à newUser le role par défaut USER
		 Role r = roleRepo.findByRole("USER");
		 List<Role> roles = new ArrayList<>();
		 roles.add(r);
		 newUser.setRoles(roles);
		//génére le code secret
		 String code = this.generateCode();

		 VerificationToken token = new VerificationToken(code, newUser);
		 VerificationTokenRep.save(token);
		 //envoyer le code par mail a luser
		 sendEmailUser(newUser ,token.getToken());
		 
		 return userRepo.save(newUser);
		}
	
	public String generateCode() {
		 Random random = new Random();
		 Integer code = 100000 + random.nextInt(900000);

		 return code.toString();
		}
	
	@Override
	public void sendEmailUser(User u, String code) {
		 String emailBody ="Bonjour "+ "<h1>"+u.getUsername() +"</h1>" +
		 " Votre code de validation est "+"<h1>"+code+"</h1>";
		emailSender.sendEmail(u.getEmail(), emailBody);
		}

	@Override
	public User validateToken(String code) {
	VerificationToken token = VerificationTokenRep.findByToken(code);
	 if(token == null){
	 throw new InvalidTokenException("Invalid Token");
	 }

	 User user = token.getUser();
	 Calendar calendar = Calendar.getInstance();
	if ((token.getExpirationTime().getTime() - calendar.getTime().getTime()) <= 0){
	 VerificationTokenRep.delete(token);
	 throw new ExpiredTokenException("expired Token");
	 }
	 user.setEnabled(true);
	 userRepo.save(user);
	 return user;
	}

}
