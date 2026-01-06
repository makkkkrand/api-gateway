package com.practice.security.filter;

import com.practice.security.model.UserAccount;
import com.practice.security.service.impl.JwtService;
import com.practice.security.service.PermissionService;
import com.practice.security.service.ServiceMappingService;
import com.practice.security.service.UserAccountRepository;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
public class JwtAuthFilter implements WebFilter {
    private final JwtService jwt;
    private final UserAccountRepository repo;
    private final PermissionService permissionService;
    private final ServiceMappingService mappingService;


    public JwtAuthFilter(JwtService jwt, UserAccountRepository repo, PermissionService permissionService, ServiceMappingService mappingService) {
        this.jwt = jwt;
        this.repo = repo;
        this.permissionService = permissionService;
        this.mappingService = mappingService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        var request = exchange.getRequest();
        String auth = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (auth == null || !auth.startsWith("Bearer ")) {
            // SecurityWebFilterChain will enforce auth; we pass through here
            return chain.filter(exchange);
        }
        try {
//            Claims claims = jwt.parse(auth.substring(7));
//            var userOpt = repo.findByUsername(claims.getSubject());
//            if (userOpt.isEmpty()) {
//                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
//                return exchange.getResponse().setComplete();
//            }
//            var user = userOpt.get();
//            if (user.getRoles().contains("ADMIN")) return chain.filter(exchange);
//            // TODO: check user.permissions for fine-grained access
//            return chain.filter(exchange);
//        } catch (Exception e) {
//            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
//            return exchange.getResponse().setComplete();
//        }




            Claims claims = jwt.parse(auth.substring(7));
        String username = claims.getSubject();

        return Mono.fromCallable(() -> repo.findByUsername(username))
                .flatMap(opt -> {
                    if (opt.isEmpty()) {
                        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                        return exchange.getResponse().setComplete();
                    }

                    UserAccount user = opt.get();

                    // Admin role shortcut
                    if (user.getRoles() != null && user.getRoles().contains("ADMIN")) {
                        return chain.filter(exchange);
                    }

                    // Fine-grained check
                    String path = request.getURI().getPath();
                    String method = request.getMethod().name();
                    String serviceId = mappingService.resolveServiceId(path);

                    boolean allowed = permissionService.isAuthorized(user, path, method, serviceId);
                    if (!allowed) {
                        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                        return exchange.getResponse().setComplete();
                    }

                    return chain.filter(exchange);
                })
                .subscribeOn(Schedulers.boundedElastic());

    } catch (Exception e) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

}
}
