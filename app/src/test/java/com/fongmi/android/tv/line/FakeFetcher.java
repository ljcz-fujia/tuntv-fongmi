package com.fongmi.android.tv.line;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class FakeFetcher implements LineFetcher {

    private final Map<String, FetchResult> responses = new HashMap<>();
    private final List<String> requests = new ArrayList<>();

    FakeFetcher on(String url, FetchResult result) {
        responses.put(url, result);
        return this;
    }

    List<String> requests() {
        return requests;
    }

    @Override
    public FetchResult fetch(ProbeRequest request) {
        requests.add(request.url());
        FetchResult result = responses.get(request.url());
        return result == null ? FetchResult.failed(0, 0, 404, "HTTP 404") : result;
    }
}
