package com.mmt.config;

import com.mmt.model.ConcurrentRequest;

public class ConcurrentRequestConfig {

    public static ConcurrentRequest request1 = new ConcurrentRequest("https://asia-east2-jsondoc.cloudfunctions.net/function-1?delay=1000", true, 3);
    public static ConcurrentRequest request2 = new ConcurrentRequest("https://asia-east2-jsondoc.cloudfunctions.net/function-1?delay=10000", false, 1);
    public static ConcurrentRequest request3 = new ConcurrentRequest("https://asia-east2-jsondoc.cloudfunctions.net/function-1?delay=2000", true, 3);
    public static ConcurrentRequest request4 = new ConcurrentRequest("https://asia-east2-jsondoc.cloudfunctions.net/function-1?delay=1000", false, 2);

    public static ConcurrentRequest[] requests = new ConcurrentRequest[]{request1, request2, request3, request4};

}
