package cl.triskeledu.selfies;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service public class SelfieService {
 private final SelfieRepository repo;private final PhotoValidator validator;private final ProgressClient progress;
 public SelfieService(SelfieRepository repo,PhotoValidator validator,ProgressClient progress){this.repo=repo;this.validator=validator;this.progress=progress;}
 public SelfieRepository.Evidence upload(String owner,long point,byte[] bytes){
  var existing=repo.byPoint(owner,point);
  if(existing.isPresent()&&existing.get().deleted())throw new ResponseStatusException(HttpStatus.GONE,"Evidencia eliminada; recompensa conservada");
  var image=validator.verify(point,bytes);progress.requireQr(owner,point);
  var e=existing.orElseGet(()->repo.insert(owner,point,image.mime(),image.bytes()));
  if(e.deleted())throw new ResponseStatusException(HttpStatus.GONE);
  if(!e.awarded()){progress.award(owner,point,e.id());repo.confirm(owner,e.id());}
  return get(owner,e.id());
 }
 public SelfieRepository.Evidence get(String owner,String id){return repo.byId(owner,id).filter(e->!e.deleted()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 public List<SelfieRepository.Evidence> list(String owner){return repo.list(owner);}
 public byte[] photo(String owner,String id){get(owner,id);return repo.photo(owner,id);}
 public void delete(String owner,String id){get(owner,id);repo.delete(owner,id);}
}
