/**
 * MedCart Centralized Fetch Wrapper
 * Automatically attaches JWT Bearer header, parses JSON/ApiResponse errors, and normalizes HTTP failures.
 */
(function (window) {
    "use strict";

    function getToken() {
        return localStorage.getItem(window.MC_CONFIG.STORAGE_KEYS.TOKEN);
    }

    async function request(url, options) {
        var opts = Object.assign({ method: "GET", headers: {} }, options || {});
        var headers = Object.assign({}, opts.headers);

        if (opts.body !== undefined && opts.body !== null && !(opts.body instanceof FormData)) {
            if (!headers["Content-Type"]) {
                headers["Content-Type"] = "application/json";
            }
            if (typeof opts.body !== "string") {
                opts.body = JSON.stringify(opts.body);
            }
        }

        if (!opts.skipAuth) {
            var token = getToken();
            if (token) {
                headers["Authorization"] = "Bearer " + token;
            }
        }

        var response;
        try {
            response = await fetch(url, {
                method: opts.method,
                headers: headers,
                body: opts.body
            });
        } catch (networkErr) {
            var err = new Error("Unable to reach API Gateway (" + window.MC_URLS.GATEWAY_BASE + "). Make sure api-gateway (:8080) is running.");
            err.status = 0;
            err.cause = networkErr;
            throw err;
        }

        if (response.status === 204) {
            return null;
        }

        var text = await response.text();
        var data = null;
        if (text) {
            try {
                data = JSON.parse(text);
            } catch (_) {
                data = { message: text };
            }
        }

        if (!response.ok) {
            var message = (data && (data.message || data.error)) || ("Request failed with HTTP " + response.status);
            var httpErr = new Error(message);
            httpErr.status = response.status;
            httpErr.payload = data;
            throw httpErr;
        }

        return data;
    }

    window.MC_API = {
        request: request,
        get: function (url, opts) { return request(url, Object.assign({}, opts, { method: "GET" })); },
        post: function (url, body, opts) { return request(url, Object.assign({}, opts, { method: "POST", body: body })); },
        put: function (url, body, opts) { return request(url, Object.assign({}, opts, { method: "PUT", body: body })); },
        del: function (url, opts) { return request(url, Object.assign({}, opts, { method: "DELETE" })); }
    };
})(window);
