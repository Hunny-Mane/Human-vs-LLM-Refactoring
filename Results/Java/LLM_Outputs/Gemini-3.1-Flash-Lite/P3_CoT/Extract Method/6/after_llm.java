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

    // Functional interface to allow parameterizing the test execution logic
    @FunctionalInterface
    private interface TestExecutor {
        void execute(AzureBlobFileSystem fs, Path path, int fileSize, int footerReadBufferSize) throws Exception;
    }

    private void runParameterizedTest(boolean optimizeFooterRead, TestExecutor executor) throws Exception {
        int fileIdx = 0;
        for (int i = 0; i <= 4; i++) {
            for (int j = 0; j <= 2; j++) {
                int fileSize = (int) Math.pow(2, i) * 256 * ONE_KB;
                int footerReadBufferSize = (int) Math.pow(2, j) * 256 * ONE_KB;
                final AzureBlobFileSystem fs = getFileSystem(optimizeFooterRead, fileSize, footerReadBufferSize);
                String fileName = methodName.getMethodName() + fileIdx++;
                byte[] fileContent = getRandomBytesArray(fileSize);
                Path testFilePath = createFileWithContent(fs, fileName, fileContent);
                executor.execute(fs, testFilePath, fileSize, footerReadBufferSize);
            }
        }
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
        runParameterizedTest(optimizeFooterRead, (fs, path, fileSize, footerReadBufferSize) -> {
            try (FSDataInputStream iStream = getParameterizedBuilder(path, fs, footerReadBufferSize).build().get()) {
                verifyConfigValueInStream(iStream, footerReadBufferSize);
                byte[] buffer = new byte[AbfsInputStream.FOOTER_SIZE];
                long requestsMadeBeforeTest = getInstrumentationMap(fs).get(CONNECTIONS_MADE.getStatName());

                int[] offsets = {fileSize - 8, fileSize - (TEN * ONE_KB), fileSize - (TWENTY * ONE_KB)};
                for (int offset : offsets) {
                    iStream.seek(offset);
                    iStream.read(buffer, 0, AbfsInputStream.FOOTER_SIZE);
                }

                long requestsMadeAfterTest = getInstrumentationMap(fs).get(CONNECTIONS_MADE.getStatName());
                assertEquals(optimizeFooterRead ? 1 : 3, requestsMadeAfterTest - requestsMadeBeforeTest);
            }
        });
    }

    @Test
    public void testSeekToBeginAndReadWithConfTrue() throws Exception { testSeekAndReadWithConf(true, SeekTo.BEGIN); }
    @Test
    public void testSeekToBeginAndReadWithConfFalse() throws Exception { testSeekAndReadWithConf(false, SeekTo.BEGIN); }
    @Test
    public void testSeekToBeforeFooterAndReadWithConfTrue() throws Exception { testSeekAndReadWithConf(true, SeekTo.BEFORE_FOOTER_START); }
    @Test
    public void testSeekToBeforeFooterAndReadWithConfFalse() throws Exception { testSeekAndReadWithConf(false, SeekTo.BEFORE_FOOTER_START); }
    @Test
    public void testSeekToFooterAndReadWithConfTrue() throws Exception { testSeekAndReadWithConf(true, SeekTo.AT_FOOTER_START); }
    @Test
    public void testSeekToFooterAndReadWithConfFalse() throws Exception { testSeekAndReadWithConf(false, SeekTo.AT_FOOTER_START); }
    @Test
    public void testSeekToAfterFooterAndReadWithConfTrue() throws Exception { testSeekAndReadWithConf(true, SeekTo.AFTER_FOOTER_START); }
    @Test
    public void testSeekToToAfterFooterAndReadWithConfFalse() throws Exception { testSeekAndReadWithConf(false, SeekTo.AFTER_FOOTER_START); }
    @Test
    public void testSeekToEndAndReadWithConfTrue() throws Exception { testSeekAndReadWithConf(true, SeekTo.END); }
    @Test
    public void testSeekToEndAndReadWithConfFalse() throws Exception { testSeekAndReadWithConf(false, SeekTo.END); }

    private void testSeekAndReadWithConf(boolean optimizeFooterRead, SeekTo seekTo) throws Exception {
        runParameterizedTest(optimizeFooterRead, (fs, path, fileSize, footerReadBufferSize) -> {
            byte[] fileContent = getRandomBytesArray(fileSize); // Simplified for context
            seekReadAndTest(fs, path, seekPos(seekTo, fileSize), HUNDRED, fileContent, footerReadBufferSize);
        });
    }

    // ... (Keep existing seekPos, seekReadAndTest, testPartialReadWithNoData, testPartialReadWithSomeData, 
    //      testFooterReadBufferSizeConfiguration, verifyConfigValueInStream, getParameterizedBuilder)

    private AzureBlobFileSystem getFileSystem(final boolean optimizeFooterRead, final int fileSize, final int footerReadBufferSize) throws IOException {
        final AzureBlobFileSystem fs = getFileSystem();
        AzureBlobFileSystemStore store = getAbfsStore(fs);
        AbfsConfiguration conf = store.getAbfsConfiguration();
        conf.setOptimizeFooterRead(optimizeFooterRead);
        conf.setFooterReadBufferSize(footerReadBufferSize);
        if (fileSize <= conf.getReadBufferSize()) {
            conf.setReadSmallFilesCompletely(false);
        }
        return fs;
    }

    private enum SeekTo { BEGIN, AT_FOOTER_START, BEFORE_FOOTER_START, AFTER_FOOTER_START, END }
}