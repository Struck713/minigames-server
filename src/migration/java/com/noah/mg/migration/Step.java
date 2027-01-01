package com.noah.mg.migration;

/** What one import step produced, with the report entries it made along the way. */
record Step<T>(T value, ImportReport report) { }
