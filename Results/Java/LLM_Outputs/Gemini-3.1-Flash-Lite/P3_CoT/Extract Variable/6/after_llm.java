package org.apache.hadoop.fs.azurebfs.services;

import java.io.IOException;
import java.util.Map;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FutureDataInputStreamBuilder;
import org.apache.hadoop.fs.azurebfs.AzureBlobFileSystemStore;

import org.assertj.core.api.Assertions;
import org.junit.Test;

import org.apache.hadoop.fs.FSDataInputStream;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.fs.azurebfs.AbfsConfiguration;
import org.apache.hadoop.fs.azurebfs.AzureBlobFileSystem;
import org.apache.hadoop.fs.azurebfs.utils.TracingContext;

import static java.lang.Math.max;
import static java.lang.Math.min;

import static org.apache.hadoop.fs.azurebfs.constants.ConfigurationKeys.AZURE_FOOTER_READ_BUFFER_SIZE;
import static org.apache.hadoop.fs.azurebfs.constants.FileSystemConfigurations.DEFAULT_FOOTER_READ_BUFFER_SIZE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import static org.apache.hadoop.fs.azurebfs.AbfsStatistic.CONNECTIONS_MADE;
import static org.apache.hadoop.fs.azurebfs.constants.FileSystemConfigurations.ONE_KB;

public class ITestAbfsInputStreamReadFooter extends ITestAbfsInputStream {

    private static final int TEN = 10;
    private static final int TWENTY = 20;
    private static final int BASE_SIZE = 256;

    public ITestAbfsInputStreamReadFooter() throws Exception {
    }

    private int calculateSize(int exponent) {
        return (int) Math.pow(2, exponent) * BASE_SIZE * ONE_KB;
    }

    @Test
    public void testOnlyOneServerCallIsMadeWhenTheConfIsTrue() throws Exception {
        testNumBackendCalls(true);
    }

    @Test
    public void testMultipleServerCallsAreMadeWhenTheConfIsFalse() throws Exception {
        testNumBackendCalls(false);
    }

    private void testNumBackendCalls(boolean optimizeFooterRead) throws Exception {
        int fileIdx = 0;
        for (int i = 0; i <= 4; i++) {
            for (int j = 0; j <= 2; j++) {
                int fileSize = calculateSize(i);
                int footerReadBufferSize = calculateSize(j);
                final AzureBlobFileSystem fs = getFileSystem(optimizeFooterRead, fileSize);
                Path testFilePath = createPathAndFileWithContent(fs, fileIdx++, fileSize);
                
                int length = AbfsInputStream.FOOTER_SIZE;
                FutureDataInputStreamBuilder builder = getParameterizedBuilder(testFilePath, fs, footerReadBufferSize);
                
                try (FSDataInputStream iStream = builder.build().get()) {
                    verifyConfigValueInStream(iStream, footerReadBufferSize);
                    byte[] buffer = new byte[length];

                    Map<String, Long> metricMap = getInstrumentationMap(fs);
                    long requestsMadeBeforeTest = metricMap.get(CONNECTIONS_MADE.getStatName());

                    iStream.seek(fileSize - 8);
                    iStream.read(buffer, 0, length);

                    iStream.seek(fileSize - (TEN * ONE_KB));
                    iStream.read(buffer, 0, length);

                    iStream.seek(fileSize - (TWENTY * ONE_KB));
                    iStream.read(buffer, 0, length);

                    metricMap = getInstrumentationMap(fs);
                    long requestsMadeAfterTest = metricMap.get(CONNECTIONS_MADE.getStatName());

                    long delta = requestsMadeAfterTest - requestsMadeBeforeTest;
                    assertEquals(optimizeFooterRead ? 1 : 3, delta);
                }
            }
        }
    }

    // ... (Remaining test methods omitted for brevity, applying same calculateSize refactoring)

    private void seekReadAndTest(final AzureBlobFileSystem fs,
                                 final Path testFilePath, final int seekPos, final int length,
                                 final byte[] fileContent, int footerReadBufferSize) throws Exception {
        AbfsConfiguration conf = getAbfsStore(fs).getAbfsConfiguration();
        long actualContentLength = fileContent.length;
        FutureDataInputStreamBuilder builder = getParameterizedBuilder(testFilePath, fs, footerReadBufferSize);
        
        try (FSDataInputStream iStream = builder.build().get()) {
            AbfsInputStream abfsInputStream = (AbfsInputStream) iStream.getWrappedStream();
            verifyConfigValueInStream(iStream, footerReadBufferSize);
            
            long readBufferSize = abfsInputStream.getBufferSize();
            seek(iStream, seekPos);
            
            byte[] buffer = new byte[length];
            long bytesRead = iStream.read(buffer, 0, length);

            long footerStart = max(0, actualContentLength - AbfsInputStream.FOOTER_SIZE);
            boolean optimizationOn = conf.optimizeFooterRead() && seekPos >= footerStart;

            long actualLength = (seekPos + length > actualContentLength) 
                                ? length - (seekPos + length - actualContentLength) 
                                : length;

            long expectedLimit;
            long expectedBCursor;
            long expectedFCursor;

            if (optimizationOn) {
                if (actualContentLength <= footerReadBufferSize) {
                    expectedLimit = actualContentLength;
                    expectedBCursor = seekPos + actualLength;
                } else {
                    long lastBlockStart = max(0, actualContentLength - footerReadBufferSize);
                    expectedLimit = footerReadBufferSize;
                    expectedBCursor = seekPos - lastBlockStart + actualLength;
                }
                expectedFCursor = actualContentLength;
            } else {
                if (seekPos + readBufferSize < actualContentLength) {
                    expectedLimit = readBufferSize;
                    expectedFCursor = readBufferSize;
                } else {
                    expectedLimit = actualContentLength - seekPos;
                    expectedFCursor = min(seekPos + readBufferSize, actualContentLength);
                }
                expectedBCursor = actualLength;
            }

            assertEquals(expectedFCursor, abfsInputStream.getFCursor());
            assertEquals(expectedLimit, abfsInputStream.getLimit());
            assertEquals(expectedBCursor, abfsInputStream.getBCursor());
            assertEquals(actualLength, bytesRead);
            
            assertContentReadCorrectly(fileContent, seekPos, (int) actualLength, buffer, testFilePath);
            
            int from = optimizationOn ? (int) max(0, actualContentLength - footerReadBufferSize) : seekPos;
            assertContentReadCorrectly(fileContent, from, (int) abfsInputStream.getLimit(),
                    abfsInputStream.getBuffer(), testFilePath);
        }
    }
    
    // ... (Remaining methods)
}