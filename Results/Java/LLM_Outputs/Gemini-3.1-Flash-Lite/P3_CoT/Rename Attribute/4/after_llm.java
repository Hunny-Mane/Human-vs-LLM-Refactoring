package org.elasticsearch.cluster.metadata;

import org.elasticsearch.action.ActionListener;
import org.elasticsearch.action.datastreams.ModifyDataStreamsAction;
import org.elasticsearch.action.support.master.AcknowledgedResponse;
import org.elasticsearch.cluster.AckedBatchedClusterStateUpdateTask;
import org.elasticsearch.cluster.AckedClusterStateUpdateTask;
import org.elasticsearch.cluster.ClusterState;
import org.elasticsearch.cluster.ClusterStateAckListener;
import org.elasticsearch.cluster.ClusterStateTaskExecutor;
import org.elasticsearch.cluster.ClusterStateUpdateTask;
import org.elasticsearch.cluster.SimpleBatchedAckListenerTaskExecutor;
import org.elasticsearch.cluster.service.ClusterService;
import org.elasticsearch.cluster.service.MasterServiceTaskQueue;
import org.elasticsearch.common.Priority;
import org.elasticsearch.common.settings.Settings;
import org.elasticsearch.core.Nullable;
import org.elasticsearch.core.SuppressForbidden;
import org.elasticsearch.core.TimeValue;
import org.elasticsearch.core.Tuple;
import org.elasticsearch.index.Index;
import org.elasticsearch.index.mapper.MapperService;
import org.elasticsearch.indices.IndicesService;

import java.io.IOException;
import java.util.List;
import java.util.function.Function;

/**
 * Handles data stream modification requests.
 */
public class MetadataDataStreamsService {

    private final ClusterService clusterService;
    private final IndicesService indicesService;
    private final MasterServiceTaskQueue<UpdateLifecycleTask> taskQueue;
    private final MasterServiceTaskQueue<SetRolloverOnWriteTask> setRolloverOnWriteTaskQueue;

    public MetadataDataStreamsService(ClusterService clusterService, IndicesService indicesService) {
        this.clusterService = clusterService;
        this.indicesService = indicesService;
        ClusterStateTaskExecutor<UpdateLifecycleTask> updateLifecycleExecutor = new SimpleBatchedAckListenerTaskExecutor<>() {

            @Override
            public Tuple<ClusterState, ClusterStateAckListener> executeTask(
                    UpdateLifecycleTask modifyLifecycleTask,
                    ClusterState clusterState
            ) {
                return new Tuple<>(
                        updateDataLifecycle(clusterState, modifyLifecycleTask.getDataStreamNames(), modifyLifecycleTask.getLifecycle()),
                        modifyLifecycleTask
                );
            }
        };
        this.taskQueue = clusterService.createTaskQueue("modify-lifecycle", Priority.HIGH, updateLifecycleExecutor);
        ClusterStateTaskExecutor<SetRolloverOnWriteTask> rolloverOnWriteExecutor = new SimpleBatchedAckListenerTaskExecutor<>() {

            @Override
            public Tuple<ClusterState, ClusterStateAckListener> executeTask(
                    SetRolloverOnWriteTask setRolloverOnWriteTask,
                    ClusterState clusterState
            ) {
                return new Tuple<>(
                        setRolloverOnWrite(clusterState, setRolloverOnWriteTask.getDataStreamName(), setRolloverOnWriteTask.isRolloverOnWrite()),
                        setRolloverOnWriteTask
                );
            }
        };
        this.setRolloverOnWriteTaskQueue = clusterService.createTaskQueue(
                "data-stream-rollover-on-write",
                Priority.NORMAL,
                rolloverOnWriteExecutor
        );
    }

    public void modifyDataStream(final ModifyDataStreamsAction.Request request, final ActionListener<AcknowledgedResponse> listener) {
        if (request.getActions().size() == 0) {
            listener.onResponse(AcknowledgedResponse.TRUE);
        } else {
            submitUnbatchedTask("update-backing-indices", new AckedClusterStateUpdateTask(Priority.URGENT, request, listener) {
                @Override
                public ClusterState execute(ClusterState currentState) {
                    return modifyDataStream(currentState, request.getActions(), indexMetadata -> {
                        try {
                            return indicesService.createIndexMapperServiceForValidation(indexMetadata);
                        } catch (IOException e) {
                            throw new IllegalStateException(e);
                        }
                    });
                }
            });
        }
    }

    public void setLifecycle(
            final List<String> dataStreamNames,
            DataStreamLifecycle lifecycle,
            TimeValue ackTimeout,
            TimeValue masterTimeout,
            final ActionListener<AcknowledgedResponse> listener
    ) {
        taskQueue.submitTask(
                "set-lifecycle",
                new UpdateLifecycleTask(dataStreamNames, lifecycle, ackTimeout, listener),
                masterTimeout
        );
    }

    public void removeLifecycle(
            List<String> dataStreamNames,
            TimeValue ackTimeout,
            TimeValue masterTimeout,
            ActionListener<AcknowledgedResponse> listener
    ) {
        taskQueue.submitTask(
                "delete-lifecycle",
                new UpdateLifecycleTask(dataStreamNames, null, ackTimeout, listener),
                masterTimeout
        );
    }

    @SuppressForbidden(reason = "legacy usage of unbatched task")
    private void submitUnbatchedTask(@SuppressWarnings("SameParameterValue") String source, ClusterStateUpdateTask task) {
        clusterService.submitUnbatchedStateUpdateTask(source, task);
    }

    public void setRolloverOnWrite(
            String dataStreamName,
            boolean rolloverOnWrite,
            TimeValue ackTimeout,
            TimeValue masterTimeout,
            ActionListener<AcknowledgedResponse> listener
    ) {
        setRolloverOnWriteTaskQueue.submitTask(
                "set-rollover-on-write",
                new SetRolloverOnWriteTask(dataStreamName, rolloverOnWrite, ackTimeout, listener),
                masterTimeout
        );
    }

    static ClusterState modifyDataStream(
            ClusterState currentState,
            Iterable<DataStreamAction> actions,
            Function<IndexMetadata, MapperService> mapperSupplier
    ) {
        Metadata updatedMetadata = currentState.metadata();

        for (var action : actions) {
            Metadata.Builder builder = Metadata.builder(updatedMetadata);
            if (action.getType() == DataStreamAction.Type.ADD_BACKING_INDEX) {
                addBackingIndex(updatedMetadata, builder, mapperSupplier, action.getDataStream(), action.getIndex());
            } else if (action.getType() == DataStreamAction.Type.REMOVE_BACKING_INDEX) {
                removeBackingIndex(updatedMetadata, builder, action.getDataStream(), action.getIndex());
            } else {
                throw new IllegalStateException("unsupported data stream action type [" + action.getClass().getName() + "]");
            }
            updatedMetadata = builder.build();
        }

        return ClusterState.builder(currentState).metadata(updatedMetadata).build();
    }

    static ClusterState updateDataLifecycle(
            ClusterState currentState,
            List<String> dataStreamNames,
            @Nullable DataStreamLifecycle lifecycle
    ) {
        Metadata metadata = currentState.metadata();
        Metadata.Builder builder = Metadata.builder(metadata);
        for (var dataStreamName : dataStreamNames) {
            var dataStream = validateDataStream(metadata, dataStreamName);
            builder.put(
                    new DataStream(
                            dataStream.getName(),
                            dataStream.getIndices(),
                            dataStream.getGeneration(),
                            dataStream.getMetadata(),
                            dataStream.isHidden(),
                            dataStream.isReplicated(),
                            dataStream.isSystem(),
                            dataStream.isAllowCustomRouting(),
                            dataStream.getIndexMode(),
                            lifecycle,
                            dataStream.isFailureStore(),
                            dataStream.getFailureIndices()
                    )
            );
        }
        return ClusterState.builder(currentState).metadata(builder.build()).build();
    }

    public static ClusterState setRolloverOnWrite(ClusterState currentState, String dataStreamName, boolean rolloverOnWrite) {
        Metadata metadata = currentState.metadata();
        var dataStream = validateDataStream(metadata, dataStreamName);
        if (dataStream.rolloverOnWrite() == rolloverOnWrite) {
            return currentState;
        }
        Metadata.Builder builder = Metadata.builder(metadata);
        builder.put(
                new DataStream(
                        dataStream.getName(),
                        dataStream.getIndices(),
                        dataStream.getGeneration(),
                        dataStream.getMetadata(),
                        dataStream.isHidden(),
                        dataStream.isReplicated(),
                        dataStream.isSystem(),
                        dataStream.isAllowCustomRouting(),
                        dataStream.getIndexMode(),
                        dataStream.getLifecycle(),
                        dataStream.isFailureStore(),
                        dataStream.getFailureIndices(),
                        rolloverOnWrite
                )
        );
        return ClusterState.builder(currentState).metadata(builder.build()).build();
    }

    private static void addBackingIndex(
            Metadata metadata,
            Metadata.Builder builder,
            Function<IndexMetadata, MapperService> mapperSupplier,
            String dataStreamName,
            String indexName
    ) {
        var dataStream = validateDataStream(metadata, dataStreamName);
        var index = validateIndex(metadata, indexName);

        try {
            MetadataMigrateToDataStreamService.prepareBackingIndex(
                    builder,
                    metadata.index(index.getWriteIndex()),
                    dataStreamName,
                    mapperSupplier,
                    false
            );
        } catch (IOException e) {
            throw new IllegalArgumentException("unable to prepare backing index", e);
        }

        builder.put(dataStream.addBackingIndex(metadata, index.getWriteIndex()));
    }

    private static void removeBackingIndex(Metadata metadata, Metadata.Builder builder, String dataStreamName, String indexName) {
        boolean indexNotRemoved = true;
        DataStream dataStream = validateDataStream(metadata, dataStreamName);
        for (Index backingIndex : dataStream.getIndices()) {
            if (backingIndex.getName().equals(indexName)) {
                builder.put(dataStream.removeBackingIndex(backingIndex));
                indexNotRemoved = false;
                break;
            }
        }

        if (indexNotRemoved) {
            throw new IllegalArgumentException("index [" + indexName + "] not found");
        }

        var indexMetadata = builder.get(indexName);
        if (indexMetadata != null) {
            builder.put(
                    IndexMetadata.builder(indexMetadata)
                            .settings(Settings.builder().put(indexMetadata.getSettings()).put("index.hidden", "false").build())
                            .settingsVersion(indexMetadata.getSettingsVersion() + 1)
            );
        }
    }

    private static DataStream validateDataStream(Metadata metadata, String dataStreamName) {
        IndexAbstraction dataStream = metadata.getIndicesLookup().get(dataStreamName);
        if (dataStream == null || dataStream.getType() != IndexAbstraction.Type.DATA_STREAM) {
            throw new IllegalArgumentException("data stream [" + dataStreamName + "] not found");
        }
        return (DataStream) dataStream;
    }

    private static IndexAbstraction validateIndex(Metadata metadata, String indexName) {
        IndexAbstraction index = metadata.getIndicesLookup().get(indexName);
        if (index == null || index.getType() != IndexAbstraction.Type.CONCRETE_INDEX) {
            throw new IllegalArgumentException("index [" + indexName + "] not found");
        }
        return index;
    }

    static class UpdateLifecycleTask extends AckedBatchedClusterStateUpdateTask {

        private final List<String> dataStreamNames;
        private final DataStreamLifecycle lifecycle;

        UpdateLifecycleTask(
                List<String> dataStreamNames,
                @Nullable DataStreamLifecycle lifecycle,
                TimeValue ackTimeout,
                ActionListener<AcknowledgedResponse> listener
        ) {
            super(ackTimeout, listener);
            this.dataStreamNames = dataStreamNames;
            this.lifecycle = lifecycle;
        }

        public List<String> getDataStreamNames() {
            return dataStreamNames;
        }

        public DataStreamLifecycle getLifecycle() {
            return lifecycle;
        }
    }

    static class SetRolloverOnWriteTask extends AckedBatchedClusterStateUpdateTask {

        private final String dataStreamName;
        private final boolean rolloverOnWrite;

        SetRolloverOnWriteTask(
                String dataStreamName,
                boolean rolloverOnWrite,
                TimeValue ackTimeout,
                ActionListener<AcknowledgedResponse> listener
        ) {
            super(ackTimeout, listener);
            this.dataStreamName = dataStreamName;
            this.rolloverOnWrite = rolloverOnWrite;
        }

        public String getDataStreamName() {
            return dataStreamName;
        }

        public boolean isRolloverOnWrite() {
            return rolloverOnWrite;
        }
    }
}