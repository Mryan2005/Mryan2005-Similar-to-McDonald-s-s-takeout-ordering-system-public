package top.takeoutorderingsystem.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import top.mryan2005.simplifiedjava.MD5;
import top.takeoutorderingsystem.backend.pojo.Employee;
import top.takeoutorderingsystem.backend.pojo.User;
import top.takeoutorderingsystem.backend.util.PasswordHash;

import static org.junit.jupiter.api.Assertions.*;

class CredentialTest {
    @Test
    void saltsAndVerifiesNewAndLegacyPasswords() {
        var hash = PasswordHash.create("sample");
        assertNotEquals(hash.value(), PasswordHash.create("sample").value());
        assertTrue(PasswordHash.matches("sample", hash.value(), hash.salt()));
        assertFalse(PasswordHash.matches("other", hash.value(), hash.salt()));
        var old = new MD5().generateMd5HashPlusSalt("sample");
        assertTrue(PasswordHash.matches("sample", old.hash, old.salt));
        assertFalse(PasswordHash.matches("other", old.hash, old.salt));
    }

    @Test
    void responsesAndLogsOmitCredentials() throws Exception {
        var mapper = new ObjectMapper();
        for (var type : new Class<?>[]{Employee.class, User.class}) {
            var account = mapper.readValue("{\"password\":\"hidden\",\"passSalt\":\"sensitive\"}", type);
            var json = mapper.valueToTree(account);
            assertFalse(json.has("password") || json.has("passSalt"));
            assertFalse(account.toString().contains("hidden") || account.toString().contains("sensitive"));
        }
    }
}
