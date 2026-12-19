package com.example.portalsession.service;

import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Works on top of the SessionRegistry, which knows every active login session.
 */
@Service
public class SessionService {

    private final SessionRegistry sessionRegistry;

    public SessionService(SessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }

    public List<Map<String, Object>> getActiveSessions(String username) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object principal : sessionRegistry.getAllPrincipals()) {
            if (principal instanceof UserDetails user && user.getUsername().equals(username)) {
                for (SessionInformation info : sessionRegistry.getAllSessions(principal, false)) {
                    result.add(toMap(user.getUsername(), info));
                }
            }
        }
        return result;
    }

    public List<Map<String, Object>> getAllActiveSessions() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object principal : sessionRegistry.getAllPrincipals()) {
            if (principal instanceof UserDetails user) {
                for (SessionInformation info : sessionRegistry.getAllSessions(principal, false)) {
                    result.add(toMap(user.getUsername(), info));
                }
            }
        }
        return result;
    }

    // "Log out from all other devices"
    public int expireOtherSessions(String username, String currentSessionId) {
        int count = 0;
        for (Object principal : sessionRegistry.getAllPrincipals()) {
            if (principal instanceof UserDetails user && user.getUsername().equals(username)) {
                for (SessionInformation info : sessionRegistry.getAllSessions(principal, false)) {
                    if (!info.getSessionId().equals(currentSessionId)) {
                        info.expireNow();
                        count++;
                    }
                }
            }
        }
        return count;
    }

    // Admin: force every session of one user to end
    public int expireAllSessions(String username) {
        return expireOtherSessions(username, "");
    }

    private Map<String, Object> toMap(String username, SessionInformation info) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("username", username);
        map.put("sessionId", info.getSessionId());
        map.put("lastRequest", info.getLastRequest().toInstant().toString());
        map.put("expired", info.isExpired());
        return map;
    }
}
