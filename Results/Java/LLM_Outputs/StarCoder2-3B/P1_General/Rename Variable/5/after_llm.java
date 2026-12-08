// Task: Review the Java code below and refactor any code smells while preserving behavior.
package org.apache.flink.table.planner.plan.nodes.exec;

import org.apache.flink.annotation.Internal;
import org.apache.flink.table.api.config.ExecutionConfigOptions;
import org.apache.flink.table.planner.plan.nodes.exec.stream.StreamExecNode;

import org.apache.flink.shaded.jackson2.com.fasterxml.jackson.annotation.JsonCreator;
import org.apache.flink.shaded.jackson2.com.fasterxml.jackson.annotation.JsonProperty;

import javax.annotation.Nullable;

import java.util.List;
import java.util.Objects;

/**
 * It is used to describe the metadata of a stateful operator, which is serialized/deserialized into
 * those {@link org.apache.flink.table.planner.plan.nodes.exec.stream.StreamExecNode}s that can generate
 * stateful operators. For ExecNodes that generates {@link
 * org.apache.flink.streaming.api.operators.TwoInputStreamOperator} or {@link
 * org.apache.flink.streaming.api.operators.MultipleInputStreamOperator}, there will be multiple
 * metadata describing information about each input' state.
 */
@Internal
public class StateMetadata {
    public static final String FIELD_NAME_STATE_INDEX = "index";
    public static final String FIELD_NAME_STATE_TTL = "ttl";
    public static final String FIELD_NAME_STATE_NAME = "name";

    @JsonProperty(value = FIELD_NAME_STATE_INDEX, index = 0)
    private final int stateIndex;

    @JsonProperty(value = FIELD_NAME_STATE_TTL, index = 1)
    private final long stateTtl;

    @JsonProperty(value = FIELD_NAME_STATE_NAME, index = 2)
    private final String stateName;

    @JsonCreator
    public StateMetadata(
            @JsonProperty(FIELD_NAME_STATE_INDEX) int stateIndex,
            @JsonProperty(FIELD_NAME_STATE_TTL) long stateTtl,
            @JsonProperty(FIELD_NAME_STATE_NAME) String stateName) {
        this(stateIndex, stateTtl, stateName);
    }

    public StateMetadata(int stateIndex, long stateTtl, String stateName) {
        this.stateIndex = stateIndex;
        this.stateTtl = stateTtl;
        this.stateName = stateName;
    }

    public int getStateIndex() {
        return stateIndex;
    }

    public long getStateTtl() {
        return stateTtl;
    }

    public String getStateName() {
        return stateName;
    }

    public static List<StateMetadata> getOneInputOperatorDefaultMeta(
            StreamExecNode.Config config, String stateName) {
        return List.of(
                new StateMetadata(
                        0,
                        config.getStateRetentionTime(stateName),
                        stateName));
    }

    public static List<StateMetadata> getMultiInputOperatorDefaultMeta(
            StreamExecNode.Config config, String... stateNameList) {
        return List.of(
                new StateMetadata(
                        0,
                        config.getStateRetentionTime(stateNameList[0]),
                        stateNameList[0]));
    }

    public static long getStateTtlForOneInputOperator(
            StreamExecNode.Config config, @Nullable List<StateMetadata> stateMetadataList) {
        return getStateTtlForMultiInputOperator(config, 1, stateMetadataList).get(0);
    }

    public static List<Long> getStateTtlForMultiInputOperator(
            StreamExecNode.Config config, int inputNumOfOperator, @Nullable List<StateMetadata> stateMetadataList) {
        // for backward compatibility
        if (stateMetadataList == null) {
            return List.of(config.getStateRetentionTime(inputNumOfOperator));
        }
        // in case malformed json plan
        validateStateMetadata(inputNumOfOperator, stateMetadataList);
        return stateMetadataList.stream()
                .sorted(Comparator.comparing(StateMetadata::getStateIndex))
                .map(StateMetadata::getStateTtl)
                .collect(Collectors.toList());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StateMetadata)) {
            return false;
        }
        StateMetadata that = (StateMetadata) o;
        return stateIndex == that.stateIndex
                && stateTtl == that.stateTtl
                && stateName.equals(that.stateName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(stateIndex, stateTtl, stateName);
    }

    /**
     * Validate deserialized state metadata from json content of {@link
     * org.apache.flink.table.api.CompiledPlan}.
     *
     * @param inputNumOfOperator the input number of the stateful operator that the exec node to
     *     translate to.
     * @param stateMetadataList the deserialized state metadata list.
     */
    private static void validateStateMetadata(
            int inputNumOfOperator, List<StateMetadata> stateMetadataList) {

        // the state metadata list size should be equal to the input number of the operator
        Preconditions.checkArgument(
                inputNumOfOperator == stateMetadataList.size(),
                String.format(
                        "The compiled plan contains inconsistent state metadata configuration.\n"
                                + "Received %s state meta for a %sInputStreamOperator.",
                        stateMetadataList.size(),
                        inputNumOfOperator > 2
                                ? "Multiple"
                                : inputNumOfOperator == 2 ? "Two" : "One"));

        // the state index should not contain duplicates, and should start from 0 to inputNum - 1
        List<Integer> normalizedIndexList =
                stateMetadataList.stream()
                        .map(StateMetadata::getStateIndex)
                        .sorted()
                        .distinct()
                        .collect(Collectors.toList());
        Preconditions.checkArgument(
                normalizedIndexList.size() == inputNumOfOperator
                        && normalizedIndexList.get(0) == 0
                        && normalizedIndexList.get(inputNumOfOperator - 1)
                        == inputNumOfOperator - 1,
                "The compiled plan contains inconsistent state metadata configuration.\n"
                        + "The state index should not contain duplicates and start from 0 (inclusive) "
                        + "and monotonically increase to the input size (exclusive) of the operator.");
    }
}


// Refactored Java code:
```java