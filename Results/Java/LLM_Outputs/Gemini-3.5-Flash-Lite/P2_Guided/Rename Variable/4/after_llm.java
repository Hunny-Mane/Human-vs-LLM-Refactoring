package org.elasticsearch.xpack.transform.integration;

import org.apache.http.client.methods.HttpGet;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.logging.log4j.Level;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.ResponseException;
import org.elasticsearch.common.Strings;
import org.elasticsearch.common.bytes.BytesReference;
import org.elasticsearch.common.settings.Settings;
import org.elasticsearch.common.util.concurrent.ThreadContext;
import org.elasticsearch.common.xcontent.LoggingDeprecationHandler;
import org.elasticsearch.common.xcontent.support.XContentMapValues;
import org.elasticsearch.core.Nullable;
import org.elasticsearch.core.TimeValue;
import org.elasticsearch.rest.RestStatus;
import org.elasticsearch.search.SearchModule;
import org.elasticsearch.search.aggregations.AggregatorFactories;
import org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval;
import org.elasticsearch.test.rest.ESRestTestCase;
import org.elasticsearch.xcontent.NamedXContentRegistry;
import org.elasticsearch.xcontent.ToXContent;
import org.elasticsearch.xcontent.XContentBuilder;
import org.elasticsearch.xcontent.XContentFactory;
import org.elasticsearch.xcontent.XContentParser;
import org.elasticsearch.xcontent.XContentParserConfiguration;
import org.elasticsearch.xcontent.XContentType;
import org.elasticsearch.xpack.core.transform.TransformField;
import org.elasticsearch.xpack.core.transform.transforms.DestConfig;
import org.elasticsearch.xpack.core.transform.transforms.QueryConfig;
import org.elasticsearch.xpack.core.transform.transforms.SourceConfig;
import org.elasticsearch.xpack.core.transform.transforms.TransformConfig;
import org.elasticsearch.xpack.core.transform.transforms.persistence.TransformInternalIndexConstants;
import org.elasticsearch.xpack.core.transform.transforms.pivot.AggregationConfig;
import org.elasticsearch.xpack.core.transform.transforms.pivot.DateHistogramGroupSource;
import org.elasticsearch.xpack.core.transform.transforms.pivot.GroupConfig;
import org.elasticsearch.xpack.core.transform.transforms.pivot.PivotConfig;
import org.elasticsearch.xpack.core.transform.transforms.pivot.SingleGroupSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import static org.elasticsearch.xcontent.XContentFactory.jsonBuilder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.core.Is.is;

public abstract class TransformRestTestCase extends ESRestTestCase {

    protected static String TRANSFORM_ENDPOINT = "/_transform/";
    protected static final String AUTH_KEY = "Authorization";
    protected static final String SECONDARY_AUTH_KEY = "es-secondary-authorization";

    private final Set<String> registeredTransformIds = new HashSet<>();

    protected void cleanUp() throws Exception {
        logAudits();
        cleanUpTransforms();
        waitForPendingTasks();
    }

    @SuppressWarnings("unchecked")
    private void logAudits() throws Exception {
        logger.info("writing audit messages to the log");
        Request auditSearchRequest = new Request("GET", TransformInternalIndexConstants.AUDIT_INDEX + "/_search?ignore_unavailable=true");
        auditSearchRequest.setJsonEntity("""
            {
              "size": 100,
              "sort": [ { "timestamp": { "order": "asc" } } ]
            }""");

        assertBusy(() -> {
            try {
                refreshIndex(TransformInternalIndexConstants.AUDIT_INDEX_PATTERN, RequestOptions.DEFAULT);
                Response auditSearchResponse = client().performRequest(auditSearchRequest);

                Map<String, Object> auditSearchResult = entityAsMap(auditSearchResponse);
                List<Map<String, Object>> auditSearchHits = (List<Map<String, Object>>) XContentMapValues.extractValue(
                        "hits.hits",
                        auditSearchResult
                );

                for (Map<String, Object> auditHit : auditSearchHits) {
                    Map<String, Object> auditSource = (Map<String, Object>) XContentMapValues.extractValue("_source", auditHit);
                    String auditLevel = (String) auditSource.getOrDefault("level", "info");
                    logger.log(
                            Level.getLevel(auditLevel.toUpperCase(Locale.ROOT)),
                            "Transform audit: [{}] [{}] [{}] [{}]",
                            Instant.ofEpochMilli((long) auditSource.getOrDefault("timestamp", 0)),
                            auditSource.getOrDefault("transform_id", "n/a"),
                            auditSource.getOrDefault("message", "n/a"),
                            auditSource.getOrDefault("node_name", "n/a")
                    );
                }
            } catch (ResponseException e) {
                // see gh#54810, wrap temporary 503's as assertion error for retry
                if (e.getResponse().getStatusLine().getStatusCode() != 503) {
                    throw e;
                }
                throw new AssertionError("Failed to retrieve audit logs", e);
            }
        }, 5, TimeUnit.SECONDS);
    }

    protected void cleanUpTransforms() throws IOException {
        for (String transformId : registeredTransformIds) {
            try {
                stopTransform(transformId);
                deleteTransform(transformId);
            } catch (ResponseException ex) {
                if (ex.getResponse().getStatusLine().getStatusCode() == RestStatus.NOT_FOUND.getStatus()) {
                    logger.info("tried to cleanup already deleted transform [{}]", transformId);
                } else {
                    throw ex;
                }
            }
        }
        registeredTransformIds.clear();
    }

    protected void refreshIndex(String targetIndex, RequestOptions requestOptions) throws IOException {
        var refreshRequest = new Request("POST", targetIndex + "/_refresh");
        refreshRequest.setOptions(requestOptions);
        assertOK(adminClient().performRequest(refreshRequest));
    }

    protected Map<String, Object> getIndexMapping(String targetIndex, RequestOptions requestOptions) throws IOException {
        var mappingRequest = new Request("GET", "/" + targetIndex + "/_mapping");
        mappingRequest.setOptions(requestOptions);
        return entityAsMap(client().performRequest(mappingRequest));
    }

    protected void stopTransform(String transformId) throws IOException {
        stopTransform(transformId, true, null, false);
    }

    protected void stopTransform(String transformId, boolean waitForCompletion, @Nullable TimeValue timeout, boolean waitForCheckpoint)
            throws IOException {

        final Request stopTransformRequest = new Request("POST", TRANSFORM_ENDPOINT + transformId + "/_stop");
        stopTransformRequest.addParameter(TransformField.WAIT_FOR_COMPLETION.getPreferredName(), Boolean.toString(waitForCompletion));
        stopTransformRequest.addParameter(TransformField.WAIT_FOR_CHECKPOINT.getPreferredName(), Boolean.toString(waitForCheckpoint));
        if (timeout != null) {
            stopTransformRequest.addParameter(TransformField.TIMEOUT.getPreferredName(), timeout.getStringRep());
        }
        assertAcknowledged(client().performRequest(stopTransformRequest));
    }

    protected void startTransform(String transformId, RequestOptions requestOptions) throws IOException {
        Request startTransformRequest = new Request("POST", TRANSFORM_ENDPOINT + transformId + "/_start");
        startTransformRequest.setOptions(requestOptions);
        assertAcknowledged(client().performRequest(startTransformRequest));
    }

    // workaround for https://github.com/elastic/elasticsearch/issues/62204
    protected void startTransformWithRetryOnConflict(String transformId, RequestOptions requestOptions) throws Exception {
        final int totalRetries = 10;
        long totalSleepTime = 0;
        ResponseException lastConflict = null;
        for (int retries = totalRetries; retries > 0; --retries) {
            try {
                startTransform(transformId, requestOptions);
                return;
            } catch (ResponseException e) {
                logger.warn(
                        "Failed to start transform [{}], remaining retries [{}], error: [{}], status: [{}]",
                        transformId,
                        retries,
                        e.getMessage(),
                        e.getResponse().getStatusLine().getStatusCode()
                );

                if ((RestStatus.CONFLICT.getStatus() == e.getResponse().getStatusLine().getStatusCode()) == false) {
                    throw e;
                }

                lastConflict = e;

                // wait between some ms max 5s, between a check,
                // with 10 retries the total retry should not be longer than 10s
                final long sleepTime = 5 * Math.round((Math.min(Math.pow(2, 1 + totalRetries - retries), 1000)));
                totalSleepTime += sleepTime;
                Thread.sleep(sleepTime);
            }
        }
        throw new AssertionError("startTransformWithRetryOnConflict timed out after " + totalSleepTime + "ms", lastConflict);
    }

    protected void deleteTransform(String transformId) throws IOException {
        deleteTransform(transformId, false);
    }

    protected void deleteTransform(String transformId, boolean force) throws IOException {
        Request deleteRequest = new Request("DELETE", TRANSFORM_ENDPOINT + transformId);
        if (force) {
            deleteRequest.addParameter("force", "true");
        }
        assertOK(adminClient().performRequest(deleteRequest));
    }

    protected Response putTransform(String transformId, String config, RequestOptions requestOptions) throws IOException {
        return putTransform(transformId, config, false, requestOptions);
    }

    protected Response putTransform(String transformId, String config, boolean deferValidation, RequestOptions requestOptions) throws IOException {
        if (registeredTransformIds.contains(transformId)) {
            throw new IllegalArgumentException("transform [" + transformId + "] is already registered");
        }

        Request putRequest = new Request("PUT", TRANSFORM_ENDPOINT + transformId);
        putRequest.setJsonEntity(config);
        if (deferValidation) {
            putRequest.addParameter("defer_validation", "true");
        }
        putRequest.setOptions(requestOptions);
        Response putResponse = assertOK(client().performRequest(putRequest));
        registeredTransformIds.add(transformId);
        return putResponse;
    }

    protected Map<String, Object> previewTransform(String transformConfig, RequestOptions requestOptions) throws IOException {
        var previewRequest = new Request("POST", TRANSFORM_ENDPOINT + "_preview");
        previewRequest.setJsonEntity(transformConfig);
        previewRequest.setOptions(requestOptions);
        return entityAsMap(client().performRequest(previewRequest));
    }

    @SuppressWarnings("unchecked")
    protected Map<String, Object> getTransformStats(String transformId) throws IOException {
        var statsRequest = new Request("GET", TRANSFORM_ENDPOINT + transformId + "/_stats");
        statsRequest.setOptions(RequestOptions.DEFAULT);
        Response statsResponse = client().performRequest(statsRequest);
        List<Map<String, Object>> statsList = (List<Map<String, Object>>) XContentMapValues.extractValue("transforms", entityAsMap(statsResponse));
        assertThat(statsList, hasSize(1));
        return statsList.get(0);
    }

    protected String getTransformState(String transformId) throws IOException {
        return (String) getTransformStats(transformId).get("state");
    }

    @SuppressWarnings("unchecked")
    protected Map<String, Object> getTransform(String transformId) throws IOException {
        Request getRequest = new Request("GET", TRANSFORM_ENDPOINT + transformId);
        Response getResponse = client().performRequest(getRequest);
        List<Map<String, Object>> transformConfigs = (List<Map<String, Object>>) XContentMapValues.extractValue(
                "transforms",
                entityAsMap(getResponse)
        );
        assertThat(transformConfigs, hasSize(1));
        return transformConfigs.get(0);
    }

    protected Map<String, Object> getTransforms(String transformId) throws IOException {
        Request getRequest = new Request("GET", TRANSFORM_ENDPOINT + transformId);
        return entityAsMap(client().performRequest(getRequest));
    }

    protected void waitUntilCheckpoint(String transformId, long checkpoint) throws Exception {
        waitUntilCheckpoint(transformId, checkpoint, TimeValue.timeValueSeconds(30));
    }

    protected void waitUntilCheckpoint(String transformId, long checkpoint, TimeValue waitTime) throws Exception {
        assertBusy(
                () -> assertEquals(
                        checkpoint,
                        ((Integer) XContentMapValues.extractValue("checkpointing.last.checkpoint", getTransformStats(transformId))).longValue()
                ),
                waitTime.getMillis(),
                TimeUnit.MILLISECONDS
        );
    }

    protected DateHistogramGroupSource createDateHistogramGroupSourceWithFixedInterval(
            String field,
            DateHistogramInterval interval,
            ZoneId zone
    ) {
        return new DateHistogramGroupSource(field, null, false, new DateHistogramGroupSource.FixedInterval(interval), zone, null);
    }

    protected DateHistogramGroupSource createDateHistogramGroupSourceWithCalendarInterval(
            String field,
            DateHistogramInterval interval,
            ZoneId zone
    ) {
        return new DateHistogramGroupSource(field, null, false, new DateHistogramGroupSource.CalendarInterval(interval), zone, null);
    }

    /**
     * GroupConfig has 2 internal representations - source and a map
     * of SingleGroupSource, both need to be present.
     * The fromXContent parser populates both so the trick here is
     * to JSON serialise {@code groups} and build the
     * GroupConfig from JSON.
     *
     * @param groups Agg factory
     * @param xContentRegistry registry
     * @return GroupConfig
     * @throws IOException on parsing
     */
    public static GroupConfig createGroupConfig(Map<String, SingleGroupSource> groups, NamedXContentRegistry xContentRegistry)
            throws IOException {
        try (XContentBuilder contentBuilder = XContentFactory.jsonBuilder()) {
            contentBuilder.startObject();
            for (Map.Entry<String, SingleGroupSource> groupEntry : groups.entrySet()) {
                contentBuilder.startObject(groupEntry.getKey());
                contentBuilder.field(groupEntry.getValue().getType().value(), groupEntry.getValue());
                contentBuilder.endObject();
            }
            contentBuilder.endObject();

            try (
                    XContentParser sourceParser = XContentType.JSON.xContent()
                            .createParser(
                                    XContentParserConfiguration.EMPTY.withRegistry(xContentRegistry)
                                            .withDeprecationHandler(LoggingDeprecationHandler.INSTANCE),
                                    BytesReference.bytes(contentBuilder).streamInput()
                            )
            ) {
                return GroupConfig.fromXContent(sourceParser, false);
            }
        }
    }

    protected GroupConfig createGroupConfig(Map<String, SingleGroupSource> groups) throws IOException {
        return createGroupConfig(groups, xContentRegistry());
    }

    /**
     * AggregationConfig has 2 internal representations - source and an
     * Aggregation Factory, both need to be present.
     * The fromXContent parser populates both so the trick here is
     * to JSON serialise {@code aggregations} and build the
     * AggregationConfig from JSON.
     *
     * @param aggregations Agg factory
     * @param xContentRegistry registry
     * @return AggregationConfig
     * @throws IOException on parsing
     */
    public static AggregationConfig createAggConfig(AggregatorFactories.Builder aggregations, NamedXContentRegistry xContentRegistry)
            throws IOException {

        try (XContentBuilder xContentBuilder = XContentFactory.jsonBuilder()) {
            aggregations.toXContent(xContentBuilder, ToXContent.EMPTY_PARAMS);
            try (
                    XContentParser sourceParser = XContentType.JSON.xContent()
                            .createParser(
                                    XContentParserConfiguration.EMPTY.withRegistry(xContentRegistry)
                                            .withDeprecationHandler(LoggingDeprecationHandler.INSTANCE),
                                    BytesReference.bytes(xContentBuilder).streamInput()
                            )
            ) {
                return AggregationConfig.fromXContent(sourceParser, false);
            }
        }
    }

    protected AggregationConfig createAggConfig(AggregatorFactories.Builder aggregations) throws IOException {
        return createAggConfig(aggregations, xContentRegistry());
    }

    protected PivotConfig createPivotConfig(Map<String, SingleGroupSource> groups, AggregatorFactories.Builder aggregations)
            throws Exception {
        return new PivotConfig(createGroupConfig(groups), createAggConfig(aggregations), null);
    }

    protected TransformConfig.Builder createTransformConfigBuilder(
            String transformId,
            String destinationIndex,
            QueryConfig queryConfig,
            String... sourceIndices
    ) throws Exception {
        return TransformConfig.builder()
                .setId(transformId)
                .setSource(new SourceConfig(sourceIndices, queryConfig, Collections.emptyMap()))
                .setDest(new DestConfig(destinationIndex, null, null))
                .setFrequency(TimeValue.timeValueSeconds(10))
                .setDescription("Test transform config id: " + transformId);
    }

    protected void updateConfig(String transformId, String update, RequestOptions requestOptions) throws Exception {
        updateConfig(transformId, update, false, requestOptions);
    }

    protected void updateConfig(String transformId, String update, boolean deferValidation, RequestOptions requestOptions) throws Exception {
        Request updateRequest = new Request("POST", "_transform/" + transformId + "/_update");
        if (deferValidation) {
            updateRequest.addParameter("defer_validation", String.valueOf(deferValidation));
        }
        updateRequest.setJsonEntity(update);
        updateRequest.setOptions(requestOptions);
        assertOK(client().performRequest(updateRequest));
    }

    protected void createReviewsIndex(
            String indexName,
            int numDocs,
            int numUsers,
            Function<Integer, Integer> userIdProvider,
            Function<Integer, String> dateStringProvider
    ) throws Exception {
        assert numUsers > 0;

        // create mapping
        try (XContentBuilder mappingBuilder = jsonBuilder()) {
            mappingBuilder.startObject();
            {
                mappingBuilder.startObject("mappings")
                        .startObject("properties")
                        .startObject("timestamp")
                        .field("type", "date")
                        .endObject()
                        .startObject("user_id")
                        .field("type", "keyword")
                        .endObject()
                        .startObject("count")
                        .field("type", "integer")
                        .endObject()
                        .startObject("business_id")
                        .field("type", "keyword")
                        .endObject()
                        .startObject("stars")
                        .field("type", "integer")
                        .endObject()
                        .startObject("regular_object")
                        .field("type", "object")
                        .endObject()
                        .startObject("nested_object")
                        .field("type", "nested")
                        .endObject()
                        .startObject("comment")
                        .field("type", "text")
                        .startObject("fields")
                        .startObject("keyword")
                        .field("type", "keyword")
                        .endObject()
                        .endObject()
                        .endObject()
                        .endObject()
                        .endObject();
            }
            mappingBuilder.endObject();

            final StringEntity indexMappings = new StringEntity(Strings.toString(mappingBuilder), ContentType.APPLICATION_JSON);
            Request createIndexRequest = new Request("PUT", indexName);
            createIndexRequest.setEntity(indexMappings);
            createIndexRequest.setOptions(RequestOptions.DEFAULT);
            assertOK(adminClient().performRequest(createIndexRequest));
        }

        // create index
        StringBuilder sourceBuilder = new StringBuilder();
        for (int i = 0; i < numDocs; i++) {
            Integer user = userIdProvider.apply(i);
            int stars = i % 5;
            long business = i % 50;
            String dateString = dateStringProvider.apply(i);

            sourceBuilder.append(Strings.format("""
                {"create":{"_index":"%s"}}
                """, indexName));

            sourceBuilder.append("{");
            if (user != null) {
                sourceBuilder.append("\"user_id\":\"").append("user_").append(user).append("\",");
            }
            sourceBuilder.append(Strings.format("""
                "count":%s,"business_id":"business_%s","stars":%s,"comment":"Great stuff, deserves %s stars","regular_object":\
                {"foo": 42},"nested_object":{"bar": 43},"timestamp":"%s"}
                """, i, business, stars, stars, dateString));

            if (i % 100 == 0) {
                sourceBuilder.append("\r\n");
                doBulk(sourceBuilder.toString(), false);
                sourceBuilder.setLength(0);
            }
        }
        sourceBuilder.append("\r\n");
        doBulk(sourceBuilder.toString(), true);
    }

    protected void doBulk(String bulkDocuments, boolean refresh) throws IOException {
        Request bulkRequest = new Request("POST", "/_bulk");
        if (refresh) {
            bulkRequest.addParameter("refresh", "true");
        }
        bulkRequest.setJsonEntity(bulkDocuments);
        bulkRequest.setOptions(RequestOptions.DEFAULT);
        Response bulkResponse = adminClient().performRequest(bulkRequest);
        assertOK(bulkResponse);
        var bulkMap = entityAsMap(bulkResponse);
        assertThat((boolean) bulkMap.get("errors"), is(equalTo(false)));
    }

    protected Map<String, Object> matchAllSearch(String targetIndex, int size, RequestOptions requestOptions) throws IOException {
        Request searchRequest = new Request("GET", targetIndex + "/_search");
        searchRequest.addParameter("size", Integer.toString(size));
        searchRequest.setOptions(requestOptions);
        Response searchResponse = client().performRequest(searchRequest);
        assertOK(searchResponse);
        return entityAsMap(searchResponse);
    }

    private void waitForPendingTasks() {
        Request tasksRequest = new Request(HttpGet.METHOD_NAME, "/_tasks");
        Map<String, String> taskParameters = Map.of(
                "wait_for_completion",
                Boolean.TRUE.toString(),
                "detailed",
                Boolean.TRUE.toString(),
                "timeout",
                TimeValue.timeValueSeconds(10).getStringRep()
        );
        tasksRequest.addParameters(taskParameters);
        try {
            adminClient().performRequest(tasksRequest);
        } catch (Exception e) {
            throw new AssertionError("Failed to wait for pending tasks to complete", e);
        }
    }

    @Override
    protected NamedXContentRegistry xContentRegistry() {
        SearchModule searchModule = new SearchModule(Settings.EMPTY, Collections.emptyList());
        return new NamedXContentRegistry(searchModule.getNamedXContents());
    }

    @Override
    protected Settings restClientSettings() {
        final String authToken = "Basic "
                + Base64.getEncoder().encodeToString(("x_pack_rest_user:x-pack-test-password").getBytes(StandardCharsets.UTF_8));
        return Settings.builder().put(ThreadContext.PREFIX + ".Authorization", authToken).build();
    }
}