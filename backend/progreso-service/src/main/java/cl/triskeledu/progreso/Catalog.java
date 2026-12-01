package cl.triskeledu.progreso;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Component
public class Catalog {
 record Place(String code, boolean tourist) {}
 private final Map<Long,Place> places=new HashMap<>();
 public Catalog(@Value("${app.catalog}") String config) {
   for(String part:config.split(",")) { String[] p=part.split(":",3); places.put(Long.parseLong(p[0]),new Place(p[1],Boolean.parseBoolean(p[2]))); }
 }
 public void check(long point,String code,boolean selfie) {
   Place p=places.get(point);
   if(p==null || !p.code().equals(code) || (selfie && !p.tourist())) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Lugar o QR no autorizado");
 }
 public void tourist(long point) { if(!places.containsKey(point)||!places.get(point).tourist()) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY); }
}
