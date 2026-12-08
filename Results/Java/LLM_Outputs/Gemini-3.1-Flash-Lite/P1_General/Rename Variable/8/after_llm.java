package org.hibernate.search.integrationtest.jakarta.batch.massindexing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.junit.Assert.assertEquals;
import static org.junit.Assume.assumeTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.batch.runtime.JobExecution;
import jakarta.batch.runtime.StepExecution;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;

import org.hibernate.dialect.MySQLDialect;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.search.integrationtest.jakarta.batch.massindexing.entity.Company;
import org.hibernate.search.integrationtest.jakarta.batch.massindexing.entity.CompanyGroup;
import org.hibernate.search.integrationtest.jakarta.batch.massindexing.entity.Person;
import org.hibernate.search.integrationtest.jakarta.batch.massindexing.entity.WhoAmI;
import org.hibernate.search.integrationtest.jakarta.batch.util.BackendConfigurations;
import org.hibernate.search.integrationtest.jakarta.batch.util.JobTestUtil;
import org.hibernate.search.jakarta.batch.core.massindexing.MassIndexingJob;
import org.hibernate.search.jakarta.batch.core.massindexing.step.impl.StepProgress;
import org.hibernate.search.mapper.orm.Search;
import org.hibernate.search.mapper.orm.cfg.HibernateOrmMapperSettings;
import org.hibernate.search.mapper.orm.session.SearchSession;
import org.hibernate.search.mapper.orm.work.SearchIndexingPlan;
import org.hibernate.search.util.common.AssertionFailure;
import org.hibernate.search.util.impl.integrationtest.mapper.orm.OrmSetupHelper;
import org.hibernate.search.util.impl.integrationtest.mapper.orm.ReusableOrmSetupHolder;
import org.hibernate.search.util.impl.test.annotation.TestForIssue;

import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.MethodRule;

/**
 * @author Mincong Huang
 */
public class MassIndexingJobIT {

    protected static final int INSTANCES_PER_DATA_TEMPLATE = 100;
    protected static final int INSTANCE_PER_ENTITY_TYPE = INSTANCES_PER_DATA_TEMPLATE * 3;
    private static final int CHECKPOINT_INTERVAL = INSTANCES_PER_DATA_TEMPLATE / 2;
    private static final String MAIN_STEP_NAME = "produceLuceneDoc";

    @ClassRule
    public static ReusableOrmSetupHolder setupHolder =
            ReusableOrmSetupHolder.withSingleBackend( BackendConfigurations.simple() );
    @Rule
    public MethodRule setupHolderMethodRule = setupHolder.methodRule();

    private EntityManagerFactory emf;

    @ReusableOrmSetupHolder.Setup
    public void setup(OrmSetupHelper.SetupContext setupContext, ReusableOrmSetupHolder.DataClearConfig dataClearConfig) {
        setupContext.withAnnotatedTypes( Company.class, Person.class, WhoAmI.class, CompanyGroup.class )
                .withProperty( HibernateOrmMapperSettings.INDEXING_LISTENERS_ENABLED, false );

        dataClearConfig.clearOrder( CompanyGroup.class, Company.class );
    }

    @Before
    public void initData() {
        emf = setupHolder.entityManagerFactory();
        List<Company> companies = new ArrayList<>();
        List<Person> people = new ArrayList<>();
        List<WhoAmI> whos = new ArrayList<>();
        for ( int i = 0; i < INSTANCE_PER_ENTITY_TYPE; i += 3 ) {
            companies.add( new Company( "Google " + i ) );
            companies.add( new Company( "Red Hat " + ( i + 1 ) ) );
            companies.add( new Company( "Microsoft " + ( i + 2 ) ) );
            people.add( new Person( "BG " + i, "Bill", "Gates" ) );
            people.add( new Person( "LT " + ( i + 1 ), "Linus", "Torvalds" ) );
            people.add( new Person( "SJ " + ( i + 2 ), "Steven", "Jobs" ) );
            whos.add( new WhoAmI( "cid01 " + i, "id01 " + i, "uid01 " + i ) );
            whos.add( new WhoAmI( "cid02 " + ( i + 1 ), "id02 " + ( i + 1 ), "uid02 " + ( i + 1 ) ) );
            whos.add( new WhoAmI( "cid03 " + ( i + 2 ), "id03 " + ( i + 2 ), "uid03 " + ( i + 2 ) ) );
        }

        setupHolder.runInTransaction( session -> {
            companies.forEach( session::persist );
            people.forEach( session::persist );
            whos.forEach( session::persist );
        } );

        setupHolder.runInTransaction( em -> {
            for ( int i = 0; i < INSTANCE_PER_ENTITY_TYPE; i += 3 ) {
                em.persist( new CompanyGroup( "group" + i, companies.get( i ) ) );
                em.persist( new CompanyGroup( "group" + ( i + 1 ), companies.get( i ), companies.get( i + 1 ) ) );
                em.persist( new CompanyGroup( "group" + ( i + 2 ), companies.get( i + 2 ) ) );
            }
        } );
    }

    @Test
    public void simple() throws InterruptedException, IOException {
        assertEmptyIndex();

        JobExecution executionId = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( Company.class, Person.class, WhoAmI.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        .build()
        );
        assertProgress( executionId, Person.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( executionId, Company.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( executionId, WhoAmI.class, INSTANCE_PER_ENTITY_TYPE );

        assertFullIndex();
    }

    @Test
    public void simple_defaultCheckpointInterval() throws InterruptedException, IOException {
        assertEmptyIndex();

        JobExecution execution = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( Company.class, Person.class, WhoAmI.class )
                        .build()
        );
        assertProgress( execution, Person.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( execution, Company.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( execution, WhoAmI.class, INSTANCE_PER_ENTITY_TYPE );

        assertFullIndex();
    }

    @Test
    @TestForIssue(jiraKey = "HSEARCH-2637")
    public void indexedEmbeddedCollection() throws InterruptedException {
        assertEquals( 0, JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Google" ).size() );
        assertEquals( 0, JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Red Hat" ).size() );
        assertEquals( 0, JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Microsoft" ).size() );

        JobExecution execution = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( CompanyGroup.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        .build()
        );
        assertProgress( execution, CompanyGroup.class, INSTANCE_PER_ENTITY_TYPE );

        assertEquals( 2 * INSTANCES_PER_DATA_TEMPLATE, JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Google" ).size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Red Hat" ).size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Microsoft" ).size() );
    }

    @Test
    @TestForIssue(jiraKey = "HSEARCH-4487")
    public void indexedEmbeddedCollection_idFetchSize_entityFetchSize_mysql() throws InterruptedException {
        assumeTrue( "This test only makes sense on MySQL",
                emf.unwrap( SessionFactoryImplementor.class ).getJdbcServices()
                        .getJdbcEnvironment().getDialect() instanceof MySQLDialect );

        JobExecution execution = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( CompanyGroup.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        .idFetchSize( Integer.MIN_VALUE )
                        .build()
        );
        assertProgress( execution, CompanyGroup.class, INSTANCE_PER_ENTITY_TYPE );

        assertEquals( 2 * INSTANCES_PER_DATA_TEMPLATE, JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Google" ).size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Red Hat" ).size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Microsoft" ).size() );
    }

    @Test
    public void purge() throws InterruptedException, IOException {
        int expectedCount = 10;
        assertEquals( 0, JobTestUtil.nbDocumentsInIndex( emf, Company.class ) );
        indexSomeCompanies( expectedCount );
        assertEquals( expectedCount, JobTestUtil.nbDocumentsInIndex( emf, Company.class ) );

        JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntity( Company.class )
                        .purgeAllOnStart( true )
                        .reindexOnly( "name like :name", Map.of( "name", "NEVER_MATCH" ) )
                        .build()
        );

        assertEquals( 0, JobTestUtil.nbDocumentsInIndex( emf, Company.class ) );
    }

    @Test
    public void noPurge() throws InterruptedException, IOException {
        int expectedCount = 10;
        assertEquals( 0, JobTestUtil.nbDocumentsInIndex( emf, Company.class ) );
        indexSomeCompanies( expectedCount );
        assertEquals( expectedCount, JobTestUtil.nbDocumentsInIndex( emf, Company.class ) );

        JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntity( Company.class )
                        .purgeAllOnStart( false )
                        .reindexOnly( "name like :name", Map.of( "name", "NEVER_MATCH" ) )
                        .build()
        );

        assertEquals( expectedCount, JobTestUtil.nbDocumentsInIndex( emf, Company.class ) );
    }

    @Test
    public void reindexOnly() throws InterruptedException, IOException {
        JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntity( Company.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        .reindexOnly( "name like 'Google%' or name like 'Red Hat%'", Map.of() )
                        .build()
        );

        assertEquals( INSTANCES_PER_DATA_TEMPLATE, JobTestUtil.findIndexedResults( emf, Company.class, "name", "Google" ).size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, JobTestUtil.findIndexedResults( emf, Company.class, "name", "Red Hat" ).size() );
        assertEquals( 0, JobTestUtil.findIndexedResults( emf, Company.class, "name", "Microsoft" ).size() );
    }

    @Test
    public void reindexOnly_maxResults() throws InterruptedException, IOException {
        int maxResults = CHECKPOINT_INTERVAL + 1;
        JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntity( Company.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        .reindexOnly( "name like 'Google%' or name like 'Red Hat%'", Map.of() )
                        .maxResultsPerEntity( maxResults )
                        .build()
        );

        assertEquals( maxResults, JobTestUtil.nbDocumentsInIndex( emf, Company.class ) );
    }

    @Test
    public void partitioned() throws InterruptedException, IOException {
        JobExecution execution = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( Company.class, Person.class, WhoAmI.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        .rowsPerPartition( INSTANCE_PER_ENTITY_TYPE - 1 )
                        .build()
        );
        assertProgress( execution, Person.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( execution, Company.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( execution, WhoAmI.class, INSTANCE_PER_ENTITY_TYPE );

        Map<Integer, Long> partitionProgress = getMainStepProgress( execution ).getPartitionProgress();
        assertThat( partitionProgress )
                .hasSize( 6 )
                .contains( entry( 0, INSTANCE_PER_ENTITY_TYPE - 1L ), entry( 1, 1L ),
                           entry( 2, INSTANCE_PER_ENTITY_TYPE - 1L ), entry( 3, 1L ),
                           entry( 4, INSTANCE_PER_ENTITY_TYPE - 1L ), entry( 5, 1L ) );

        assertFullIndex();
    }

    private void assertEmptyIndex() {
        assertEquals( 0, JobTestUtil.findIndexedResults( emf, Company.class, "name", "Google" ).size() );
        assertEquals( 0, JobTestUtil.findIndexedResults( emf, Person.class, "firstName", "Linus" ).size() );
        assertEquals( 0, JobTestUtil.findIndexedResults( emf, WhoAmI.class, "id", "id01" ).size() );
    }

    private void assertFullIndex() {
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, JobTestUtil.findIndexedResults( emf, Company.class, "name", "Google" ).size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, JobTestUtil.findIndexedResults( emf, Person.class, "firstName", "Linus" ).size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, JobTestUtil.findIndexedResults( emf, WhoAmI.class, "id", "id01" ).size() );
    }

    private void assertProgress(JobExecution execution, Class<?> entityType, int progressValue) {
        StepProgress progress = getMainStepProgress( execution );
        assertEquals( Long.valueOf( progressValue ),
                progress.getEntityProgress().get( emf.getMetamodel().entity( entityType ).getName() ) );
    }

    private StepProgress getMainStepProgress(JobExecution execution) {
        return JobTestUtil.getOperator().getStepExecutions( execution.getExecutionId() ).stream()
                .filter( s -> MAIN_STEP_NAME.equals( s.getStepName() ) )
                .map( s -> (StepProgress) s.getPersistentUserData() )
                .findFirst()
                .orElseThrow( () -> new AssertionFailure( "Missing step progress for step '" + MAIN_STEP_NAME + "'" ) );
    }

    protected final void indexSomeCompanies(int count) {
        setupHolder.runInTransaction( em -> {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Company> cq = cb.createQuery( Company.class );
            Root<Company> root = cq.from( Company.class );
            cq.orderBy( cb.asc( root.get( root.getModel().getId( int.class ) ) ) );
            List<Company> companies = em.createQuery( cq ).setMaxResults( count ).getResultList();
            SearchIndexingPlan indexingPlan = Search.session( em ).indexingPlan();
            companies.forEach( indexingPlan::addOrUpdate );
        } );
    }
}