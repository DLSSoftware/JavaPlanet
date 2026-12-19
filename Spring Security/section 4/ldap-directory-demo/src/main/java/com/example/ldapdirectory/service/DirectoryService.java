package com.example.ldapdirectory.service;

import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.ContextSource;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.query.LdapQuery;
import org.springframework.ldap.query.LdapQueryBuilder;
import org.springframework.stereotype.Service;

import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reads employee entries from the LDAP directory (ou=people). */
@Service
public class DirectoryService {

    private final LdapTemplate ldapTemplate;

    public DirectoryService(ContextSource contextSource) {
        this.ldapTemplate = new LdapTemplate(contextSource);
    }

    private static String valueOf(Attributes attributes, String name) throws NamingException {
        Attribute attribute = attributes.get(name);
        if (attribute == null || attribute.get() == null) {
            return null;
        }
        return String.valueOf(attribute.get());
    }

    private static final AttributesMapper<Map<String, String>> PERSON_MAPPER = attributes -> {
        Map<String, String> person = new LinkedHashMap<>();
        person.put("uid", valueOf(attributes, "uid"));
        person.put("name", valueOf(attributes, "cn"));
        person.put("email", valueOf(attributes, "mail"));
        person.put("title", valueOf(attributes, "title"));
        person.put("department", valueOf(attributes, "departmentNumber"));
        person.put("phone", valueOf(attributes, "telephoneNumber"));
        return person;
    };

    // Search by part of the name; an empty name returns everybody
    public List<Map<String, String>> search(String name) {
        LdapQuery query;
        if (name == null || name.isBlank()) {
            query = LdapQueryBuilder.query()
                    .base("ou=people")
                    .where("objectclass").is("inetOrgPerson");
        } else {
            query = LdapQueryBuilder.query()
                    .base("ou=people")
                    .where("objectclass").is("inetOrgPerson")
                    .and("cn").like("*" + name.trim() + "*");
        }
        return ldapTemplate.search(query, PERSON_MAPPER);
    }

    // One employee by login name, or null when not found
    public Map<String, String> findByUid(String uid) {
        LdapQuery query = LdapQueryBuilder.query()
                .base("ou=people")
                .where("uid").is(uid);
        List<Map<String, String>> result = ldapTemplate.search(query, PERSON_MAPPER);
        return result.isEmpty() ? null : result.get(0);
    }
}
