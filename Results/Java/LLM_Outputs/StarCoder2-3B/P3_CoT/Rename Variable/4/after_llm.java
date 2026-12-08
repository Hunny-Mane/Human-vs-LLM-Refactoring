t.assertEquals;
import static org.elasticsearch.test.hamcrest.ElasticsearchAssertions.assertAcked;
import static org.elasticsearch.test.hamcrest.ElasticsearchAssertions.assertHitCount;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;

public class SearchAfterTest extends RestTestCase {

    private static final String INDEX = "test";
    private static final String TYPE = "test";

    @Override
    protected Collection<Class<? extends Plugin>> getPlugins() {
        return Arrays.asList(SearchAfterPlugin.class);
    }

    @Override
    protected Collection<Class<? extends Plugin>> getRestPlugins() {
        return Arrays.asList(SearchAfterRestPlugin.class);
    }

    @Override
    protected Collection<Class<? extends Plugin>> getTransportPlugins() {
        return Arrays.asList(SearchAfterTransportPlugin.class);
    }

    @Override
    protected Collection<Class<? extends Plugin>> getActionPlugins() {
        return Arrays.asList(SearchAfterActionPlugin.class);
    }

    @Test
    public void testSearchAfter() throws Exception {
        createIndex(INDEX);
        ensureGreen(INDEX);

        for (int i = 0; i < 10; i++) {
            client().prepareIndex(INDEX, TYPE, Integer.toString(i)).setSource(
                    jsonBuilder().startObject()
                           .field("value", i)
                           .endObject()
            ).get();
        }
        refresh(INDEX);

        ensureYellow(INDEX);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get();
        assertHitCount(client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get(), 10);

        client().prepareSearch(INDEX).setTypes(TYPE).setSearchAfter(new byte[][]{new byte[]{0}, new byte[]{0}}).setSize(10).get