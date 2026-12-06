/*
 * Copyright (c) 2010-2025 Contributors to the openHAB project
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 */
package org.openhab.binding.ukrainesvitlo.internal.net;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.eclipse.jdt.annotation.NonNullByDefault;

/**
 * Sends HTTP requests for outage schedule providers.
 *
 * @author stand - Initial contribution
 */
@NonNullByDefault
public class HttpHelper {

    private final HttpClient http;

    public HttpHelper(HttpClient http) {
        this.http = http;
    }

    public String getText(String url, int timeoutMs) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).build();
        return send(request, timeoutMs);
    }

    public String postForm(String url, Map<String, String> form, int timeoutMs)
            throws IOException, InterruptedException {
        StringJoiner body = new StringJoiner("&");
        for (var field : form.entrySet()) {
            body.add(URLEncoder.encode(field.getKey(), StandardCharsets.UTF_8) + "="
                    + URLEncoder.encode(field.getValue(), StandardCharsets.UTF_8));
        }

        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(BodyPublishers.ofString(body.toString())).build();
        return send(request, timeoutMs);
    }

    private String send(HttpRequest request, int timeoutMs) throws IOException, InterruptedException {
        // Wait for the entire response body within the configured request timeout.
        var pending = http.sendAsync(request, BodyHandlers.ofString());
        HttpResponse<String> response;
        try {
            response = pending.get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            pending.cancel(true);
            throw new HttpTimeoutException("HTTP request timed out for " + request.uri());
        } catch (InterruptedException e) {
            pending.cancel(true);
            throw e;
        } catch (ExecutionException e) {
            if (e.getCause() instanceof IOException cause) {
                throw cause;
            }
            throw new IOException(e.getCause());
        }
        int code = response.statusCode();
        if (code < 200 || code >= 300) {
            throw new IOException("HTTP " + code + " for " + request.uri());
        }
        return Objects.requireNonNull(response.body());
    }
}
