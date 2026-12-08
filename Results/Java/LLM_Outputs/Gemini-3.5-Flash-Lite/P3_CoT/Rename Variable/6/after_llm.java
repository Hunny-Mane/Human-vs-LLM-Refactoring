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

    private static final int TEN_KB_MULTIPLIER = 10;
    private static final int TWENTY_KB_MULTIPLIER = 20;

    public ITestAbfsInputStreamReadFooter() throws Exception {
    }

    @Test
    public void testOnlyOneServerCallIsMadeWhenTheConfIsTrue() throws Exception {
        testNumBackendCalls(true);
    }

    @Test
    public void testMultipleServerCallsAreMadeWhenTheConfIsFalse()
            throws Exception {
        testNumBackendCalls(false);
    }

    private void testNumBackendCalls(boolean optimizeFooterRead)
            throws Exception {
        int fileIndex = 0;
        for (int fileSizeMultiplier = 0; fileSizeMultiplier <= 4; fileSizeMultiplier++) {
            for (int bufferSizeMultiplier = 0; bufferSizeMultiplier <= 2; bufferSizeMultiplier++) {
                int fileSize = (int) Math.pow(2, fileSizeMultiplier) * 256 * ONE_KB;
                int footerReadBufferSize = (int) Math.pow(2, bufferSizeMultiplier) * 256 * ONE_KB;
                final AzureBlobFileSystem azureBlobFileSystem = getFileSystem(
                        optimizeFooterRead, fileSize);
                Path testFilePath = createPathAndFileWithContent(
                        azureBlobFileSystem, fileIndex++, fileSize);
                int length = AbfsInputStream.FOOTER_SIZE;
                FutureDataInputStreamBuilder inputStreamBuilder = getParameterizedBuilder(
                        testFilePath, azureBlobFileSystem, footerReadBufferSize);
                try (FSDataInputStream fsDataInputStream = inputStreamBuilder.build().get()) {
                    verifyConfigValueInStream(fsDataInputStream, footerReadBufferSize);
                    byte[] readBuffer = new byte[length];

                    Map<String, Long> metricMap = getInstrumentationMap(azureBlobFileSystem);
                    long requestsMadeBeforeTest = metricMap
                            .get(CONNECTIONS_MADE.getStatName());

                    fsDataInputStream.seek(fileSize - 8);
                    fsDataInputStream.read(readBuffer, 0, length);

                    fsDataInputStream.seek(fileSize - (TEN_KB_MULTIPLIER * ONE_KB));
                    fsDataInputStream.read(readBuffer, 0, length);

                    fsDataInputStream.seek(fileSize - (TWENTY_KB_MULTIPLIER * ONE_KB));
                    fsDataInputStream.read(readBuffer, 0, length);

                    metricMap = getInstrumentationMap(azureBlobFileSystem);
                    long requestsMadeAfterTest = metricMap
                            .get(CONNECTIONS_MADE.getStatName());

                    if (optimizeFooterRead) {
                        assertEquals(1,
                                requestsMadeAfterTest - requestsMadeBeforeTest);
                    } else {
                        assertEquals(3,
                                requestsMadeAfterTest - requestsMadeBeforeTest);
                    }
                }
            }
        }
    }

    @Test
    public void testSeekToBeginAndReadWithConfTrue() throws Exception {
        testSeekAndReadWithConf(true, SeekTo.BEGIN);
    }

    @Test
    public void testSeekToBeginAndReadWithConfFalse() throws Exception {
        testSeekAndReadWithConf(false, SeekTo.BEGIN);
    }

    @Test
    public void testSeekToBeforeFooterAndReadWithConfTrue() throws Exception {
        testSeekAndReadWithConf(true, SeekTo.BEFORE_FOOTER_START);
    }

    @Test
    public void testSeekToBeforeFooterAndReadWithConfFalse() throws Exception {
        testSeekAndReadWithConf(false, SeekTo.BEFORE_FOOTER_START);
    }

    @Test
    public void testSeekToFooterAndReadWithConfTrue() throws Exception {
        testSeekAndReadWithConf(true, SeekTo.AT_FOOTER_START);
    }

    @Test
    public void testSeekToFooterAndReadWithConfFalse() throws Exception {
        testSeekAndReadWithConf(false, SeekTo.AT_FOOTER_START);
    }

    @Test
    public void testSeekToAfterFooterAndReadWithConfTrue() throws Exception {
        testSeekAndReadWithConf(true, SeekTo.AFTER_FOOTER_START);
    }

    @Test
    public void testSeekToToAfterFooterAndReadWithConfFalse() throws Exception {
        testSeekAndReadWithConf(false, SeekTo.AFTER_FOOTER_START);
    }

    @Test
    public void testSeekToEndAndReadWithConfTrue() throws Exception {
        testSeekAndReadWithConf(true, SeekTo.END);
    }

    @Test
    public void testSeekToEndAndReadWithConfFalse() throws Exception {
        testSeekAndReadWithConf(false, SeekTo.END);
    }

    private void testSeekAndReadWithConf(boolean optimizeFooterRead,
                                         SeekTo seekTo) throws Exception {
        // Running the test for file sizes ranging from 256 KB to 4 MB with
        // Footer Read Buffer size ranging from 256 KB to 1 MB
        // This will cover files less than footer read buffer size,
        // Files between footer read buffer and read buffer size
        // Files bigger than read buffer size
        int fileIndex = 0;
        for (int fileSizeMultiplier = 0; fileSizeMultiplier <= 4; fileSizeMultiplier++) {
            for (int bufferSizeMultiplier = 0; bufferSizeMultiplier <= 2; bufferSizeMultiplier++) {
                int fileSize = (int) Math.pow(2, fileSizeMultiplier) * 256 * ONE_KB;
                int footerReadBufferSize = (int) Math.pow(2, bufferSizeMultiplier) * 256 * ONE_KB;
                final AzureBlobFileSystem azureBlobFileSystem = getFileSystem(
                        optimizeFooterRead, fileSize);
                String fileName = methodName.getMethodName() + fileIndex++;
                byte[] fileContent = getRandomBytesArray(fileSize);
                Path testFilePath = createFileWithContent(azureBlobFileSystem, fileName, fileContent);
                seekReadAndTest(azureBlobFileSystem, testFilePath, seekPos(seekTo, fileSize), HUNDRED,
                        fileContent, footerReadBufferSize);
            }
        }
    }

    private int seekPos(SeekTo seekTo, int fileSize) {
        if (seekTo == SeekTo.BEGIN) {
            return 0;
        }
        if (seekTo == SeekTo.BEFORE_FOOTER_START) {
            return fileSize - AbfsInputStream.FOOTER_SIZE - 1;
        }
        if (seekTo == SeekTo.AT_FOOTER_START) {
            return fileSize - AbfsInputStream.FOOTER_SIZE;
        }
        if (seekTo == SeekTo.END) {
            return fileSize - 1;
        }
        //seekTo == SeekTo.AFTER_FOOTER_START
        return fileSize - AbfsInputStream.FOOTER_SIZE + 1;
    }

    private void seekReadAndTest(final AzureBlobFileSystem azureBlobFileSystem,
                                 final Path testFilePath, final int seekPosition, final int length,
                                 final byte[] fileContent, int footerReadBufferSize) throws Exception {
        AbfsConfiguration abfsConfiguration = getAbfsStore(azureBlobFileSystem).getAbfsConfiguration();
        long actualContentLength = fileContent.length;
        FutureDataInputStreamBuilder inputStreamBuilder = getParameterizedBuilder(
                testFilePath, azureBlobFileSystem, footerReadBufferSize);
        try (FSDataInputStream fsDataInputStream = inputStreamBuilder.build().get()) {
            AbfsInputStream abfsInputStream = (AbfsInputStream) fsDataInputStream.getWrappedStream();
            verifyConfigValueInStream(fsDataInputStream, footerReadBufferSize);
            long bufferSize = abfsInputStream.getBufferSize();
            seek(fsDataInputStream, seekPosition);
            byte[] readBuffer = new byte[length];
            long bytesRead = fsDataInputStream.read(readBuffer, 0, length);

            long footerStart = max(0,
                    actualContentLength - AbfsInputStream.FOOTER_SIZE);
            boolean optimizationOn =
                    abfsConfiguration.optimizeFooterRead() && seekPosition >= footerStart;

            long actualLength = length;
            if (seekPosition + length > actualContentLength) {
                long delta = seekPosition + length - actualContentLength;
                actualLength = length - delta;
            }
            long expectedLimit;
            long expectedBCursor;
            long expectedFCursor;
            if (optimizationOn) {
                if (actualContentLength <= footerReadBufferSize) {
                    expectedLimit = actualContentLength;
                    expectedBCursor = seekPosition + actualLength;
                } else {
                    expectedLimit = footerReadBufferSize;
                    long lastBlockStart = max(0, actualContentLength - footerReadBufferSize);
                    expectedBCursor = seekPosition - lastBlockStart + actualLength;
                }
                expectedFCursor = actualContentLength;
            } else {
                if (seekPosition + bufferSize < actualContentLength) {
                    expectedLimit = bufferSize;
                    expectedFCursor = bufferSize;
                } else {
                    expectedLimit = actualContentLength - seekPosition;
                    expectedFCursor = min(seekPosition + bufferSize, actualContentLength);
                }
                expectedBCursor = actualLength;
            }

            assertEquals(expectedFCursor, abfsInputStream.getFCursor());
            assertEquals(expectedFCursor, abfsInputStream.getFCursorAfterLastRead());
            assertEquals(expectedLimit, abfsInputStream.getLimit());
            assertEquals(expectedBCursor, abfsInputStream.getBCursor());
            assertEquals(actualLength, bytesRead);
            //  Verify user-content read
            assertContentReadCorrectly(fileContent, seekPosition, (int) actualLength, readBuffer, testFilePath);
            //  Verify data read to AbfsInputStream buffer
            int fromPosition = seekPosition;
            if (optimizationOn) {
                fromPosition = (int) max(0, actualContentLength - footerReadBufferSize);
            }
            assertContentReadCorrectly(fileContent, fromPosition, (int) abfsInputStream.getLimit(),
                    abfsInputStream.getBuffer(), testFilePath);
        }
    }

    @Test
    public void testPartialReadWithNoData() throws Exception {
        int fileIndex = 0;
        for (int fileSizeMultiplier = 0; fileSizeMultiplier <= 4; fileSizeMultiplier++) {
            for (int bufferSizeMultiplier = 0; bufferSizeMultiplier <= 2; bufferSizeMultiplier++) {
                int fileSize = (int) Math.pow(2, fileSizeMultiplier) * 256 * ONE_KB;
                int footerReadBufferSize = (int) Math.pow(2, bufferSizeMultiplier) * 256 * ONE_KB;
                final AzureBlobFileSystem azureBlobFileSystem = getFileSystem(
                        true, fileSize, footerReadBufferSize);
                String fileName = methodName.getMethodName() + fileIndex++;
                byte[] fileContent = getRandomBytesArray(fileSize);
                Path testFilePath = createFileWithContent(azureBlobFileSystem, fileName, fileContent);
                testPartialReadWithNoData(azureBlobFileSystem, testFilePath,
                        fileSize - AbfsInputStream.FOOTER_SIZE, AbfsInputStream.FOOTER_SIZE,
                        fileContent, footerReadBufferSize);
            }
        }
    }

    private void testPartialReadWithNoData(final FileSystem fileSystem,
                                           final Path testFilePath, final int seekPosition, final int length,
                                           final byte[] fileContent, int footerReadBufferSize) throws IOException {
        FSDataInputStream fsDataInputStream = fileSystem.open(testFilePath);
        try {
            AbfsInputStream abfsInputStream = (AbfsInputStream) fsDataInputStream
                    .getWrappedStream();
            Assertions.assertThat(abfsInputStream.getFooterReadBufferSize())
                    .describedAs("Footer Read Buffer Size Should be same as what set in builder")
                    .isEqualTo(footerReadBufferSize);
            abfsInputStream = spy(abfsInputStream);
            doReturn(10).doReturn(10).doCallRealMethod().when(abfsInputStream)
                    .readRemote(anyLong(), any(), anyInt(), anyInt(),
                            any(TracingContext.class));

            fsDataInputStream = new FSDataInputStream(abfsInputStream);
            seek(fsDataInputStream, seekPosition);

            byte[] readBuffer = new byte[length];
            int bytesRead = fsDataInputStream.read(readBuffer, 0, length);
            assertEquals(length, bytesRead);
            assertContentReadCorrectly(fileContent, seekPosition, length, readBuffer, testFilePath);
            assertEquals(fileContent.length, abfsInputStream.getFCursor());
            assertEquals(length, abfsInputStream.getBCursor());
            assertTrue(abfsInputStream.getLimit() >= length);
        } finally {
            fsDataInputStream.close();
        }
    }

    @Test
    public void testPartialReadWithSomeData() throws Exception {
        for (int fileSizeMultiplier = 0; fileSizeMultiplier <= 4; fileSizeMultiplier++) {
            for (int bufferSizeMultiplier = 0; bufferSizeMultiplier <= 2; bufferSizeMultiplier++) {
                int fileSize = (int) Math.pow(2, fileSizeMultiplier) * 256 * ONE_KB;
                int footerReadBufferSize = (int) Math.pow(2, bufferSizeMultiplier) * 256 * ONE_KB;
                final AzureBlobFileSystem azureBlobFileSystem = getFileSystem(true,
                        fileSize, footerReadBufferSize);
                String fileName = methodName.getMethodName() + fileSizeMultiplier;
                byte[] fileContent = getRandomBytesArray(fileSize);
                Path testFilePath = createFileWithContent(azureBlobFileSystem, fileName, fileContent);
                testPartialReadWithSomeData(azureBlobFileSystem, testFilePath,
                        fileSize - AbfsInputStream.FOOTER_SIZE, AbfsInputStream.FOOTER_SIZE,
                        fileContent, footerReadBufferSize);
            }
        }
    }

    private void testPartialReadWithSomeData(final FileSystem fileSystem,
                                             final Path testFilePath, final int seekPosition, final int length,
                                             final byte[] fileContent, final int footerReadBufferSize) throws IOException {
        FSDataInputStream fsDataInputStream = fileSystem.open(testFilePath);
        try {
            verifyConfigValueInStream(fsDataInputStream, footerReadBufferSize);
            AbfsInputStream abfsInputStream = spy((AbfsInputStream) fsDataInputStream
                    .getWrappedStream());
            //  first readRemote, will return first 10 bytes
            //  second readRemote returns data till the last 2 bytes
            int someDataLength = 2;
            int secondReturnSize =
                    min(fileContent.length, abfsInputStream.getFooterReadBufferSize()) - 10
                            - someDataLength;
            doReturn(10).doReturn(secondReturnSize).doCallRealMethod()
                    .when(abfsInputStream)
                    .readRemote(anyLong(), any(), anyInt(), anyInt(),
                            any(TracingContext.class));

            fsDataInputStream = new FSDataInputStream(abfsInputStream);
            seek(fsDataInputStream, seekPosition);

            byte[] readBuffer = new byte[length];
            int bytesRead = fsDataInputStream.read(readBuffer, 0, length);
            assertEquals(length, bytesRead);
            assertEquals(fileContent.length, abfsInputStream.getFCursor());
            //  someDataLength(2), because in the do-while loop in read, the 2nd loop
            //  will go to readoneblock and that resets the bCursor to 0 as
            //  bCursor == limit finally when the 2 bytes are read bCursor and limit
            //  will be at someDataLength(2)
            assertEquals(someDataLength, abfsInputStream.getBCursor());
            assertEquals(someDataLength, abfsInputStream.getLimit());
        } finally {
            fsDataInputStream.close();
        }
    }

    @Test
    public void testFooterReadBufferSizeConfiguration() throws Exception {
        Configuration config = new Configuration(this.getRawConfiguration());
        config.unset(AZURE_FOOTER_READ_BUFFER_SIZE);
        try (AzureBlobFileSystem azureBlobFileSystem = (AzureBlobFileSystem) FileSystem.newInstance(config)){
            Path testFilePath = createPathAndFileWithContent(azureBlobFileSystem, 0, ONE_KB);
            final int footerReadBufferSizeConfig = 4 * ONE_KB;
            final int footerReadBufferSizeBuilder = 5 * ONE_KB;

            // Verify that default value is used if nothing is set explicitly
            FSDataInputStream fsDataInputStream = azureBlobFileSystem.open(testFilePath);
            verifyConfigValueInStream(fsDataInputStream, DEFAULT_FOOTER_READ_BUFFER_SIZE);

            // Verify that value set in config is used if builder is not used
            getAbfsStore(azureBlobFileSystem).getAbfsConfiguration()
                    .setFooterReadBufferSize(footerReadBufferSizeConfig);
            fsDataInputStream = azureBlobFileSystem.open(testFilePath);
            verifyConfigValueInStream(fsDataInputStream, footerReadBufferSizeConfig);

            // Verify that when builder is used value set in parameters is used
            getAbfsStore(azureBlobFileSystem).getAbfsConfiguration().unset(AZURE_FOOTER_READ_BUFFER_SIZE);
            FutureDataInputStreamBuilder inputStreamBuilder = azureBlobFileSystem.openFile(testFilePath);
            inputStreamBuilder.opt(AZURE_FOOTER_READ_BUFFER_SIZE,
                    footerReadBufferSizeBuilder);
            fsDataInputStream = inputStreamBuilder.build().get();
            verifyConfigValueInStream(fsDataInputStream, footerReadBufferSizeBuilder);

            // Verify that when builder is used value set in parameters is used
            // even if config is set
            getAbfsStore(azureBlobFileSystem).getAbfsConfiguration()
                    .setFooterReadBufferSize(footerReadBufferSizeConfig);
            fsDataInputStream = inputStreamBuilder.build().get();
            verifyConfigValueInStream(fsDataInputStream, footerReadBufferSizeBuilder);

            // Verify that when the builder is used and parameter in builder is not set,
            // the value set in configuration is used
            getAbfsStore(azureBlobFileSystem).getAbfsConfiguration()
                    .setFooterReadBufferSize(footerReadBufferSizeConfig);
            inputStreamBuilder = azureBlobFileSystem.openFile(testFilePath);
            fsDataInputStream = inputStreamBuilder.build().get();
            verifyConfigValueInStream(fsDataInputStream, footerReadBufferSizeConfig);
        }
    }

    private void verifyConfigValueInStream(final FSDataInputStream inputStream,
                                           final int expectedValue) {
        AbfsInputStream stream = (AbfsInputStream) inputStream.getWrappedStream();
        Assertions.assertThat(stream.getFooterReadBufferSize())
                .describedAs(
                        "Footer Read Buffer Size Value Is Not As Expected")
                .isEqualTo(expectedValue);
    }

    private Path createPathAndFileWithContent(final AzureBlobFileSystem azureBlobFileSystem,
                                              final int fileIndex, final int fileSize) throws Exception {
        String fileName = methodName.getMethodName() + fileIndex;
        byte[] fileContent = getRandomBytesArray(fileSize);
        return createFileWithContent(azureBlobFileSystem, fileName, fileContent);
    }

    private FutureDataInputStreamBuilder getParameterizedBuilder(final Path path,
                                                                 final AzureBlobFileSystem azureBlobFileSystem, int footerReadBufferSize) throws Exception {
        FutureDataInputStreamBuilder inputStreamBuilder = azureBlobFileSystem.openFile(path);
        inputStreamBuilder.opt(AZURE_FOOTER_READ_BUFFER_SIZE,
                footerReadBufferSize);
        return inputStreamBuilder;
    }

    private AzureBlobFileSystem getFileSystem(final boolean optimizeFooterRead,
                                              final int fileSize) throws IOException {
        final AzureBlobFileSystem azureBlobFileSystem = getFileSystem();
        AzureBlobFileSystemStore store = getAbfsStore(azureBlobFileSystem);
        store.getAbfsConfiguration().setOptimizeFooterRead(optimizeFooterRead);
        if (fileSize <= store.getAbfsConfiguration().getReadBufferSize()) {
            store.getAbfsConfiguration().setReadSmallFilesCompletely(false);
        }
        return azureBlobFileSystem;
    }

    private AzureBlobFileSystem getFileSystem(final boolean optimizeFooterRead,
                                              final int fileSize, final int footerReadBufferSize) throws IOException {
        final AzureBlobFileSystem azureBlobFileSystem = getFileSystem();
        AzureBlobFileSystemStore store = getAbfsStore(azureBlobFileSystem);
        store.getAbfsConfiguration().setOptimizeFooterRead(optimizeFooterRead);
        store.getAbfsConfiguration().setFooterReadBufferSize(footerReadBufferSize);
        if (fileSize <= store.getAbfsConfiguration().getReadBufferSize()) {
            store.getAbfsConfiguration().setReadSmallFilesCompletely(false);
        }
        return azureBlobFileSystem;
    }

    private enum SeekTo {
        BEGIN, AT_FOOTER_START, BEFORE_FOOTER_START, AFTER_FOOTER_START, END
    }
}