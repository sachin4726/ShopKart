package com.shopkart.util;
import com.shopkart.entity.User; import com.shopkart.repository.UserRepository;
import org.springframework.security.core.Authentication; import org.springframework.security.core.context.SecurityContextHolder; import org.springframework.stereotype.Component;
@Component
public class CurrentUser {
 private final UserRepository users;
 public CurrentUser(UserRepository users){this.users=users;}
 public User get(){Authentication a=SecurityContextHolder.getContext().getAuthentication();return users.findByEmail(a.getName()).orElseThrow();}
}
