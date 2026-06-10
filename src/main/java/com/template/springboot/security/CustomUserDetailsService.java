package com.template.springboot.security;

import com.template.springboot.entity.User;
import com.template.springboot.exception.AppException;
import com.template.springboot.exception.ErrorCode;
import com.template.springboot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Loads {@link UserDetails} from the database for Spring Security authentication.
 *
 * <p>{@code loadUserByUsername} accepts either a username or email to support
 * flexible login.  {@code loadUserById} is used by the JWT filter after token
 * validation.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Called by Spring Security's {@link org.springframework.security.authentication.AuthenticationManager}.
     * The {@code username} parameter accepts both username and email.
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameOrEmail(usernameOrEmail)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found: " + usernameOrEmail));

        if (!user.isEnabled()) {
            throw new AppException(ErrorCode.USER_DISABLED);
        }

        return UserPrincipal.create(user);
    }

    /**
     * Called by {@link JwtAuthenticationFilter} after token validation.
     * Fetching by ID is faster and unambiguous.
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND,
                        "User not found with id: " + id));
        return UserPrincipal.create(user);
    }
}
