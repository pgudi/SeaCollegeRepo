package com.gentech.usermanagement.controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "http://localhost:3000")
public class ContentController {

	@GetMapping("/home")
	public String handleHomePage()
	{
		return "Home Page has displayed Successfully";
	}

	@GetMapping("/user")
	public String handleUserHomePage()
	{
		return "The User Home Page has displayed Successfully";
	}
	
	@GetMapping("/admin")
	public String handleAdminHomePage()
	{
		return "The Admin Home Page has displayed Successfully";
	}
	

}
