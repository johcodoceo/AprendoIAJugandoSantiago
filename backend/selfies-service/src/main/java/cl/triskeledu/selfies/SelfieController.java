package cl.triskeledu.selfies;
import java.io.IOException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
import java.util.List;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/selfies") public class SelfieController {
 private final Access access;private final SelfieService service;
 public SelfieController(Access access,SelfieService service){this.access=access;this.service=service;}
 @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public SelfieRepository.Evidence upload(@RequestHeader(value="Authorization",required=false) String auth,@RequestParam long pointId,@RequestPart("photo") MultipartFile photo)throws IOException{
  String owner=access.owner(auth);if(pointId<=0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);if(photo.isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST);return service.upload(owner,pointId,photo.getBytes());
 }
 @GetMapping public List<SelfieRepository.Evidence> list(@RequestHeader(value="Authorization",required=false) String auth){return service.list(access.owner(auth));}
 @GetMapping("/{id}") public SelfieRepository.Evidence get(@RequestHeader(value="Authorization",required=false) String auth,@PathVariable String id){return service.get(access.owner(auth),id);}
 @GetMapping("/{id}/foto") public ResponseEntity<byte[]> photo(@RequestHeader(value="Authorization",required=false) String auth,@PathVariable String id){String owner=access.owner(auth);return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).cacheControl(CacheControl.noStore()).header("X-Content-Type-Options","nosniff").body(service.photo(owner,id));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@RequestHeader(value="Authorization",required=false) String auth,@PathVariable String id){service.delete(access.owner(auth),id);}
}
