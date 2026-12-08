package repository;

import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import java.util.Hashtable;

public class EmailDomainRepository {
    public boolean exists(String domain) {
        Hashtable<String, String> environment = new Hashtable<>();
        environment.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
        environment.put("com.sun.jndi.dns.timeout.initial", "1500");
        environment.put("com.sun.jndi.dns.timeout.retries", "1");

        DirContext context = null;
        try {
            context = new InitialDirContext(environment);
            for (String recordType : new String[]{"MX", "A", "AAAA"}) {
                try {
                    Attributes records = context.getAttributes(domain, new String[]{recordType});
                    Attribute record = records.get(recordType);
                    if (record != null && record.size() > 0) return true;
                } catch (NamingException ignored) {
                    // A domain may have one record type without the others.
                }
            }
        } catch (NamingException exception) {
            return false;
        } finally {
            if (context != null) {
                try {
                    context.close();
                } catch (NamingException ignored) {
                    // Closing a DNS context does not affect the validation result.
                }
            }
        }
        return false;
    }
}