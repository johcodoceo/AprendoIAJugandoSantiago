package cl.triskeledu.progreso;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service public class ProgressService {
 private final ProgressRepository repo; private final Catalog catalog;
 public ProgressService(ProgressRepository repo,Catalog catalog){this.repo=repo;this.catalog=catalog;}
 public record Summary(int score,int qrFound,int videosSeen,int selfiesCompleted,List<ProgressRepository.Event> history) {}
 public void qr(String owner,long point,String code){catalog.check(point,code,false);repo.insert(owner,point,"QR",10,null);}
 public void video(String owner,long point,String code){catalog.check(point,code,false);requireQr(owner,point);repo.insert(owner,point,"VIDEO",0,null);}
 public void requireQr(String owner,long point){if(!repo.exists(owner,point,"QR"))throw new ResponseStatusException(HttpStatus.CONFLICT,"Primero registra el QR");}
 public void selfie(String owner,long point,String evidence){catalog.tourist(point);requireQr(owner,point);repo.insert(owner,point,"SELFIE",100,evidence);}
 public Summary summary(String owner){var h=repo.list(owner);return new Summary(h.stream().mapToInt(ProgressRepository.Event::points).sum(),count(h,"QR"),count(h,"VIDEO"),count(h,"SELFIE"),h);}
 private int count(List<ProgressRepository.Event> h,String kind){return (int)h.stream().filter(e->e.kind().equals(kind)).count();}
}
