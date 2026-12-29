package com.mendly.repair_service.security;

import com.mendly.repair_service.repository.RepairRequestRepository;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import java.util.Map;

@Component
public class OwnershipInterceptor implements HandlerInterceptor {
    private final RepairRequestRepository repository;

    public OwnershipInterceptor(RepairRequestRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (allowed(request)) return true;
        response.setStatus(403);
        return false;
    }

    private boolean allowed(HttpServletRequest request) {
        String route = String.valueOf(request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE));
        Map<?, ?> vars = (Map<?, ?>) request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        String uid = String.valueOf(request.getAttribute("uid"));
        boolean technician = "TECHNICIAN".equals(request.getAttribute("role"));
        String method = request.getMethod();

        if (route.equals("/api/repairs")) return !technician && method.equals("POST");
        if (route.equals("/api/repairs/unassigned")) return technician;
        if (route.contains("/customer/")) return !technician && uid.equals(vars.get("customerId"));
        if (route.contains("/technician/")) return technician && uid.equals(vars.get("technicianId"));

        Object id = vars == null ? null
                : vars.containsKey("id") ? vars.get("id")
                : vars.containsKey("requestId") ? vars.get("requestId") : vars.get("repairRequestId");
        if (id == null) return false;
        var repair = repository.findById(Long.valueOf(id.toString())).orElse(null);
        if (repair == null) return false;
        if (route.contains("/assign/"))
            return technician && uid.equals(vars.get("technicianId")) && repair.getTechnicianId() == null;
        if (route.endsWith("/approve") || route.endsWith("/reject"))
            return !technician && uid.equals(String.valueOf(repair.getCustomerId()));
        if (method.equals("POST") || method.equals("PATCH"))
            return technician && uid.equals(String.valueOf(repair.getTechnicianId()));
        return uid.equals(String.valueOf(technician ? repair.getTechnicianId() : repair.getCustomerId()));
    }
}
