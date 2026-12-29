package com.invoice.service;
import com.invoice.entity.*; import com.invoice.repository.AuditLogRepository; import org.springframework.stereotype.Service;
@Service public class AuditService {
 private final AuditLogRepository logs; public AuditService(AuditLogRepository logs){this.logs=logs;}
 public void record(Invoice invoice,User user,String action,String description){AuditLog a=new AuditLog();a.setInvoice(invoice);a.setUser(user);a.setAction(action);a.setDescription(description);logs.save(a);}
}
