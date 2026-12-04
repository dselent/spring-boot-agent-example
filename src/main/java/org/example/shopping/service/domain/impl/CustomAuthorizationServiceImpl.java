package org.example.shopping.service.domain.impl;

import java.util.Optional;
import java.util.function.LongPredicate;

import lombok.RequiredArgsConstructor;
import org.example.shopping.repository.OrderRepository;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.authentication.AuthenticationTrustResolverImpl;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

/**
 * Evaluates controller and transactional authorization policies in the secure profile.
 *
 * <p>The JWT issuer assigns the {@code shop_user_id} claim from the provisioned shopping account.</p>
 *
 * @author dselent
 */
@Service
@RequiredArgsConstructor
public class CustomAuthorizationServiceImpl
{
    private final OrderRepository orders;
    private final Environment environment;
    private final AuthenticationTrustResolver trustResolver = new AuthenticationTrustResolverImpl();

    // ===============================
    // Aggregate authorization methods
    // ===============================

    /**
     * Checks access to a user profile or a user-scoped order operation.
     *
     * @param authentication the current request authentication
     * @param userId the shopping user ID
     * @return whether the current policy allows access
     */
    public boolean canAccessUser(Authentication authentication, long userId)
    {
        return isAdmin(authentication) || shoppingUserId(authentication)
                .filter(id -> id == userId)
                .isPresent();
    }

    /**
     * Checks access to an existing order.
     *
     * @param authentication the current request authentication
     * @param orderId the order ID
     * @return whether the current policy allows access
     */
    public boolean canAccessOrder(Authentication authentication, long orderId)
    {
        LongPredicate ownsOrder = callerId -> orders.existsByIdAndUser_Id(orderId, callerId);
        return canAccessOrder(authentication, ownsOrder);
    }

    /**
     * Allows administrators to replace any order and other callers to replace orders they own
     * while retaining ownership.
     *
     * @param authentication the current request authentication
     * @param orderId        the existing order ID
     * @param userId         the requested owner ID
     * @return whether the current policy allows replacement
     */
    public boolean canReplaceOrder(Authentication authentication, long orderId, long userId)
    {
        LongPredicate ownsOrder = callerId -> orders.existsByIdAndUser_Id(orderId, callerId);
        return canReplaceOrder(authentication, userId, ownsOrder);
    }

    /**
     * Checks whether the caller can list shopping users and orders.
     *
     * @param authentication the current request authentication
     * @return whether the caller is an administrator or has a valid shopping identity
     */
    public boolean canListUsersAndOrders(Authentication authentication)
    {
        return isAdmin(authentication) || shoppingUserId(authentication).isPresent();
    }

    private boolean canAccessOrder(Authentication authentication, LongPredicate ownsOrder)
    {
        return isAdmin(authentication) || shoppingUserId(authentication)
                .filter(ownsOrder::test)
                .isPresent();
    }

    private boolean canReplaceOrder(Authentication authentication, long userId, LongPredicate ownsOrder)
    {
        LongPredicate retainsOwnership = callerId -> callerId == userId && ownsOrder.test(callerId);
        return canAccessOrder(authentication, retainsOwnership);
    }

    // ===============================
    // Transactional enforcement and collection scoping
    // ===============================

    /**
     * Checks access against the owner of the order loaded in the transaction.
     *
     * @param ownerId the current owner ID read inside the transaction
     * @throws AccessDeniedException if the caller cannot access the order in the secure profile
     */
    public void requireOrderAccess(long ownerId)
    {
        if (!environment.acceptsProfiles(Profiles.of("secure")))
        {
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!canAccessOrder(authentication, callerId -> callerId == ownerId))
        {
            throw new AccessDeniedException("The order belongs to another shopping user.");
        }
    }

    /**
     * Checks replacement permission against the owner of the locked order.
     *
     * @param ownerId the current owner ID read inside the transaction
     * @param userId  the requested owner ID
     * @throws AccessDeniedException if the caller cannot replace the order in the secure profile
     */
    public void requireOrderReplacementAccess(long ownerId, long userId)
    {
        if (!environment.acceptsProfiles(Profiles.of("secure")))
        {
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!canReplaceOrder(authentication, userId, callerId -> callerId == ownerId))
        {
            throw new AccessDeniedException("The caller is not permitted to replace this order.");
        }
    }

    /**
     * Resolves the shopping identity used to scope a domain operation.
     *
     * @return the caller's ID, or empty for administrators and when the secure profile is inactive
     * @throws AccessDeniedException if the secure profile requires an identity and none is available
     */
    public Optional<Long> scopedShoppingUserId()
    {
        if (!environment.acceptsProfiles(Profiles.of("secure")))
        {
            return Optional.empty();
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (isAdmin(authentication))
        {
            return Optional.empty();
        }

        Long userId = shoppingUserId(authentication)
                .orElseThrow(() -> new AccessDeniedException("A shopping user identity is required."));
        return Optional.of(userId);
    }

    // ===============================
    // Non-aggregate authorization methods
    // ===============================

    /**
     * Checks the baseline requirement for shopping endpoints.
     *
     * @param authentication the current request authentication
     * @return whether the caller is authenticated and non-anonymous
     */
    public boolean isAuthenticated(Authentication authentication)
    {
        return trustResolver.isAuthenticated(authentication);
    }

    /**
     * Checks whether the authenticated caller has the administrator role.
     *
     * @param authentication the current request authentication
     * @return whether the caller is an administrator
     */
    public boolean isAdmin(Authentication authentication)
    {
        return isAuthenticated(authentication) && authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority) || "ROLE_Admin".equals(authority));
    }

    private Optional<Long> shoppingUserId(Authentication authentication)
    {
        if (!isAuthenticated(authentication) || !(authentication instanceof JwtAuthenticationToken jwt))
        {
            return Optional.empty();
        }

        Object claim = jwt.getToken().getClaims().get("shop_user_id");
        
        if (!(claim instanceof String value) || !value.matches("[1-9][0-9]{0,18}"))
        {
            return Optional.empty();
        }
        
        try
        {
            long userId = Long.parseLong(value);
            return Optional.of(userId);
        }
        catch (NumberFormatException exception)
        {
            return Optional.empty();
        }
    }
}
