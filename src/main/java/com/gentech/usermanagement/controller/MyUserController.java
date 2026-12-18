package com.gentech.usermanagement.controller;

import com.gentech.usermanagement.entity.MyUser;
import com.gentech.usermanagement.service.MyUserDetailsService;
import com.gentech.usermanagement.service.MyUserService;
import com.gentech.usermanagement.webtoken.JwtService;
import com.gentech.usermanagement.webtoken.LoginForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/v1")
public class MyUserController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private MyUserDetailsService myUserDetailsService;

	@Autowired
	private MyUserService service;
	
	@PostMapping("/register")
	public MyUser registerUser(@RequestBody MyUser user)
	{
		return service.registerUser(user);
	}

    @PutMapping("/admin/approve/{id}")
    public MyUser approveUser(@PathVariable("id") Long id)
    {
        return  service.approveUser(id);
    }

    @PostMapping("/authenticate")
    public ResponseEntity<String> authenticateAndGetToken(@RequestBody LoginForm loginForm)
    {
        Authentication authentication=authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginForm.username(), loginForm.password()));
        if(authentication.isAuthenticated())
        {
           // return new ResponseEntity<>(jwtService.generateToken(myUserDetailsService.loadUserByUsername(loginForm.username())), HttpStatus.OK);
            String token = jwtService.generateToken(myUserDetailsService.loadUserByUsername(loginForm.username()));
            return ResponseEntity.ok().body(token.trim());
        }
        else
        {
            return new ResponseEntity<>("Invalid Credentials or Admin has not approved the User", HttpStatus.UNAUTHORIZED);
            //throw new UsernameNotFoundException("Invalid Credentails!!!");
        }
    }

//    @PostMapping("/login")
//    public ResponseEntity<String> loginApp(@RequestBody LoginForm loginForm)
//    {
//        Authentication authentication=authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(loginForm.username(), loginForm.password()));
//        if(authentication.isAuthenticated())
//        {
//            return new ResponseEntity<>("Login is Successful", HttpStatus.OK);
//        }
//        else
//        {
//            return new ResponseEntity<>("Invalid Credentails!!!", HttpStatus.UNAUTHORIZED);
//            //throw new UsernameNotFoundException("Invalid Credentails!!!");
//        }
//
//    }
}
