// Task: Review the Java code below and refactor any code smells while preserving behavior.
package org.apache.flink.runtime.metrics.groups;

import org.apache.flink.annotation.Internal;
import org.apache.flink.annotation.VisibleForTesting;
import org.apache.flink.metrics.Counter;
import org.apache.flink.metrics.Gauge;
import org.apache.flink.metrics.MetricGroup;
import org.apache.flink.metrics.groups.OperatorIOMetricGroup;
import org.apache.flink.metrics.groups.OperatorMetricGroup;
import org.apache.flink.metrics.groups.SourceReaderMetricGroup;
import org.apache.flink.runtime.metrics.MetricNames;

/** Special {@link org.apache.flink.metrics.MetricGroup} representing an Operator. */
@Internal
public class InternalSourceReaderMetricGroup extends ProxyMetricGroup<MetricGroup>
        implements SourceReaderMetricGroup {

    private final Counter numRecordsInErrors;
    private final Counter numRecordsRead;
    private final Counter numBytesRead;
    private final OperatorIOMetricGroup operatorIOMetricGroup;

    @VisibleForTesting
    InternalSourceReaderMetricGroup(
            MetricGroup parentMetricGroup, OperatorIOMetricGroup operatorIOMetricGroup) {
        super(parentMetricGroup);
        numRecordsInErrors =
                parentMetricGroup.counter(MetricNames.NUM_RECORDS_IN_ERRORS, numRecordsRead);
        numRecordsRead =
                parentMetricGroup.counter(
                        MetricNames.NUM_RECORDS_IN,
                        operatorIOMetricGroup.getNumRecordsInCounter());
        numBytesRead =
                parentMetricGroup.counter(
                        MetricNames.NUM_BYTES_IN, operatorIOMetricGroup.getNumBytesInCounter());
        this.operatorIOMetricGroup = operatorIOMetricGroup;
    }

    public static InternalSourceReaderMetricGroup wrap(OperatorMetricGroup operatorMetricGroup) {
        return new InternalSourceReaderMetricGroup(
                operatorMetricGroup, operatorMetricGroup.getIOMetricGroup());
    }

    @VisibleForTesting
    public static InternalSourceReaderMetricGroup mockReaderMetricGroup(
            MetricGroup metricGroup) {
        return new InternalSourceReaderMetricGroup(
                metricGroup, UnregisteredMetricsGroup.createOperatorIOMetricGroup());
    }

    @VisibleForTesting
    public static InternalSourceReaderMetricGroup mockReaderMetricGroup(
            MetricGroup metricGroup, OperatorIOMetricGroup operatorIOMetricGroup) {
        return new InternalSourceReaderMetricGroup(metricGroup, operatorIOMetricGroup);
    }

    @Override
    public OperatorIOMetricGroup getIOMetricGroup() {
        return operatorIOMetricGroup;
    }

    @Override
    public Counter getNumRecordsInErrorsCounter() {
        return numRecordsInErrors;
    }

    @Override
    public Counter getNumRecordsInCounter() {
        return numRecordsRead;
    }

    @Override
    public Counter getNumBytesInCounter() {
        return numBytesRead;
    }

    @Override
    public void setCurrentReceiveTimeGauge(Gauge<Long> currentReceiveTimeGauge) {
        parentMetricGroup.gauge(MetricNames.CURRENT_RECEIVE_TIME, currentReceiveTimeGauge);
    }
}

// Refactored Java code: