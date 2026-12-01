package cl.triskeledu.selfies;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
@RestControllerAdvice public class UploadErrors {
 @ExceptionHandler(MaxUploadSizeExceededException.class)
 public ResponseEntity<Map<String,String>> tooLarge(){return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(Map.of("error","Archivo superior al límite permitido"));}
}
