package com.example.inventory.service;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;
import javax.naming.ldap.Rdn;
import java.io.IOException;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.List;

// ZERO TRUST - step 2 (authorization).
// Step 1 (authentication) is done by TLS itself: with server.ssl.client-auth=need, a client without a
// certificate signed by our CA never gets past the handshake.
// Here we read WHO the caller is (the certificate's CN) and check it against an allow-list.
@Component
public class ClientCertificateFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(ClientCertificateFilter.class);

    // Servlet container stores the verified client certificate chain under this request attribute
    private static final String CERT_ATTRIBUTE = "jakarta.servlet.request.X509Certificate";

    private final List<String> allowedClients;

    public ClientCertificateFilter(@Value("${mtls.allowed-clients}") String allowedClients) {
        this.allowedClients = Arrays.stream(allowedClients.split(",")).map(String::trim).toList();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        X509Certificate[] certificates = (X509Certificate[]) request.getAttribute(CERT_ATTRIBUTE);
        if (certificates == null || certificates.length == 0) {
            reject(response, 401, "Unauthorized", "Client certificate required");
            return;
        }

        String clientName = extractCommonName(certificates[0].getSubjectX500Principal().getName());
        if (clientName == null || !allowedClients.contains(clientName)) {
            log.warn("DENIED call from '{}' to {} (not in allow-list {})", clientName, request.getRequestURI(), allowedClients);
            reject(response, 403, "Forbidden", "Service '" + clientName + "' is not allowed to call this service");
            return;
        }

        log.info("ALLOWED call from '{}' to {}", clientName, request.getRequestURI());
        request.setAttribute("clientName", clientName);
        filterChain.doFilter(request, response);
    }

    private String extractCommonName(String distinguishedName) {
        try {
            for (Rdn rdn : new LdapName(distinguishedName).getRdns()) {
                if ("CN".equalsIgnoreCase(rdn.getType())) {
                    return rdn.getValue().toString();
                }
            }
        } catch (InvalidNameException e) {
            log.warn("Cannot parse certificate subject: {}", distinguishedName);
        }
        return null;
    }

    private void reject(HttpServletResponse response, int status, String error, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"status\":" + status + ",\"error\":\"" + error + "\",\"message\":\"" + message + "\"}");
    }
}
