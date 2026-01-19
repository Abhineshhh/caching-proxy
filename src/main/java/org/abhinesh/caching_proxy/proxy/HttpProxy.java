package org.abhinesh.caching_proxy.proxy;

import java.io.IOException;
import java.net.http.HttpResponse;

public interface HttpProxy {
    HttpResponse<byte[]> get(String url) throws IOException, InterruptedException;

    default void clear() {}
}
