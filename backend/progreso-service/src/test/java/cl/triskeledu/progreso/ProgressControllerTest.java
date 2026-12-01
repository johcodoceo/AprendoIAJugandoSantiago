package cl.triskeledu.progreso;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"eureka.client.enabled=false","spring.cloud.discovery.enabled=false","spring.datasource.url=jdbc:h2:mem:progress_test;DB_CLOSE_DELAY=-1","app.internal.secret=local-test-secret-not-for-production-0123456789"})
@AutoConfigureMockMvc class ProgressControllerTest {
 @Autowired MockMvc mvc;
 private static final String SECRET="local-test-secret-not-for-production-0123456789";
 private String auth(){byte[] b=new byte[32];new java.security.SecureRandom().nextBytes(b);return "Bearer "+HexFormat.of().formatHex(b);}
 private String owner(String auth)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(auth.substring(7).getBytes(StandardCharsets.UTF_8)));}
 private String qr(long id){return "{\"pointId\":"+id+",\"code\":\"demo-santiago-ia-0"+id+"\"}";}
 private String bonus(String owner,long point,String id){return "{\"owner\":\""+owner+"\",\"pointId\":"+point+",\"evidenceId\":\""+id+"\"}";}
 @Test void historyAndDuplicateRewards()throws Exception{
  String a=auth(),o=owner(a),id=java.util.UUID.randomUUID().toString();
  for(int i=0;i<2;i++)mvc.perform(post("/api/progreso/qr").header("Authorization",a).contentType(MediaType.APPLICATION_JSON).content(qr(1))).andExpect(status().isNoContent());
  mvc.perform(post("/api/progreso/video").header("Authorization",a).contentType(MediaType.APPLICATION_JSON).content(qr(1))).andExpect(status().isNoContent());
  for(int i=0;i<2;i++)mvc.perform(post("/internal/selfies").header("X-Internal-Key",SECRET).contentType(MediaType.APPLICATION_JSON).content(bonus(o,1,id))).andExpect(status().isNoContent());
  mvc.perform(get("/api/progreso").header("Authorization",a)).andExpect(status().isOk()).andExpect(jsonPath("$.score").value(110)).andExpect(jsonPath("$.selfiesCompleted").value(1)).andExpect(jsonPath("$.videosSeen").value(1)).andExpect(jsonPath("$.history.length()").value(3));
  mvc.perform(get("/api/progreso").header("Authorization",auth())).andExpect(jsonPath("$.score").value(0));
 }
 @Test void unauthorizedAndConditions()throws Exception{
  String a=auth(),o=owner(a),id=java.util.UUID.randomUUID().toString();
  mvc.perform(get("/api/progreso")).andExpect(status().isUnauthorized());
  mvc.perform(post("/internal/selfies").contentType(MediaType.APPLICATION_JSON).content(bonus(o,1,id))).andExpect(status().isForbidden());
  mvc.perform(post("/internal/selfies").header("X-Internal-Key",SECRET).contentType(MediaType.APPLICATION_JSON).content(bonus(o,1,id))).andExpect(status().isConflict());
  mvc.perform(post("/api/progreso/qr").header("Authorization",a).contentType(MediaType.APPLICATION_JSON).content("{\"pointId\":1,\"code\":\"fake\"}")).andExpect(status().isUnprocessableEntity());
  mvc.perform(post("/api/progreso/qr").header("Authorization",a).contentType(MediaType.APPLICATION_JSON).content(qr(6))).andExpect(status().isNoContent());
  mvc.perform(post("/internal/selfies").header("X-Internal-Key",SECRET).contentType(MediaType.APPLICATION_JSON).content(bonus(o,6,id))).andExpect(status().isUnprocessableEntity());
  mvc.perform(get("/api/salud")).andExpect(status().isOk());
 }

 @Test void internalEligibilityRequiresKeyAndQr() throws Exception {
  String a=auth(),o=owner(a);
  mvc.perform(get("/internal/qr/"+o+"/1")).andExpect(status().isForbidden());
  mvc.perform(get("/internal/qr/"+o+"/1").header("X-Internal-Key",SECRET)).andExpect(status().isConflict());
  mvc.perform(post("/api/progreso/video").header("Authorization",a).contentType(MediaType.APPLICATION_JSON).content(qr(1))).andExpect(status().isConflict());
  mvc.perform(post("/api/progreso/qr").header("Authorization",a).contentType(MediaType.APPLICATION_JSON).content(qr(1))).andExpect(status().isNoContent());
  mvc.perform(get("/internal/qr/"+o+"/1").header("X-Internal-Key",SECRET)).andExpect(status().isNoContent());
  mvc.perform(post("/api/progreso/qr").header("Authorization",a).contentType(MediaType.APPLICATION_JSON).content("{\"pointId\":0,\"code\":\"\"}")).andExpect(status().isBadRequest());
 }
}
