package com.example.shopstack.shared.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.*;

@Aspect
@Component
public class LoggingAspect {
    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);
    private static final Set<String> SENSITIVE_KEYS = Set.of(
            "password","pwd","pass","token","authorization","secret","clientSecret","accessKey","secretKey"
    );
    private static final long WARN_THRESHOLD_MS = 500;

//    @Pointcut("execution(* com.example.shopstack..*(..)) && !within(com.example.shopstack.shared.aop..*)")
//    public void appMethods(){}


    @Around("appBeans() && !webFilters()")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.nanoTime();
        Signature sig = pjp.getSignature();
        Method method = ((MethodSignature) sig).getMethod();
        String cls = method.getDeclaringClass().getSimpleName();
        String m = method.getName();

        Map<String, Object> argsMap = buildArgsMap(method.getParameters(), pjp.getArgs());
        String argsStr = safeToString(argsMap);

        String user = currentUser();
        String trace = MDC.get("traceId");

        log.info("➡️ {}.{} args={} user={} trace={}", cls, m, argsStr, user, trace);

        try {
            Object result = pjp.proceed();
            long tookMs = (System.nanoTime() - start) / 1_000_000;
            String resultStr = safeToString(result);

            if (tookMs > WARN_THRESHOLD_MS) {
                log.warn("✅ {}.{} took={}ms result={} user={} trace={}", cls, m, tookMs, resultStr, user, trace);
            } else {
                log.info("✅ {}.{} took={}ms result={} user={} trace={}", cls, m, tookMs, resultStr, user, trace);
            }
            return result;
        } catch (Throwable ex) {
            long tookMs = (System.nanoTime() - start) / 1_000_000;
            log.error("❌ {}.{} failed after {}ms ex={} user={} trace={}",
                    cls, m, tookMs, ex.toString(), user, trace, ex);
            throw ex;
        }
    }

    private Map<String,Object> buildArgsMap(java.lang.reflect.Parameter[] params, Object[] values){
        Map<String,Object> map = new LinkedHashMap<>();
        for(int i=0;i<params.length;i++){
            String name = params[i].getName();
            if (name == null || name.startsWith("arg")) name = "arg" + i;
            map.put(name, mask(values[i]));
        }
        return map;
    }

    private String currentUser(){
        try{
            Authentication a = SecurityContextHolder.getContext().getAuthentication();
            return (a!=null && a.isAuthenticated()) ? String.valueOf(a.getName()) : "anonymous";
        }catch(Exception e){ return "anonymous"; }
    }

    @SuppressWarnings("unchecked")
    private Object mask(Object obj){
        if (obj == null) return null;
        if (obj instanceof Map<?,?> map){
            Map<Object,Object> copy = new LinkedHashMap<>();
            map.forEach((k,v)->{
                if (k!=null && SENSITIVE_KEYS.contains(String.valueOf(k).toLowerCase()))
                    copy.put(k, "***");
                else copy.put(k, mask(v));
            });
            return copy;
        }
        if (obj instanceof Collection<?> col){
            List<Object> list = new ArrayList<>();
            for (Object o : col) list.add(mask(o));
            return list;
        }
        String s = String.valueOf(obj);
        if (s.length() > 500) s = s.substring(0, 500)+"…";
        return s;
    }

    private String safeToString(Object o){
        try { return String.valueOf(o); }
        catch (Exception e){ return "<unprintable>"; }
    }

    // فقط لایه‌های اپلیکیشن
    @Pointcut("(" +
            "@within(org.springframework.stereotype.Service) || " +
            "@within(org.springframework.web.bind.annotation.RestController) || " +
            "@within(org.springframework.stereotype.Repository)" +
            ") && !within(com.example.shopstack.shared.aop..*)")
    public void appBeans(){}

    // همهٔ فیلترهای وب/امنیت را خارج کن
    @Pointcut("within(org.springframework.web.filter.GenericFilterBean+) || " +
            "within(org.springframework.security.web..*) || " +
            "within(org.springframework.boot.web.servlet.filter..*)")
    public void webFilters(){}



}
