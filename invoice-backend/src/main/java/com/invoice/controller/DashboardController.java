package com.invoice.controller;
import com.invoice.service.InvoiceService;import java.util.Map;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/dashboard") @CrossOrigin(origins="http://localhost:5173")
public class DashboardController {private final InvoiceService service;public DashboardController(InvoiceService s){service=s;}@GetMapping("/stats") public Map<String,Long> stats(){return service.stats();}}
