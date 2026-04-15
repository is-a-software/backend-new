package com.is.a.Software.service.Impl;

import java.security.SecureRandom;

import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.is.a.Software.dto.UserDto;
import com.is.a.Software.entity.User;
import com.is.a.Software.entity.Enum.Role;
import com.is.a.Software.entity.Enum.UserStatus;
import com.is.a.Software.entity.util.EmailSerive;
import com.is.a.Software.exception.DuplicateUserException;
import com.is.a.Software.exception.UserNotFoundException;
import com.is.a.Software.exception.WrongPasswordException;
import com.is.a.Software.repository.UserRepository;
import com.is.a.Software.security.JwtService;
import com.is.a.Software.service.AuthService;

@Service
public class AuthServiceImpl implements AuthService {

	private UserRepository userRepository;
	private EmailSerive emailService;
	private JwtService jwtService;
	private PasswordEncoder passwordEncode;
	private ModelMapper modelmapper;


	
	

	

	public AuthServiceImpl(UserRepository userRepository, EmailSerive emailService, JwtService jwtService,
			PasswordEncoder passwordEncode, ModelMapper modelmapper) {
		super();
		this.userRepository = userRepository;
		this.emailService = emailService;
		this.jwtService = jwtService;
		this.passwordEncode = passwordEncode;
		this.modelmapper = modelmapper;
	}

	@Override
	public void forgotPassword(String email) {
		
        if (!userRepository.existsByEmail(email)) {
            throw new RuntimeException("Invalid email");
        }

        
    
        String token = jwtService.generateResetToken(email);

    
        String link = "http://localhost:3000/reset-password?token=" + token;

    
        emailService.sendResetEmail(email, link);
	}

	@Override
	public void resetPassword(String token, String newPassword) {

        String email;

        try {
            email = jwtService.validateResetToken(token);
        } catch (Exception e) {
            throw new RuntimeException("Token expired or invalid");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        
        user.setPassword(passwordEncode.encode(newPassword));

        userRepository.save(user);
    }

	@Override
	public UserDto registerUser(UserDto userdto) {

		if (userRepository.existsByEmail(userdto.getEmail())) {
			throw new DuplicateUserException("Already have an account duplicate email");
		}
		User user = modelmapper.map(userdto, User.class);
		user.setRole(Role.USER);
		user.setStatus(UserStatus.ACTIVE);
		user.setPassword(passwordEncode.encode(user.getPassword()));
		User save = userRepository.save(user);
		UserDto savedUser = modelmapper.map(save, UserDto.class);
		return savedUser;
	}
	
	@Override
	public int returnOtp() {
		SecureRandom random = new SecureRandom();
		
		int otp = 100000 + random.nextInt(900000);
	
		return otp;
		}
	
		@Override
		public void changePassword(String email, String oldPassword, String newPassword) {
			User user = userRepository.findByEmail(email).orElseThrow(() ->  new UserNotFoundException("user not found"));
			
			if(!passwordEncode.matches(oldPassword, user.getPassword())) {
				throw new WrongPasswordException("Invalid Password");
			}
			
			user.setPassword(passwordEncode.encode(newPassword));
		    userRepository.save(user);	
			
		}

	

}
