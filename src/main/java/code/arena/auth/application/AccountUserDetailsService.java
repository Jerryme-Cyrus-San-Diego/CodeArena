package code.arena.auth.application;

import code.arena.account.domain.Account;
import code.arena.account.persistence.AccountRepository;
import code.arena.administration.domain.AdminPermission;
import code.arena.administration.persistence.AdminPermissionGrantRepository;
import code.arena.auth.security.AccountPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class AccountUserDetailsService implements UserDetailsService {

    private final AccountRepository accountRepository;
    private final AdminPermissionGrantRepository adminPermissionGrantRepository;

    public AccountUserDetailsService(
            AccountRepository accountRepository,
            AdminPermissionGrantRepository adminPermissionGrantRepository) {
        this.accountRepository = accountRepository;
        this.adminPermissionGrantRepository = adminPermissionGrantRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        String identifier = usernameOrEmail.trim().toLowerCase(Locale.ROOT);
        Account account = accountRepository.findByUsernameIgnoreCase(identifier)
                .or(() -> accountRepository.findByEmailIgnoreCase(identifier))
                .orElseThrow(() -> new UsernameNotFoundException("Account not found"));

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        for (AdminPermission permission : adminPermissionGrantRepository
                .findPermissionsByAccountId(account.getId())) {
            authorities.add(new SimpleGrantedAuthority(permission.name()));
        }

        return new AccountPrincipal(account.getId(), account.getUsername(), account.getPasswordHash(), authorities);
    }
}
