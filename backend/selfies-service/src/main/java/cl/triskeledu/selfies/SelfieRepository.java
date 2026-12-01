package cl.triskeledu.selfies;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
@Repository public class SelfieRepository {
 private final JdbcTemplate db;
 public SelfieRepository(JdbcTemplate db){this.db=db;}
 public record Evidence(String id,long pointId,String mime,String createdAt,boolean awarded,boolean deleted) {}
 private Evidence map(java.sql.ResultSet r,int i)throws java.sql.SQLException{return new Evidence(r.getString("id"),r.getLong("point_id"),r.getString("mime"),r.getString("created_at"),r.getBoolean("awarded"),r.getBoolean("deleted"));}
 public Optional<Evidence> byPoint(String owner,long point){return db.query("SELECT id,point_id,mime,created_at,awarded,deleted FROM selfie WHERE owner=? AND point_id=?",this::map,owner,point).stream().findFirst();}
 public Optional<Evidence> byId(String owner,String id){return db.query("SELECT id,point_id,mime,created_at,awarded,deleted FROM selfie WHERE owner=? AND id=?",this::map,owner,id).stream().findFirst();}
 public List<Evidence> list(String owner){return db.query("SELECT id,point_id,mime,created_at,awarded,deleted FROM selfie WHERE owner=? AND deleted=FALSE ORDER BY created_at DESC",this::map,owner);}
 public Evidence insert(String owner,long point,String mime,byte[] bytes){
  try{db.update("INSERT INTO selfie(id,owner,point_id,mime,photo) VALUES(?,?,?,?,?)",UUID.randomUUID().toString(),owner,point,mime,bytes);}catch(DuplicateKeyException e){if(byPoint(owner,point).isEmpty())throw e;}
  return byPoint(owner,point).orElseThrow();
 }
 public void confirm(String owner,String id){db.update("UPDATE selfie SET awarded=TRUE WHERE owner=? AND id=? AND deleted=FALSE",owner,id);}
 public byte[] photo(String owner,String id){return db.query("SELECT photo FROM selfie WHERE owner=? AND id=? AND deleted=FALSE",(r,i)->r.getBytes(1),owner,id).stream().findFirst().orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));}
 public void delete(String owner,String id){db.update("UPDATE selfie SET photo=NULL,deleted=TRUE WHERE owner=? AND id=?",owner,id);}
}
