package com.ecommerce.project.security.jwt;

import com.ecommerce.project.security.services.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AuthTokenFilter extends OncePerRequestFilter {

    @Autowired
    private  JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    private Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
          logger.debug("AuthTokenFilter callled for uri {}", request.getRequestURI());
          try {
            String jwt=parseJwt(request);
            if(jwt!=null && jwtUtils.validateJwtToken(jwt)){
               String username=jwtUtils.getUsernameFromToken(jwt);
               UserDetails userDetails= userDetailsService.loadUserByUsername(username);
                UsernamePasswordAuthenticationToken authentication=new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);

                logger.debug("Role from JWT: {}", userDetails.getAuthorities());

            }
          }catch (Exception e){
               logger.error("Cannot set user authentication: {}",e);
          }

          filterChain.doFilter(request,response);
    }

//    private String parseJwt(HttpServletRequest request){
//        String jwt=jwtUtils.getJwtTokenFromCookies(request);
//        logger.debug("AuthTokenFilter parsed jwt token {}", jwt);
//        return jwt;
//    }
    private String parseJwt(HttpServletRequest request){
        String jwt=jwtUtils.getJwtTokenFromCookies(request);
        logger.debug("AuthTokenFilter parsed jwt token {}", jwt);
        if(jwt!=null){
            return jwt;
        }
        String header=jwtUtils.getJwtFromHeader(request);
        if(header!=null){
            return header;
        }

        return null;
    }
}
