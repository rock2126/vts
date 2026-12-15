# Test guidance

Use the root `pytest.ini` and existing markers. Keep unit tests independent of services. Use integration tests only with the required Docker environment, fuzz tests for bounded input and property coverage, and stress tests separately. Reuse fixtures and assertion helpers. Run the smallest relevant pytest or Node test command and report skipped environment-dependent checks.
