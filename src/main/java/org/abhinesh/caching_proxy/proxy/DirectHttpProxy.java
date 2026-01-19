package org.abhinesh.caching_proxy.proxy;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class DirectHttpProxy implements HttpProxy{

    private final HttpClient httpClient;

    public DirectHttpProxy() {
        this.httpClient = HttpClient.newHttpClient();
    }


    @Override
    public HttpResponse<byte[]> get(String url) throws IOException, InterruptedException {
        return httpClient.send(
                HttpRequest.newBuilder(URI.create(url)).build(),
                HttpResponse.BodyHandlers.ofByteArray()
        );
    }
}
