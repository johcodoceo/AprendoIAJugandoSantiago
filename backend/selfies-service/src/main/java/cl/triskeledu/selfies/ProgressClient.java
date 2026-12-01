package cl.triskeledu.selfies;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Component public class ProgressClient {
 private final RestClient client;private final String secret;
 public ProgressClient(@LoadBalanced RestClient.Builder builder, @Value("${app.progress.url}") String url,@Value("${app.internal.secret}") String secret){
  this.secret=secret;var factory=new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build());factory.setReadTimeout(Duration.ofSeconds(8));client=builder.baseUrl(url).requestFactory(factory).build();
 }
 public void requireQr(String owner,long point){try{client.get().uri("/internal/qr/{owner}/{point}",owner,point).header("X-Internal-Key",secret).retrieve().toBodilessEntity();}catch(HttpClientErrorException.Conflict e){throw new ResponseStatusException(HttpStatus.CONFLICT,"Primero registra el QR");}catch(RestClientException e){throw unavailable();}}
 public void award(String owner,long point,String id){try{client.post().uri("/internal/selfies").header("X-Internal-Key",secret).body(Map.of("owner",owner,"pointId",point,"evidenceId",id)).retrieve().toBodilessEntity();}catch(RestClientException e){throw unavailable();}}
 private ResponseStatusException unavailable(){return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Progreso no disponible; reintenta");}
}
