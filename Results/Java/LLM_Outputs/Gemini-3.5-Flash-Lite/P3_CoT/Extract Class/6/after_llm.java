package org.apache.hadoop.fs.azurebfs.services;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.HttpURLConnection;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayList;

import org.assertj.core.api.Assertions;
import org.mockito.Mockito;
import org.mockito.stubbing.Stubber;

import org.apache.hadoop.fs.azurebfs.utils.TracingContext;

import static java.net.HttpURLConnection.HTTP_OK;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.nullable;

/**
 * Helper class extracted from TestAbfsRestOperationMockFailures to encapsulate
 * mock behavior setup and test execution logic (Extract Class refactoring).
 */
public class AbfsRestOperationMockTestHelper {

    public static void testClientRequestIdForStatusRetry(int status,
                                                   String serverErrorMessage,
                                                   String keyExpected) throws Exception {

        AbfsClient abfsClient = Mockito.mock(AbfsClient.class);
        ExponentialRetryPolicy retryPolicy = Mockito.mock(
                ExponentialRetryPolicy.class);
        addGeneralMockBehaviourToAbfsClient(abfsClient, retryPolicy);

        AbfsRestOperation abfsRestOperation = Mockito.spy(new AbfsRestOperation(
                AbfsRestOperationType.ReadFile,
                abfsClient,
                "PUT",
                null,
                new ArrayList<>()
        ));

        AbfsHttpOperation httpOperation = Mockito.mock(AbfsHttpOperation.class);
        addGeneralMockBehaviourToRestOpAndHttpOp(abfsRestOperation, httpOperation);

        Mockito.doNothing()
                .doNothing()
                .when(httpOperation)
                .processResponse(nullable(byte[].class), nullable(int.class),
                        nullable(int.class));

        int[] statusCount = new int[1];
        statusCount[0] = 0;
        Mockito.doAnswer(answer -> {
            if (statusCount[0] <= 5) {
                statusCount[0]++;
                return status;
            }
            return HTTP_OK;
        }).when(httpOperation).getStatusCode();

        Mockito.doReturn(serverErrorMessage)
                .when(httpOperation)
                .getStorageErrorMessage();

        TracingContext tracingContext = Mockito.mock(TracingContext.class);
        Mockito.doNothing().when(tracingContext).setRetryCount(nullable(int.class));
        Mockito.doReturn(tracingContext)
                .when(abfsRestOperation).createNewTracingContext(any());

        int[] count = new int[1];
        count[0] = 0;
        Mockito.doAnswer(invocationOnMock -> {
            if (count[0] == 1) {
                Assertions.assertThat((String) invocationOnMock.getArgument(1))
                        .isEqualTo(keyExpected);
            }
            count[0]++;
            return null;
        }).when(tracingContext).constructHeader(any(), any());

        abfsRestOperation.execute(tracingContext);
        Assertions.assertThat(count[0]).isEqualTo(2);
    }

    public static void testClientRequestIdForTimeoutRetry(Exception[] exceptions,
                                                    String[] abbreviationsExpected,
                                                    int len) throws Exception {
        AbfsClient abfsClient = Mockito.mock(AbfsClient.class);
        ExponentialRetryPolicy retryPolicy = Mockito.mock(
                ExponentialRetryPolicy.class);
        addGeneralMockBehaviourToAbfsClient(abfsClient, retryPolicy);

        AbfsRestOperation abfsRestOperation = Mockito.spy(new AbfsRestOperation(
                AbfsRestOperationType.ReadFile,
                abfsClient,
                "PUT",
                null,
                new ArrayList<>()
        ));

        AbfsHttpOperation httpOperation = Mockito.mock(AbfsHttpOperation.class);
        addGeneralMockBehaviourToRestOpAndHttpOp(abfsRestOperation, httpOperation);

        Stubber stubber = Mockito.doThrow(exceptions[0]);
        for (int iteration = 1; iteration < len; iteration++) {
            stubber.doThrow(exceptions[iteration]);
        }
        stubber
                .doNothing()
                .when(httpOperation)
                .processResponse(nullable(byte[].class), nullable(int.class),
                        nullable(int.class));

        Mockito.doReturn(HTTP_OK).when(httpOperation).getStatusCode();

        TracingContext tracingContext = Mockito.mock(TracingContext.class);
        Mockito.doNothing().when(tracingContext).setRetryCount(nullable(int.class));
        Mockito.doReturn(tracingContext).when(abfsRestOperation).createNewTracingContext(any());

        int[] count = new int[1];
        count[0] = 0;
        Mockito.doAnswer(invocationOnMock -> {
            if (count[0] > 0 && count[0] <= len) {
                Assertions.assertThat((String) invocationOnMock.getArgument(1))
                        .isEqualTo(abbreviationsExpected[count[0] - 1]);
            }
            count[0]++;
            return null;
        }).when(tracingContext).constructHeader(any(), any());

        abfsRestOperation.execute(tracingContext);
        Assertions.assertThat(count[0]).isEqualTo(len + 1);
    }

    public static void addGeneralMockBehaviourToRestOpAndHttpOp(final AbfsRestOperation abfsRestOperation,
                                                                final AbfsHttpOperation httpOperation) throws IOException {
        HttpURLConnection httpURLConnection = Mockito.mock(HttpURLConnection.class);
        Mockito.doNothing().when(httpURLConnection)
                .setRequestProperty(nullable(String.class), nullable(String.class));
        Mockito.doReturn(httpURLConnection).when(httpOperation).getConnection();
        Mockito.doReturn("").when(abfsRestOperation).getClientLatency();
        Mockito.doReturn(httpOperation).when(abfsRestOperation).createHttpOperation();
    }

    public static void addGeneralMockBehaviourToAbfsClient(final AbfsClient abfsClient,
                                                           final ExponentialRetryPolicy retryPolicy) throws IOException {
        Mockito.doReturn(OAuth).when(abfsClient).getAuthType();
        Mockito.doReturn("").when(abfsClient).getAccessToken();
        AbfsThrottlingIntercept intercept = Mockito.mock(
                AbfsThrottlingIntercept.class);
        Mockito.doReturn(intercept).when(abfsClient).getIntercept();
        Mockito.doNothing()
                .when(intercept)
                .sendingRequest(any(), nullable(AbfsCounters.class));
        Mockito.doNothing().when(intercept).updateMetrics(any(), any());

        Mockito.doReturn(retryPolicy).when(abfsClient).getRetryPolicy();
        Mockito.doReturn(true)
                .when(retryPolicy)
                .shouldRetry(nullable(Integer.class), nullable(Integer.class));
        Mockito.doReturn(false).when(retryPolicy).shouldRetry(0, HTTP_OK);
        Mockito.doReturn(false).when(retryPolicy).shouldRetry(1, HTTP_OK);
        Mockito.doReturn(false).when(retryPolicy).shouldRetry(2, HTTP_OK);
    }
}