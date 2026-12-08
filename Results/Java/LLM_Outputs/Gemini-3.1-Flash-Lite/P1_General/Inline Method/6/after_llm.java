package org.apache.hadoop.fs.azurebfs;

import java.io.IOException;
import java.util.EnumSet;

import org.junit.Assume;
import org.junit.Test;

import org.apache.hadoop.fs.Path;
import org.apache.hadoop.fs.XAttrSetFlag;
import org.apache.hadoop.fs.azurebfs.constants.FSOperationType;
import org.apache.hadoop.fs.azurebfs.utils.TracingHeaderValidator;

import static org.apache.hadoop.test.LambdaTestUtils.intercept;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertNull;

/**
 * Test attribute operations.
 */
public class ITestAzureBlobFileSystemAttributes extends AbstractAbfsIntegrationTest {
    private static final EnumSet<XAttrSetFlag> CREATE_FLAG = EnumSet.of(XAttrSetFlag.CREATE);
    private static final EnumSet<XAttrSetFlag> REPLACE_FLAG = EnumSet.of(XAttrSetFlag.REPLACE);

    public ITestAzureBlobFileSystemAttributes() throws Exception {
        super();
    }

    @Test
    public void testSetGetXAttr() throws Exception {
        AzureBlobFileSystem fs = getFileSystem();
        AbfsConfiguration conf = fs.getAbfsStore().getAbfsConfiguration();
        testGetSetXAttrHelper(fs, conf);
    }

    @Test
    public void testSetGetXAttrCreateReplace() throws Exception {
        AzureBlobFileSystem fs = getFileSystem();
        Assume.assumeTrue(getIsNamespaceEnabled(fs));
        byte[] attributeValue = fs.getAbfsStore().encodeAttribute("one");
        String attributeName = "user.someAttribute";
        Path testFile = path("createReplaceXAttr");

        touch(testFile);
        fs.setXAttr(testFile, attributeName, attributeValue, CREATE_FLAG);
        assertArrayEquals(attributeValue, fs.getXAttr(testFile, attributeName));

        intercept(IOException.class, () -> fs.setXAttr(testFile, attributeName, attributeValue, CREATE_FLAG));
    }

    @Test
    public void testSetGetXAttrReplace() throws Exception {
        AzureBlobFileSystem fs = getFileSystem();
        Assume.assumeTrue(getIsNamespaceEnabled(fs));
        byte[] attributeValue1 = fs.getAbfsStore().encodeAttribute("one");
        byte[] attributeValue2 = fs.getAbfsStore().encodeAttribute("two");
        String attributeName = "user.someAttribute";
        Path testFile = path("replaceXAttr");

        touch(testFile);
        intercept(IOException.class, () -> fs.setXAttr(testFile, attributeName, attributeValue1, REPLACE_FLAG));

        fs.setXAttr(testFile, attributeName, attributeValue1, CREATE_FLAG);
        fs.setXAttr(testFile, attributeName, attributeValue2, REPLACE_FLAG);
        assertArrayEquals(attributeValue2, fs.getXAttr(testFile, attributeName));
    }

    private void testGetSetXAttrHelper(final AzureBlobFileSystem fs, final AbfsConfiguration conf) throws IOException {
        Assume.assumeTrue(getIsNamespaceEnabled(fs));

        byte[] attributeValue1 = fs.getAbfsStore().encodeAttribute("hi");
        byte[] attributeValue2 = fs.getAbfsStore().encodeAttribute("你好");
        String attributeName1 = "user.asciiAttribute";
        String attributeName2 = "user.unicodeAttribute";
        Path testFile = path("setGetXAttr");

        touch(testFile);
        assertNull(fs.getXAttr(testFile, attributeName1));

        fs.registerListener(
                new TracingHeaderValidator(conf.getClientCorrelationId(),
                        fs.getFileSystemId(), FSOperationType.SET_ATTR, true, 0));
        fs.setXAttr(testFile, attributeName1, attributeValue1);
        fs.setListenerOperation(FSOperationType.GET_ATTR);
        assertArrayEquals(attributeValue1, fs.getXAttr(testFile, attributeName1));
        fs.registerListener(null);

        fs.setXAttr(testFile, attributeName2, attributeValue2);
        assertArrayEquals(attributeValue1, fs.getXAttr(testFile, attributeName1));
        assertArrayEquals(attributeValue2, fs.getXAttr(testFile, attributeName2));
    }
}