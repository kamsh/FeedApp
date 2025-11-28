package com.example.feedapp.data;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import com.example.feedapp.metrics.MetricsEmitter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public abstract class NetworkBoundResource<ResultType, RequestType> {
    private final MediatorLiveData<Resource<ResultType>> result = new MediatorLiveData<>();
    private final ExecutorService executor = Executors.newFixedThreadPool(2);

    public NetworkBoundResource() {
        result.setValue(Resource.loading(null));
        
        LiveData<ResultType> dbSource = loadFromDb();
        result.addSource(dbSource, data -> {
            result.removeSource(dbSource);
            
            if (shouldFetch(data)) {
                fetchFromNetwork(dbSource);
            } else {
                result.addSource(dbSource, newData -> result.setValue(Resource.success(newData)));
            }
        });
    }

    private void fetchFromNetwork(LiveData<ResultType> dbSource) {
        result.addSource(dbSource, newData -> result.setValue(Resource.loading(newData)));
        
        executor.execute(() -> {
            try {
                RequestType apiResponse = createCall();
                saveCallResult(apiResponse);
                
                executor.execute(() -> {
                    result.removeSource(dbSource);
                    result.addSource(loadFromDb(), newData -> result.setValue(Resource.success(newData)));
                });
            } catch (Exception e) {
                MetricsEmitter.emitError("NetworkBoundResource", "NETWORK_FETCH_FAILED", e.getMessage());
                result.removeSource(dbSource);
                result.addSource(dbSource, newData -> result.setValue(Resource.error(e.getMessage(), newData)));
            }
        });
    }

    protected abstract LiveData<ResultType> loadFromDb();
    protected abstract boolean shouldFetch(ResultType data);
    protected abstract RequestType createCall();
    protected abstract void saveCallResult(RequestType item);

    public LiveData<Resource<ResultType>> asLiveData() {
        return result;
    }
}