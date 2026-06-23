1. Objective
Verify the correctness, robustness, security, performance and error handling of the Screenshotlayer Capture API endpoint:

Base URL: http://api.screenshotlayer.com/api/capture (HTTPS available with https://...).
Main required params: access_key, url.
See official docs: Screenshotlayer API documentation.
2. Scope
Positive and negative test coverage for all documented parameters: access_key, url, fullpage, width, viewport, format, secret_key, css_url, delay, ttl, force, placeholder, user_agent, accept_lang, export, scale, etc.
Error-code handling and content-type checks.
Boundary conditions (max/min values).
Security tests for secrets and keys.
Rate-limit behavior and basic performance checks.
Export (S3/FTP) behavior where applicable.
3. Test Strategy / Types
Functional tests (happy path + optional parameters)
Validation tests (invalid formats, missing params)
Boundary tests (viewport sizes, delay, ttl, css size)
Security tests (secret_key, access_key exposure)
Rate-limiting tests
Performance / load tests (basic)
Compatibility tests (different format values)
Integration tests for export (S3/FTP) — if credentials available
4. Preconditions & Test Data
Valid access_key (test account or sandbox key).
Optional: account secret keyword to generate secret_key (md5).
Test target URLs:
Simple page: http://example.com
Page with query string: http://example.com?x=1&y=2 (for URL-encoding tests)
A site requiring mobile UA to render mobile view
Sample CSS file hosted for css_url tests (small and large)
S3/FTP test bucket/credentials (for export tests) — only used if available.
5. Environment
Test machines with curl or Postman.
Network allowing outbound to api.screenshotlayer.com.
Optionally: monitoring of response time.
6. Entry / Exit Criteria
Entry: API accessible, test keys available.
Exit: All critical and high-priority test cases pass or known issues logged.
7. Test Cases (detailed)
Below are representative test cases. Each test case includes ID, objective, preconditions, steps (curl examples), expected result, and type.

Note: successful image responses return image binary (Content-Type image/png / image/jpeg / image/gif) and failures return JSON with error structure like:

{
  "success": false,
  "error": {
    "code": 104,
    "type": "invalid_access_key",
    "info": "..."
  }
}
(See docs: API Error Codes.)

Test Case Table (summary)
ID	Title	Type	Priority
TC-01	Basic capture (required params)	Functional	High
TC-02	Fullpage capture	Functional	High
TC-03	Thumbnail width	Functional	Medium
TC-04	Custom viewport	Functional	High
TC-05	Format JPG/GIF variations	Functional	Medium
TC-06	URL encoding / query string	Validation	High
TC-07	Missing access_key	Validation (negative)	High
TC-08	Invalid access_key	Validation (negative)	High
TC-09	secret_key required / invalid	Security/Negative	High
TC-10	CSS injection (valid small CSS)	Functional	Medium
TC-11	CSS too large ( >100kB )	Boundary/Negative	Medium
TC-12	Delay parameter within limit	Functional	Medium
TC-13	Delay too long (>20)	Boundary/Negative	Medium
TC-14	TTL boundaries (min/max)	Boundary	Medium
TC-15	Force refresh behavior	Functional	Low
TC-16	Placeholder default (1)	Functional	Low
TC-17	Placeholder custom image URL	Functional	Low
TC-18	Invalid viewport format	Validation	High
TC-19	Viewport too large ( >5000x5000 )	Boundary/Negative	Medium
TC-20	Invalid width type for thumbnail	Validation	Medium
TC-21	Rate limit exceeded	Non-functional	High
TC-22	Export to S3 (valid creds)	Integration	Low
TC-23	Export to FTP invalid path	Integration/Negative	Low
TC-24	Performance: response time under SLA	Performance	Medium
TC-25	Concurrency: N parallel requests	Performance	Medium
TC-26	Security: do not expose access_key in client-side logs	Security	High
Individual Test Cases (examples with curl)
TC-01 — Basic capture (required params)

Objective: Verify API returns an image when access_key and url provided.
Precondition: valid access_key.
Steps:
bash
Copy
curl -v "https://api.screenshotlayer.com/api/capture?access_key=VALID_KEY&url=http://example.com" -o result.png
Expected:
HTTP 200
Content-Type = image/png (default)
result.png opens as an image.
TC-02 — Fullpage capture

Steps:
bash
Copy
curl "https://api.screenshotlayer.com/api/capture?access_key=VALID_KEY&url=http://example.com&fullpage=1" -o fullpage.png
Expected: Full-height image of the page. Image file larger height than viewport.
TC-03 — Thumbnail width (width=350)

Steps:
bash
Copy
curl "https://api.screenshotlayer.com/api/capture?access_key=VALID_KEY&url=http://example.com&width=350" -o thumb.png
Expected: Image width = 350px (or aspect preserved).
TC-04 — Custom viewport (mobile)

Steps:
bash
Copy
curl "https://api.screenshotlayer.com/api/capture?access_key=VALID_KEY&url=http://example.com&viewport=375x667&user_agent=Mozilla/5.0%20(iPhone;%20CPU%20iPhone%20OS%208_0_2)%20..." -o mobile.png
Expected: Render resembling mobile layout.
TC-05 — Format JPG and GIF

Steps:
bash
Copy
curl "https://api.screenshotlayer.com/api/capture?access_key=VALID_KEY&url=http://example.com&format=JPG" -o out.jpg
curl "https://api.screenshotlayer.com/api/capture?access_key=VALID_KEY&url=http://example.com&format=GIF" -o out.gif
Expected: Proper Content-Type and image format.
TC-06 — URL encoding / query strings

Steps:
bash
Copy
ENCODED_URL=$(python3 -c "import urllib.parse; print(urllib.parse.quote('http://example.com?x=1&y=2', safe=''))")
curl "https://api.screenshotlayer.com/api/capture?access_key=VALID_KEY&url=${ENCODED_URL}" -o q.png
Expected: Successful capture (docs require encoding for ? and &).
TC-07 — Missing access_key

Steps:
bash
Copy
curl -i "https://api.screenshotlayer.com/api/capture?url=http://example.com"
Expected:
JSON error object: missing_access_key or invalid_access_key, HTTP 4xx; success: false.
TC-08 — Invalid access_key

Steps:
bash
Copy
curl -i "https://api.screenshotlayer.com/api/capture?access_key=INVALID&url=http://example.com"
Expected:
JSON error: invalid_access_key (see docs).
TC-09 — secret_key required / invalid secret_key

Scenario: endpoint or resource requiring secret_key.
Steps:
bash
Copy
curl -i "https://api.screenshotlayer.com/api/capture?access_key=VALID&url=http://example.com&secret_key=WRONG"
Expected:
JSON error like invalid_secret_key or secret_key_required.
TC-10 — CSS injection (valid small CSS)

Steps:
bash
Copy
curl "https://api.screenshotlayer.com/api/capture?access_key=VALID_KEY&url=http://example.com&css_url=https://hosted.example.com/small.css" -o css.png
Expected:
Visual change applied from CSS; image returns.
TC-11 — CSS too large (>100kB)

Steps: point css_url to a >100kB file.
Expected:
Error(s) css_too_large or download failure code (512 or 511).
TC-12 — Delay (e.g., 3s) to capture animations

Steps:
bash
Copy
curl "https://api.screenshotlayer.com/api/capture?access_key=VALID_KEY&url=http://example.com&delay=3" -o delayed.png
Expected: Screenshot captured after delay, contains animated/late-loaded elements.
TC-13 — Delay too long (>20)

Steps:
bash
Copy
curl -i "https://api.screenshotlayer.com/api/capture?access_key=VALID&url=http://example.com&delay=30"
Expected: Error delay_time_too_long (per docs).
TC-14 — TTL boundaries (min 300, max 2592000)

Steps:
Test TTL = 2592000 (max), TTL = 300 (min), TTL = 100 (invalid).
Expected:
Valid values accepted, invalid returns invalid_ttl or ttl_too_short.
TC-15 — Force refresh

Steps:
bash
Copy
curl "https://api.screenshotlayer.com/api/capture?access_key=VALID&url=http://example.com&force=1" -o fresh.png
Expected:
Fresh screenshot (not cached).
TC-16 — Placeholder default (placeholder=1)

Steps:
bash
Copy
curl "https://api.screenshotlayer.com/api/capture?access_key=VALID&url=http://slow.example.com&placeholder=1" -o pl.png
Expected:
Default placeholder returned immediately (image).
TC-17 — Placeholder custom image

Steps:
bash
Copy
curl "https://api.screenshotlayer.com/api/capture?access_key=VALID&url=http://slow.example.com&placeholder=https://example.com/placeholder.png" -o pl2.png
Expected:
Placeholder image returned.
TC-18 — Invalid viewport format

Steps:
bash
Copy
curl -i "https://api.screenshotlayer.com/api/capture?access_key=VALID&url=http://example.com&viewport=notavalid"
Expected:
Error invalid_viewport_size.
TC-19 — Viewport too large (>5000x5000)

Steps:
bash
Copy
curl -i "https://api.screenshotlayer.com/api/capture?access_key=VALID&url=http://example.com&viewport=6000x6000"
Expected:
Error viewport_too_large.
TC-20 — Invalid width type for thumbnail (non-integer)

Steps:
bash
Copy
curl -i "https://api.screenshotlayer.com/api/capture?access_key=VALID&url=http://example.com&width=abc"
Expected:
Error invalid_thumbnail_width.
TC-21 — Rate limit exceeded

Steps:
Fire > allowed requests/minute (depends on plan). Example: send 10 requests quickly for Free plan (2 req/min).
Expected:
Error rate_limit_reached or 106 as per docs.
TC-22 — Export to S3 (valid credentials)

Steps:
bash
Copy
curl "https://api.screenshotlayer.com/api/capture?access_key=VALID&url=http://example.com&export=s3://bucket/path&..." -o -     # or follow doc export params
Expected:
Snapshot exported successfully to S3; API returns success JSON or confirms export per docs.
TC-23 — Export to FTP invalid path

Steps:
bash
Copy
curl -i "https://api.screenshotlayer.com/api/capture?access_key=VALID&url=http://example.com&export=ftp://badpath/...."
Expected:
Error invalid_export_path or 810.
TC-24 — Performance: response time under SLA

Steps:
Measure response time for standard capture. Repeat 10 times, record percentiles.
Expected:
Average response time acceptable (define SLA per your product: e.g., < 2s).
TC-25 — Concurrency: N parallel requests

Steps:
Run 10 parallel requests and verify service returns images and rate limits.
Expected:
Either images returned or proper rate-limit errors without server crashes.
TC-26 — Security: Do not expose keys in client logs

Steps:
Verify that client-side (frontend) code does not embed access_key in public pages. If used in public contexts advise secret_key encryption.
Expected:
Keys should remain server-side; if public embedding is necessary, use URL encryption per docs.
8. Expected Error Codes (examples from docs)
missing_access_key (101)
invalid_access_key (101/104)
invalid_url (210)
invalid_viewport_size (410)
viewport_too_large (411)
invalid_thumbnail_width (420)
invalid_css_url (510), css_download_failed (511), css_too_large (512)
invalid_delay_time (610), delay_time_too_long (611)
ttl related errors (620–622)
invalid_export_path (810)
invalid_output_format (820)
rate_limit_reached (106/ or 999 depending)
See docs for full list: API Error Codes
9. Automation Suggestions
Automate the functional test cases with a test framework (Postman collections, Newman, or pytest with requests).
Use parametrized tests for format, viewport, width, delay, ttl.
For performance tests use locust or JMeter with caution to avoid exceeding account rate limits.
Example Postman / curl snippet that can be easily automated:

bash
Copy
curl -s -w "%{http_code}" -o result.png "https://api.screenshotlayer.com/api/capture?access_key=${KEY}&url=${URL}&viewport=1440x900"
10. Reporting / Logging
Log request URL (without revealing access_key in shared logs).
Save returned headers (Content-Type, Content-Length), response times, and samples of returned images.
For error responses save the returned JSON for triage.
11. Risks & Notes
Do not publish access_key or secret_key in public repos or client-side code.
Be mindful of plan rate limits — automated tests must throttle to avoid being blocked.
Some target pages may block headless browsers or remote rendering — include fallback tests for blocked content.
If you want, I can:

Save this exact content into a file named screenshotlayer_api_test_plan.md for you (I can create and provide the file here), or
Convert the test cases into a Postman collection / CSV / Excel test-case sheet (I can prepare each if you confirm which format you prefer).