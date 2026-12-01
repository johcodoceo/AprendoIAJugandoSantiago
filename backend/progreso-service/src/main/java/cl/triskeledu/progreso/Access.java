package cl.triskeledu.progreso;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Component
public class Access {
 private final String secret;
 public Access(@Value("${app.internal.secret}") String secret) {
   if(secret.length()<32) throw new IllegalStateException("Configure APP_INTERNAL_SECRET (minimo 32 caracteres)");
   this.secret=secret;
 }
 public String owner(String auth) {
   if(auth==null || !auth.matches("Bearer [a-f0-9]{64}")) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
   try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(auth.substring(7).getBytes(StandardCharsets.UTF_8))); }
   catch(java.security.NoSuchAlgorithmException ex){throw new IllegalStateException(ex);}
 }
 public void internal(String supplied) {
   if(supplied==null || !MessageDigest.isEqual(secret.getBytes(StandardCharsets.UTF_8),supplied.getBytes(StandardCharsets.UTF_8))) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
 }
}
