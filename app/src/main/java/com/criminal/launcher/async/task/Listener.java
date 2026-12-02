package com.criminal.launcher.async.task;

import com.criminal.launcher.async.domain.AsyncTaskResult;

public interface Listener<Result> {
    void onAsyncFinished(AsyncTaskResult<Result> data);
}
