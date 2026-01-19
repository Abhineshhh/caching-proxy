package org.abhinesh.caching_proxy.proxy.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.abhinesh.caching_proxy.proxy.HttpProxy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.http.HttpResponse;

@RestController
public class HttpProxyController {

    private final HttpProxy httpProxy;

    @Value("${proxy.upstream.server.host}")
    private String upstreamServerHost;

    public HttpProxyController(HttpProxy httpProxy) {
        this.httpProxy = httpProxy;
    }

    // Accept all the paths
    @GetMapping("**")
    public void get(HttpServletRequest req, HttpServletResponse res) throws IOException, InterruptedException {
        String requestURI = req.getRequestURI();
        HttpResponse<byte[]> httpResponse = this.httpProxy.get(upstreamServerHost + requestURI);
        copy(httpResponse,res);
    }

    private void copy(HttpResponse<byte []> res, HttpServletResponse servletRes) throws IOException {
        servletRes.setStatus(res.statusCode());
        res.headers().map().forEach((key , values) -> {
            values.forEach(value -> {
                servletRes.addHeader(key,value);
            });
        });
        servletRes.getOutputStream().write(res.body());
    }

    @PostMapping("/clear")
    public void clear(){
        httpProxy.clear();
    }
}
