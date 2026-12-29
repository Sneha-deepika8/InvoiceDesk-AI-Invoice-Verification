package com.invoice.exception;
import java.time.LocalDateTime; import java.util.*;
import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*; import org.springframework.web.multipart.MaxUploadSizeExceededException;
@RestControllerAdvice
public class GlobalExceptionHandler {
 @ExceptionHandler(ApiException.class) public ResponseEntity<Map<String,Object>> api(ApiException e){return response(e.getStatus(),e.getMessage());}
 @ExceptionHandler(MaxUploadSizeExceededException.class) public ResponseEntity<Map<String,Object>> size(Exception e){return response(HttpStatus.PAYLOAD_TOO_LARGE,"File is larger than the configured upload limit.");}
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<Map<String,Object>> validation(Exception e){return response(HttpStatus.BAD_REQUEST,"Request validation failed.");}
 @ExceptionHandler(Exception.class) public ResponseEntity<Map<String,Object>> other(Exception e){return response(HttpStatus.INTERNAL_SERVER_ERROR,"Unexpected server error: "+e.getMessage());}
 private ResponseEntity<Map<String,Object>> response(HttpStatus s,String m){Map<String,Object>b=new LinkedHashMap<>();b.put("timestamp",LocalDateTime.now());b.put("status",s.value());b.put("message",m);return ResponseEntity.status(s).body(b);}
}
