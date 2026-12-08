package org.apache.hadoop.hdfs.server.federation.router;

import static org.apache.hadoop.hdfs.server.federation.FederationTestUtils.createNamenodeReport;
import static org.apache.hadoop.hdfs.server.federation.store.FederationStateStoreTestUtils.synchronizeRecords;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.lang.reflect.Field;
import java.security.PrivilegedExceptionAction;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.ha.HAServiceProtocol.HAServiceState;
import org.apache.hadoop.hdfs.protocol.HdfsFileStatus;
import org.apache.hadoop.hdfs.server.federation.MiniRouterDFSCluster.RouterContext;
import org.apache.hadoop.hdfs.server.federation.RouterConfigBuilder;
import org.apache.hadoop.hdfs.server.federation.StateStoreDFSCluster;
import org.apache.hadoop.hdfs.server.federation.resolver.ActiveNamenodeResolver;
import org.apache.hadoop.hdfs.server.federation.resolver.MountTableManager;
import org.apache.hadoop.hdfs.server.federation.resolver.RemoteLocation;
import org.apache.hadoop.hdfs.server.federation.resolver.order.DestinationOrder;
import org.apache.hadoop.hdfs.server.federation.store.StateStoreService;
import org.apache.hadoop.hdfs.server.federation.store.impl.DisabledNameserviceStoreImpl;
import org.apache.hadoop.hdfs.server.federation.store.impl.MountTableStoreImpl;
import org.apache.hadoop.hdfs.server.federation.store.protocol.AddMountTableEntryRequest;
import org.apache.hadoop.hdfs.server.federation.store.protocol.AddMountTableEntryResponse;
import org.apache.hadoop.hdfs.server.federation.store.protocol.DisableNameserviceRequest;
import org.apache.hadoop.hdfs.server.federation.store.protocol.DisableNameserviceResponse;
import org.apache.hadoop.hdfs.server.federation.store.protocol.EnableNameserviceRequest;
import org.apache.hadoop.hdfs.server.federation.store.protocol.EnableNameserviceResponse;
import org.apache.hadoop.hdfs.server.federation.store.protocol.GetDisabledNameservicesRequest;
import org.apache.hadoop.hdfs.server.federation.store.protocol.GetDisabledNameservicesResponse;
import org.apache.hadoop.hdfs.server.federation.store.protocol.GetMountTableEntriesRequest;
import org.apache.hadoop.hdfs.server.federation.store.protocol.GetMountTableEntriesResponse;
import org.apache.hadoop.hdfs.server.federation.store.protocol.RemoveMountTableEntryRequest;
import org.apache.hadoop.hdfs.server.federation.store.protocol.RemoveMountTableEntryResponse;
import org.apache.hadoop.hdfs.server.federation.store.protocol.UpdateMountTableEntryRequest;
import org.apache.hadoop.hdfs.server.federation.store.records.MountTable;
import org.apache.hadoop.security.UserGroupInformation;
import org.apache.hadoop.test.LambdaTestUtils;
import org.apache.hadoop.util.Lists;
import org.apache.hadoop.util.Time;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.internal.util.reflection.FieldSetter;

/**
 * The administrator interface of the {@link Router} implemented by
 * {@link RouterAdminServer}.
 */
public class TestRouterAdmin {

    private static StateStoreDFSCluster cluster;
    private static RouterContext routerContext;
    public static final String RPC_BEAN = "Hadoop:service=Router,name=FederationRPC";
    private static List<MountTable> mockMountTable;
    private static StateStoreService stateStore;
    private static RouterRpcClient mockRpcClient;

    @BeforeClass
    public static void globalSetUp() throws Exception {
        cluster = new StateStoreDFSCluster(false, 1);
        Configuration conf = new RouterConfigBuilder()
                .stateStore()
                .admin()
                .rpc()
                .build();
        conf.setBoolean(RBFConfigKeys.DFS_ROUTER_ADMIN_MOUNT_CHECK_ENABLE, true);
        cluster.addRouterOverrides(conf);
        cluster.startRouters();
        routerContext = cluster.getRandomRouter();
        mockMountTable = cluster.generateMockMountTable();
        Router router = routerContext.getRouter();
        stateStore = router.getStateStore();

        ActiveNamenodeResolver membership = router.getNamenodeResolver();
        membership.registerNamenode(createNamenodeReport("ns0", "nn1", HAServiceState.ACTIVE));
        membership.registerNamenode(createNamenodeReport("ns1", "nn1", HAServiceState.ACTIVE));
        stateStore.refreshCaches(true);

        setUpMocks();
    }

    private static void setUpMocks() throws IOException, NoSuchFieldException {
        RouterRpcServer spyRpcServer = Mockito.spy(routerContext.getRouter().createRpcServer());
        Field rpcServerField = Router.class.getDeclaredField("rpcServer");
        FieldSetter.setField(routerContext.getRouter(), rpcServerField, spyRpcServer);
        Mockito.doReturn(null).when(spyRpcServer).getFileInfo(Mockito.anyString());

        mockRpcClient = Mockito.spy(spyRpcServer.getRPCClient());
        FieldSetter.setField(spyRpcServer, RouterRpcServer.class.getDeclaredField("rpcClient"), mockRpcClient);
        
        setupMockConcurrentResponse("ns0", "/testdir");
        setupMockConcurrentResponse("ns1", "/");
    }

    private static void setupMockConcurrentResponse(String ns, String path) throws IOException {
        RemoteLocation loc = new RemoteLocation(ns, path, null);
        Map<RemoteLocation, HdfsFileStatus> response = new HashMap<>();
        response.put(loc, new HdfsFileStatus.Builder().build());
        Mockito.doReturn(response).when(mockRpcClient).invokeConcurrent(
                Mockito.eq(Lists.newArrayList(loc)),
                Mockito.any(RemoteMethod.class),
                Mockito.eq(false),
                Mockito.eq(false),
                Mockito.eq(HdfsFileStatus.class));
    }

    @AfterClass
    public static void tearDown() {
        cluster.stopRouter(routerContext);
    }

    @Before
    public void testSetup() throws Exception {
        assertTrue(synchronizeRecords(stateStore, mockMountTable, MountTable.class));
        routerContext.resetAdminClient();
    }

    @Test
    public void testAddMountTable() throws IOException {
        MountTable newEntry = MountTable.newInstance("/testpath", 
                Collections.singletonMap("ns0", "/testdir"), Time.now(), Time.now());

        RouterClient client = routerContext.getAdminClient();
        MountTableManager mountTable = client.getMountTableManager();

        assertEquals(mockMountTable.size(), getMountTableEntries(mountTable).size());

        AddMountTableEntryResponse addResponse = mountTable.addMountTableEntry(
                AddMountTableEntryRequest.newInstance(newEntry));
        assertTrue(addResponse.getStatus());

        assertEquals(mockMountTable.size() + 1, getMountTableEntries(mountTable).size());
    }

    @Test
    public void testAddDuplicateMountTable() throws IOException {
        MountTable newEntry = MountTable.newInstance("/testpath",
                Collections.singletonMap("ns0", "/testdir"), Time.now(), Time.now());

        RouterClient client = routerContext.getAdminClient();
        MountTableManager mountTable = client.getMountTableManager();

        mountTable.addMountTableEntry(AddMountTableEntryRequest.newInstance(newEntry));
        AddMountTableEntryResponse addResponse2 = mountTable.addMountTableEntry(
                AddMountTableEntryRequest.newInstance(newEntry));
        assertFalse(addResponse2.getStatus());
    }

    @Test
    public void testAddReadOnlyMountTable() throws IOException {
        MountTable newEntry = MountTable.newInstance("/readonly", 
                Collections.singletonMap("ns0", "/testdir"), Time.now(), Time.now());
        newEntry.setReadOnly(true);

        RouterClient client = routerContext.getAdminClient();
        MountTableManager mountTable = client.getMountTableManager();

        mountTable.addMountTableEntry(AddMountTableEntryRequest.newInstance(newEntry));

        MountTable record = getMountTableEntry("/readonly");
        assertEquals("/readonly", record.getSourcePath());
        assertTrue(record.isReadOnly());

        mountTable.removeMountTableEntry(RemoveMountTableEntryRequest.newInstance("/readonly"));
    }

    @Test
    public void testAddOrderMountTable() throws IOException {
        testAddOrderMountTable(DestinationOrder.HASH);
        testAddOrderMountTable(DestinationOrder.LOCAL);
        testAddOrderMountTable(DestinationOrder.RANDOM);
        testAddOrderMountTable(DestinationOrder.HASH_ALL);
    }

    private void testAddOrderMountTable(final DestinationOrder order) throws IOException {
        final String mnt = "/" + order;
        MountTable newEntry = MountTable.newInstance(mnt, 
                Collections.singletonMap("ns0", "/testdir"), Time.now(), Time.now());
        newEntry.setDestOrder(order);

        RouterClient client = routerContext.getAdminClient();
        MountTableManager mountTable = client.getMountTableManager();

        mountTable.addMountTableEntry(AddMountTableEntryRequest.newInstance(newEntry));

        MountTable record = getMountTableEntry(mnt);
        assertEquals(order, record.getDestOrder());

        mountTable.removeMountTableEntry(RemoveMountTableEntryRequest.newInstance(mnt));
    }

    @Test
    public void testRemoveMountTable() throws IOException {
        RouterClient client = routerContext.getAdminClient();
        MountTableManager mountTable = client.getMountTableManager();

        assertEquals(mockMountTable.size(), getMountTableEntries(mountTable).size());
        mountTable.removeMountTableEntry(RemoveMountTableEntryRequest.newInstance("/"));
        assertEquals(mockMountTable.size() - 1, getMountTableEntries(mountTable).size());
    }

    @Test
    public void testEditMountTable() throws IOException {
        RouterClient client = routerContext.getAdminClient();
        MountTableManager mountTable = client.getMountTableManager();

        MountTable updatedEntry = MountTable.newInstance("/", 
                Collections.singletonMap("ns1", "/"), Time.now(), Time.now());
        mountTable.updateMountTableEntry(UpdateMountTableEntryRequest.newInstance(updatedEntry));

        MountTable entry = getMountTableEntry("/");
        assertEquals(Collections.singletonList(new RemoteLocation("ns1", "/", "/")), entry.getDestinations());
    }

    @Test
    public void testGetMountTable() throws IOException {
        RouterClient client = routerContext.getAdminClient();
        List<MountTable> entries = getMountTableEntries(client.getMountTableManager());
        assertEquals(mockMountTable.size(), entries.size());
    }

    @Test
    public void testGetSingleMountTableEntry() throws IOException {
        MountTable entry = getMountTableEntry("/ns0");
        assertNotNull(entry);
        assertEquals("/ns0", entry.getSourcePath());
    }

    @Test
    public void testVerifyFileInDestinations() throws IOException {
        RouterAdminServer adminServer = routerContext.getRouter().getAdminServer();
        
        MountTable entry1 = MountTable.newInstance("/testpath", 
                Collections.singletonMap("ns0", "/testdir"), Time.now(), Time.now());
        assertEquals(0, adminServer.verifyFileInDestinations(entry1).size());

        MountTable entry2 = MountTable.newInstance("/testpath", 
                Collections.singletonMap("ns0", "/testdir1"), Time.now(), Time.now());
        List<String> result = adminServer.verifyFileInDestinations(entry2);
        assertEquals(1, result.size());
        assertEquals("ns0", result.get(0));
    }

    private MountTable getMountTableEntry(final String mount) throws IOException {
        stateStore.loadCache(MountTableStoreImpl.class, true);
        GetMountTableEntriesResponse response = routerContext.getAdminClient()
                .getMountTableManager().getMountTableEntries(GetMountTableEntriesRequest.newInstance(mount));
        return response.getEntries().isEmpty() ? null : response.getEntries().get(0);
    }

    private List<MountTable> getMountTableEntries(MountTableManager mountTable) throws IOException {
        stateStore.loadCache(MountTableStoreImpl.class, true);
        return mountTable.getMountTableEntries(GetMountTableEntriesRequest.newInstance("/")).getEntries();
    }

    @Test
    public void testNameserviceManager() throws IOException {
        NameserviceManager nsManager = routerContext.getAdminClient().getNameserviceManager();
        assertTrue(getDisabledNameservices(nsManager).isEmpty());

        nsManager.disableNameservice(DisableNameserviceRequest.newInstance("ns0"));
        Set<String> disabled = getDisabledNameservices(nsManager);
        assertEquals(1, disabled.size());
        assertTrue(disabled.contains("ns0"));

        nsManager.enableNameservice(EnableNameserviceRequest.newInstance("ns0"));
        assertTrue(getDisabledNameservices(nsManager).isEmpty());
    }

    private DisableNameserviceResponse testNameserviceManagerUser(String username) throws Exception {
        return UserGroupInformation.createRemoteUser(username).doAs((PrivilegedExceptionAction<DisableNameserviceResponse>)
                () -> routerContext.getAdminClient().getNameserviceManager()
                        .disableNameservice(DisableNameserviceRequest.newInstance("ns0")));
    }

    @Test
    public void testNameserviceManagerUnauthorized() throws Exception {
        LambdaTestUtils.intercept(IOException.class, "baduser is not a super user", 
                () -> testNameserviceManagerUser("baduser"));
    }

    @Test
    public void testNameserviceManagerWithRules() throws Exception {
        assertTrue(testNameserviceManagerUser(RouterAdminServer.getSuperUser() + "@Example.com").getStatus());
    }

    private Set<String> getDisabledNameservices(NameserviceManager nsManager) throws IOException {
        stateStore.loadCache(DisabledNameserviceStoreImpl.class, true);
        return nsManager.getDisabledNameservices(GetDisabledNameservicesRequest.newInstance()).getNameservices();
    }
}