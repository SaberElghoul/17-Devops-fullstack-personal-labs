package lab.devops.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.*;
import java.util.stream.Collectors;

public class KeycloakRealmRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {
  private final String resourceClient;

  public KeycloakRealmRoleConverter(){
    // Override by env var RESOURCE_CLIENT_ID if needed
    this.resourceClient = System.getenv().getOrDefault("RESOURCE_CLIENT_ID", "spring-app");
  }

  @Override
  public Collection<GrantedAuthority> convert(Jwt jwt) {
    Set<String> roles = new HashSet<>();

    // realm_access.roles
    Map<String,Object> realmAccess = jwt.getClaim("realm_access");
    if (realmAccess != null && realmAccess.get("roles") instanceof Collection<?> rr){
      rr.forEach(r -> roles.add(String.valueOf(r)));
    }

    // resource_access.<client>.roles
    Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
    if (resourceAccess != null && resourceAccess.get(resourceClient) instanceof Map<?,?> client){
      Object cr = ((Map<?,?>)client).get("roles");
      if (cr instanceof Collection<?> crs){
        crs.forEach(r -> roles.add(String.valueOf(r)));
      }
    }

    // scopes (scope claim) -> SCOPE_x
    Object scope = jwt.getClaim("scope");
    if (scope instanceof String s){
      for (String sc : s.split(" ")) roles.add("SCOPE_" + sc);
    }

    return roles.stream()
        .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
        .map(SimpleGrantedAuthority::new)
        .collect(Collectors.toSet());
  }
}
