package cl.triskeledu.progreso;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
@Repository public class ProgressRepository {
 private final JdbcTemplate db;
 public ProgressRepository(JdbcTemplate db){this.db=db;}
 public record Event(long pointId,String kind,int points,String evidenceId,String createdAt) {}
 public boolean exists(String owner,long point,String kind){return Boolean.TRUE.equals(db.queryForObject("SELECT COUNT(*) > 0 FROM progress_event WHERE owner=? AND point_id=? AND kind=?",Boolean.class,owner,point,kind));}
 public void insert(String owner,long point,String kind,int points,String evidence){
  try {db.update("INSERT INTO progress_event(owner,point_id,kind,points,evidence_id) VALUES(?,?,?,?,?)",owner,point,kind,points,evidence);}
  catch(DuplicateKeyException ex){if(!exists(owner,point,kind)) throw ex;}
 }
 public List<Event> list(String owner){return db.query("SELECT * FROM progress_event WHERE owner=? ORDER BY created_at, point_id, kind",(r,i)->new Event(r.getLong("point_id"),r.getString("kind"),r.getInt("points"),r.getString("evidence_id"),r.getString("created_at")),owner);}
}
