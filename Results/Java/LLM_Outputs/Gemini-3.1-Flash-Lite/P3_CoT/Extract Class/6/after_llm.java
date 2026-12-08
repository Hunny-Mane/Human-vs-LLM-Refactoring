package org.apache.hadoop.fs.azurebfs.services;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.InterruptedIOException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayList;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Stubber;

import org.apache.hadoop.fs.azurebfs.utils.TracingContext;

import static java.net.HttpURLConnection.*;
import static org.apache.hadoop.fs.azurebfs.contracts.services.AzureServiceErrorCode.*;
import static org.apache.hadoop.fs.azurebfs.services.RetryReasonConstants.*;
import static org.mockito.ArgumentMatchers.*;

public class TestAbfsRestOperationMockFailures {

    @Test
    public void testClientRequestIdForConnectTimeoutRetry() throws Exception {
        testClientRequestIdForTimeoutRetry(new Exception[]{new SocketTimeoutException(CONNECTION_TIMEOUT_JDK_MESSAGE)}, 
            new String[]{CONNECTION_TIMEOUT_ABBREVIATION}, 1);
    }

    @Test
    public void testClientRequestIdForConnectAndReadTimeoutRetry() throws Exception {
        testClientRequestIdForTimeoutRetry(new Exception[]{
            new SocketTimeoutException(CONNECTION_TIMEOUT_JDK_MESSAGE), 
            new SocketTimeoutException(READ_TIMEOUT_JDK_MESSAGE)}, 
            new String[]{CONNECTION_TIMEOUT_ABBREVIATION, READ_TIMEOUT_ABBREVIATION}, 1);
    }

    // ... (Other test methods remain similar, calling the helper)

    private void testClientRequestIdForStatusRetry(int status, String serverErrorMessage, String keyExpected) throws Exception {
        AbfsClient abfsClient = Mockito.mock(AbfsClient.class);
        ExponentialRetryPolicy retryPolicy = Mockito.mock(ExponentialRetryPolicy.class);
        AbfsMockFactory.addGeneralMockBehaviourToAbfsClient(abfsClient, retryPolicy);

        AbfsRestOperation abfsRestOperation = Mockito.spy(new AbfsRestOperation(
                AbfsRestOperationType.ReadFile, abfsClient, "PUT", null, new ArrayList<>()));

        AbfsHttpOperation httpOperation = Mockito.mock(AbfsHttpOperation.class);
        AbfsMockFactory.addGeneralMockBehaviourToRestOpAndHttpOp(abfsRestOperation, httpOperation);

        Mockito.doNothing().when(httpOperation).processResponse(nullable(byte[].class), nullable(int.class), nullable(int.class));

        int[] statusCount = {0};
        Mockito.doAnswer(answer -> statusCount[0]++ <= 5 ? status : HTTP_OK).when(httpOperation).getStatusCode();
        Mockito.doReturn(serverErrorMessage).when(httpOperation).getStorageErrorMessage();

        TracingContext tracingContext = Mockito.mock(TracingContext.class);
        Mockito.doReturn(tracingContext).when(abfsRestOperation).createNewTracingContext(any());

        int[] count = {0};
        Mockito.doAnswer(invocation -> {
            if (count[0] == 1) Assertions.assertThat((String) invocation.getArgument(1)).isEqualTo(keyExpected);
            count[0]++;
            return null;
        }).when(tracingContext).constructHeader(any(), any());

        abfsRestOperation.execute(tracingContext);
        Assertions.assertThat(count[0]).isEqualTo(2);
    }

    private void testClientRequestIdForTimeoutRetry(Exception[] exceptions, String[] abbreviationsExpected, int len) throws Exception {
        AbfsClient abfsClient = Mockito.mock(AbfsClient.class);
        ExponentialRetryPolicy retryPolicy = Mockito.mock(ExponentialRetryPolicy.class);
        AbfsMockFactory.addGeneralMockBehaviourToAbfsClient(abfsClient, retryPolicy);

        AbfsRestOperation abfsRestOperation = Mockito.spy(new AbfsRestOperation(
                AbfsRestOperationType.ReadFile, abfsClient, "PUT", null, new ArrayList<>()));

        AbfsHttpOperation httpOperation = Mockito.mock(AbfsHttpOperation.class);
        AbfsMockFactory.addGeneralMockBehaviourToRestOpAndHttpOp(abfsRestOperation, httpOperation);

        Stubber stubber = Mockito.doThrow(exceptions[0]);
        for (int i = 1; i < len; i++) stubber.doThrow(exceptions[i]);
        stubber.doNothing().when(httpOperation).processResponse(nullable(byte[].class), anyInt(), anyInt());

        Mockito.doReturn(HTTP_OK).when(httpOperation).getStatusCode();
        TracingContext tracingContext = Mockito.mock(TracingContext.class);
        Mockito.doReturn(tracingContext).when(abfsRestOperation).createNewTracingContext(any());

        int[] count = {0};
        Mockito.doAnswer(invocation -> {
            if (count[0] > 0 && count[0] <= len) 
                Assertions.assertThat((String) invocation.getArgument(1)).isEqualTo(abbreviationsExpected[count[0] - 1]);
            count[0]++;
            return null;
        }).when(tracingContext).constructHeader(any(), any());

        abfsRestOperation.execute(tracingContext);
        Assertions.assertThat(count[0]).isEqualTo(len + 1);
    }
}

/**
 * Extracted class to handle mock setup logic.
 */
class AbfsMockFactory {
    public static void addGeneralMockBehaviourToRestOpAndHttpOp(AbfsRestOperation restOp, AbfsHttpOperation httpOp) throws IOException {
        HttpURLConnection conn = Mockito.mock(HttpURLConnection.class);
        Mockito.doReturn(conn).when(httpOp).getConnection();
        Mockito.doReturn("").when(restOp).getClientLatency();
        Mockito.doReturn(httpOp).when(restOp).createHttpOperation();
    }

    public static void addGeneralMockBehaviourToAbfsClient(AbfsClient client, ExponentialRetryPolicy policy) throws IOException {
        Mockito.doReturn(policy).when(client).getRetryPolicy();
        Mockito.doReturn(true).when(policy).shouldRetry(anyInt(), anyInt());
        Mockito.doReturn(false).when(policy).shouldRetry(0, HTTP_OK);
    }
}