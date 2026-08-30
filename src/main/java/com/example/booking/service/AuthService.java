package com.example.booking.service;
import com.example.booking.dto.*; 
import com.example.booking.security.JwtService; 
import org.springframework.security.authentication.*; 
import org.springframework.security.core.userdetails.UserDetails; 
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
@Service public class AuthService 
{ 
	private final AuthenticationManager manager; 
	private final JwtService jwt; 
	
	public AuthService(AuthenticationManager m,JwtService j)
	{
		manager=m;jwt=j;
	} 
	public LoginResponse login(LoginRequest r)
	{
		Authentication a=manager.authenticate(new UsernamePasswordAuthenticationToken(r.username(),r.password())); 
		UserDetails u=(UserDetails)a.getPrincipal(); 
		String role=u.getAuthorities().iterator().next().getAuthority().replace("ROLE_",""); 
		return new LoginResponse(jwt.generateToken(u),"Bearer",u.getUsername(),role);
		
	} 
	
}
