package cl.triskeledu.selfies;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.*;
import javax.imageio.stream.ImageInputStream;
import com.fasterxml.jackson.databind.*;
import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Component public class PhotoValidator {
 private final Catalog catalog; private final ObjectMapper json;
 public PhotoValidator(Catalog catalog,ObjectMapper json){this.catalog=catalog;this.json=json;}
 public record Image(String mime,byte[] bytes) {}
 public Image verify(long point,byte[] bytes){
  if(bytes.length==0||bytes.length>8*1024*1024)throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE);
  try(ImageInputStream stream=ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))){
   var readers=ImageIO.getImageReaders(stream); if(!readers.hasNext())throw new IOException();
   var reader=readers.next(); BufferedImage image;String format;
   try{reader.setInput(stream);format=reader.getFormatName().toLowerCase(Locale.ROOT);if(!Set.of("jpeg","jpg","png").contains(format))throw new IOException();
    int w=reader.getWidth(0),h=reader.getHeight(0);if(w<1||h<1||w>4096||h>4096||(long)w*h>16_777_216L)throw new IOException();image=reader.read(0);
   }finally{reader.dispose();}
   boolean matched=false; BufferedImage oriented=image;
   for(int rotation=0;rotation<4&&!matched;rotation++){
    matched=matches(oriented,point)||matches(mirror(oriented),point);
    if(!matched)oriented=rotate(oriented);
   }
   if(!matched)throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"QR de la foto no coincide");
   // Reencode to remove EXIF/location and original filename; save only verified image.
   ByteArrayOutputStream out=new ByteArrayOutputStream();BufferedImage rgb=new BufferedImage(image.getWidth(),image.getHeight(),BufferedImage.TYPE_INT_RGB);Graphics2D g=rgb.createGraphics();g.drawImage(image,0,0,null);g.dispose();ImageIO.write(rgb,"jpeg",out);
   if(out.size()>8*1024*1024)throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE);
   return new Image("image/jpeg",out.toByteArray());
  }catch(IOException|IllegalArgumentException ex){throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,"Imagen JPEG/PNG inválida");}
 }
 private boolean matches(BufferedImage image,long point){
  try{var result=new MultiFormatReader().decode(new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image))),Map.of(DecodeHintType.TRY_HARDER,true,DecodeHintType.POSSIBLE_FORMATS,java.util.List.of(BarcodeFormat.QR_CODE)));
   JsonNode qr=json.readTree(result.getText());if(!"aprendo_ia_qr".equals(qr.path("type").asText())||qr.path("version").asInt()!=1||qr.path("pointId").asLong()!=point)return false;
   catalog.check(point,qr.path("code").asText(),true);return true;
  }catch(Exception e){return false;}
 }
 private BufferedImage mirror(BufferedImage i){BufferedImage o=new BufferedImage(i.getWidth(),i.getHeight(),BufferedImage.TYPE_INT_RGB);Graphics2D g=o.createGraphics();g.drawImage(i,i.getWidth(),0,-i.getWidth(),i.getHeight(),null);g.dispose();return o;}
 private BufferedImage rotate(BufferedImage i){BufferedImage o=new BufferedImage(i.getHeight(),i.getWidth(),BufferedImage.TYPE_INT_RGB);Graphics2D g=o.createGraphics();g.translate(i.getHeight(),0);g.rotate(Math.PI/2);g.drawImage(i,0,0,null);g.dispose();return o;}
}
