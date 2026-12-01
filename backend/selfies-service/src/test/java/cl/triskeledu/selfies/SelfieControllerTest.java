package cl.triskeledu.selfies;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import java.io.ByteArrayOutputStream;
import java.util.HexFormat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"eureka.client.enabled=false","spring.cloud.discovery.enabled=false","spring.datasource.url=jdbc:h2:mem:selfie_test;DB_CLOSE_DELAY=-1","app.internal.secret=local-test-secret-not-for-production-0123456789"})
@AutoConfigureMockMvc class SelfieControllerTest {
 @Autowired MockMvc mvc; @Autowired ObjectMapper json; @MockitoBean ProgressClient progress;
 private String auth(){byte[] b=new byte[32];new java.security.SecureRandom().nextBytes(b);return "Bearer "+HexFormat.of().formatHex(b);}
 // Fixture sintética de QR, sin rostro real: el servidor verifica QR y formato; ML Kit comprueba rostro en Android.
 private MockMultipartFile photo(long point)throws Exception{
  var matrix=new MultiFormatWriter().encode("{\"type\":\"aprendo_ia_qr\",\"version\":1,\"pointId\":"+point+",\"code\":\"demo-santiago-ia-0"+point+"\"}",BarcodeFormat.QR_CODE,600,600);
  var out=new ByteArrayOutputStream();MatrixToImageWriter.writeToStream(matrix,"PNG",out);
  return new MockMultipartFile("photo","../../unsafe.png","image/png",out.toByteArray());
 }
 private String upload(String auth,long point,MockMultipartFile photo)throws Exception{
  var result=mvc.perform(multipart("/api/selfies").file(photo).param("pointId",Long.toString(point)).header("Authorization",auth)).andExpect(status().isOk()).andExpect(jsonPath("$.awarded").value(true)).andReturn();
  return json.readTree(result.getResponse().getContentAsString()).path("id").asText();
 }
 @Test void uploadReadIsolationAndDeletion()throws Exception{
  String a=auth(),id=upload(a,1,photo(1));
  org.junit.jupiter.api.Assertions.assertEquals(id,upload(a,1,photo(1)));
  verify(progress,times(1)).award(anyString(),eq(1L),eq(id));
  mvc.perform(get("/api/selfies").header("Authorization",a)).andExpect(jsonPath("$.length()").value(1));
  mvc.perform(get("/api/selfies/"+id+"/foto").header("Authorization",a)).andExpect(status().isOk()).andExpect(content().contentType("image/jpeg"));
  mvc.perform(get("/api/selfies/"+id+"/foto").header("Authorization",auth())).andExpect(status().isNotFound());
  mvc.perform(get("/api/selfies/"+id+"/foto")).andExpect(status().isUnauthorized());
  mvc.perform(delete("/api/selfies/"+id).header("Authorization",a)).andExpect(status().isNoContent());
  mvc.perform(get("/api/selfies/"+id+"/foto").header("Authorization",a)).andExpect(status().isNotFound());
  mvc.perform(multipart("/api/selfies").file(photo(1)).param("pointId","1").header("Authorization",a)).andExpect(status().isGone());
 }
 @Test void rejectsInvalidAndWrongQr()throws Exception{
  String a=auth();var invalid=new MockMultipartFile("photo","fake.jpg","image/jpeg",new byte[]{1,2,3});
  mvc.perform(multipart("/api/selfies").file(invalid).param("pointId","1").header("Authorization",a)).andExpect(status().isUnsupportedMediaType());
  mvc.perform(multipart("/api/selfies").file(photo(2)).param("pointId","1").header("Authorization",a)).andExpect(status().isUnprocessableEntity());
  mvc.perform(multipart("/api/selfies").file(photo(6)).param("pointId","6").header("Authorization",a)).andExpect(status().isUnprocessableEntity());
  mvc.perform(multipart("/api/selfies").file(photo(1)).param("pointId","1")).andExpect(status().isUnauthorized());
  verify(progress,never()).award(anyString(),anyLong(),anyString());
 }
 @Test void retryAfterProgressFailure()throws Exception{
  String a=auth();doThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE)).doNothing().when(progress).award(anyString(),eq(2L),anyString());
  mvc.perform(multipart("/api/selfies").file(photo(2)).param("pointId","2").header("Authorization",a)).andExpect(status().isServiceUnavailable());
  mvc.perform(get("/api/selfies").header("Authorization",a)).andExpect(jsonPath("$[0].awarded").value(false));
  String id=upload(a,2,photo(2));verify(progress,times(2)).award(anyString(),eq(2L),eq(id));
  mvc.perform(get("/api/selfies").header("Authorization",a)).andExpect(jsonPath("$.length()").value(1));
 }

 @Test void metadataAndInvalidRequest() throws Exception {
  String a=auth(),id=upload(a,1,photo(1));
  mvc.perform(get("/api/selfies/"+id).header("Authorization",a)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
  mvc.perform(get("/api/selfies/"+id).header("Authorization",auth())).andExpect(status().isNotFound());
  mvc.perform(delete("/api/selfies/"+id).header("Authorization",auth())).andExpect(status().isNotFound());
  mvc.perform(multipart("/api/selfies").file(photo(1)).param("pointId","0").header("Authorization",a)).andExpect(status().isBadRequest());
  mvc.perform(multipart("/api/selfies").file(new MockMultipartFile("photo", "empty.png", "image/png", new byte[0])).param("pointId","1").header("Authorization",a)).andExpect(status().isBadRequest());
  mvc.perform(get("/api/salud")).andExpect(status().isOk());
 }
}
