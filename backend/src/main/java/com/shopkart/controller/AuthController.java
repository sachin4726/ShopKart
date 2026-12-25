package com.shopkart.controller;
import com.shopkart.dto.*; import com.shopkart.entity.*; import com.shopkart.repository.UserRepository; import com.shopkart.security.JwtService;
import jakarta.validation.Valid; import org.springframework.http.*; import org.springframework.security.authentication.*; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users; private final PasswordEncoder encoder; private final AuthenticationManager auth; private final JwtService jwt;
 public AuthController(UserRepository u,PasswordEncoder e,AuthenticationManager a,JwtService j){users=u;encoder=e;auth=a;jwt=j;}
 @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r){
  if(users.existsByEmail(r.email().toLowerCase())) return ResponseEntity.badRequest().body(java.util.Map.of("message","Email already registered"));
  User newUser = new User(r.name(),r.email().toLowerCase(),encoder.encode(r.password()),Role.CUSTOMER);
  if(r.phone() != null && !r.phone().isBlank()) newUser.setPhone(r.phone().trim());
  User u=users.save(newUser);
  return ResponseEntity.status(HttpStatus.CREATED).body(response(u));
 }
 @PostMapping("/login") public AuthResponse login(@Valid @RequestBody AuthRequest r){
  auth.authenticate(new UsernamePasswordAuthenticationToken(r.email().toLowerCase(),r.password()));
  return response(users.findByEmail(r.email().toLowerCase()).orElseThrow());
 }
 private AuthResponse response(User u){return new AuthResponse(jwt.generate(u.getEmail()),u.getId(),u.getName(),u.getEmail(),u.getRole().name());}
}
