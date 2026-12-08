package org.apache.flink.runtime.metrics.groups;

import org.apache.flink.annotation.Internal;
import org.apache.flink.annotation.VisibleForTesting;
import org.apache.flink.metrics.Counter;
import org.apache.flink.metrics.Gauge;
import org.apache.flink.metrics.MetricGroup;
import org.apache.flink.metrics.groups.OperatorIOMetricGroup;
import org.apache.flink.metrics.groups.OperatorMetricGroup;
import org.apache.flink.metrics.groups.SinkWriterMetricGroup;
import org.apache.flink.runtime.metrics.MetricNames;

/** Special {@link org.apache.flink.metrics.MetricGroup} representing an Operator. */
@Internal
public class InternalSinkWriterMetricGroup extends ProxyMetricGroup<MetricGroup>
        implements SinkWriterMetricGroup {

    private final SinkWriterCounters counters;
    private final OperatorIOMetricGroup operatorIOMetricGroup;

    @VisibleForTesting
    InternalSinkWriterMetricGroup(
            MetricGroup parentMetricGroup, OperatorIOMetricGroup operatorIOMetricGroup) {
        super(parentMetricGroup);
        this.counters = new SinkWriterCounters(parentMetricGroup, operatorIOMetricGroup);
        this.operatorIOMetricGroup = operatorIOMetricGroup;
    }

    public static InternalSinkWriterMetricGroup wrap(OperatorMetricGroup operatorMetricGroup) {
        return new InternalSinkWriterMetricGroup(
                operatorMetricGroup, operatorMetricGroup.getIOMetricGroup());
    }
    
    @VisibleForTesting
    public static InternalSinkWriterMetricGroup mockWriterMetricGroup(MetricGroup metricGroup) {
        return new InternalSinkWriterMetricGroup(
                metricGroup, UnregisteredMetricsGroup.createOperatorIOMetricGroup());
    }

    @VisibleForTesting
    public static InternalSinkWriterMetricGroup mockWriterMetricGroup(
            MetricGroup metricGroup, OperatorIOMetricGroup operatorIOMetricGroup) {
        return new InternalSinkWriterMetricGroup(metricGroup, operatorIOMetricGroup);
    }

    @Override
    public OperatorIOMetricGroup getIOMetricGroup() {
        return operatorIOMetricGroup;
    }

    @Override
    public Counter getNumRecordsOutErrorsCounter() {
        return counters.getNumRecordsOutErrors();
    }

    @Override
    public Counter getNumRecordsSendErrorsCounter() {
        return counters.getNumRecordsSendErrors();
    }

    @Override
    public Counter getNumRecordsSendCounter() {
        return counters.getNumRecordsWritten();
    }

    @Override
    public Counter getNumBytesSendCounter() {
        return counters.getNumBytesWritten();
    }

    @Override
    public void setCurrentSendTimeGauge(Gauge<Long> currentSendTimeGauge) {
        parentMetricGroup.gauge(MetricNames.CURRENT_SEND_TIME, currentSendTimeGauge);
    }

    /** Helper class to manage Sink Writer counters. */
    private static class SinkWriterCounters {
        private final Counter numRecordsOutErrors;
        private final Counter numRecordsSendErrors;
        private final Counter numRecordsWritten;
        private final Counter numBytesWritten;

        SinkWriterCounters(MetricGroup parentMetricGroup, OperatorIOMetricGroup operatorIOMetricGroup) {
            this.numRecordsOutErrors = parentMetricGroup.counter(MetricNames.NUM_RECORDS_OUT_ERRORS);
            this.numRecordsSendErrors =
                    parentMetricGroup.counter(MetricNames.NUM_RECORDS_SEND_ERRORS, numRecordsOutErrors);
            this.numRecordsWritten =
                    parentMetricGroup.counter(
                            MetricNames.NUM_RECORDS_SEND,
                            operatorIOMetricGroup.getNumRecordsOutCounter());
            this.numBytesWritten =
                    parentMetricGroup.counter(
                            MetricNames.NUM_BYTES_SEND, operatorIOMetricGroup.getNumBytesOutCounter());
        }

        public Counter getNumRecordsOutErrors() { return numRecordsOutErrors; }
        public Counter getNumRecordsSendErrors() { return numRecordsSendErrors; }
        public Counter getNumRecordsWritten() { return numRecordsWritten; }
        public Counter getNumBytesWritten() { return numBytesWritten; }
    }
}