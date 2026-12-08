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

    // We have three data templates per entity type (see setup)
    protected static final int INSTANCE_PER_ENTITY_TYPE = INSTANCES_PER_DATA_TEMPLATE * 3;

    /*
     * Make sure to have more than one checkpoint,
     * because we had errors related to that in the past.
     */
    private static final int CHECKPOINT_INTERVAL = INSTANCES_PER_DATA_TEMPLATE / 2;

    private static final String MAIN_STEP_NAME = "produceLuceneDoc";

    @ClassRule
    public static ReusableOrmSetupHolder setupHolder =
            ReusableOrmSetupHolder.withSingleBackend( BackendConfigurations.simple() );
    @Rule
    public MethodRule setupHolderMethodRule = setupHolder.methodRule();

    private EntityManagerFactory entityManagerFactory;

    @ReusableOrmSetupHolder.Setup
    public void setup(OrmSetupHelper.SetupContext setupContext, ReusableOrmSetupHolder.DataClearConfig dataClearConfig) {
        setupContext.withAnnotatedTypes( Company.class, Person.class, WhoAmI.class, CompanyGroup.class )
                .withProperty( HibernateOrmMapperSettings.INDEXING_LISTENERS_ENABLED, false );

        dataClearConfig.clearOrder( CompanyGroup.class, Company.class );
    }

    @Before
    public void initData() {
        entityManagerFactory = setupHolder.entityManagerFactory();
        List<Company> companyList = new ArrayList<>();
        List<Person> personList = new ArrayList<>();
        List<WhoAmI> whoAmIList = new ArrayList<>();
        for ( int loopIndex = 0; loopIndex < INSTANCE_PER_ENTITY_TYPE; loopIndex += 3 ) {
            int firstEntityOffset = loopIndex;
            int secondEntityOffset = loopIndex + 1;
            int thirdEntityOffset = loopIndex + 2;
            companyList.add( new Company( "Google " + firstEntityOffset ) );
            companyList.add( new Company( "Red Hat " + secondEntityOffset ) );
            companyList.add( new Company( "Microsoft " + thirdEntityOffset ) );
            personList.add( new Person( "BG " + firstEntityOffset, "Bill", "Gates" ) );
            personList.add( new Person( "LT " + secondEntityOffset, "Linus", "Torvalds" ) );
            personList.add( new Person( "SJ " + thirdEntityOffset, "Steven", "Jobs" ) );
            whoAmIList.add( new WhoAmI( "cid01 " + firstEntityOffset, "id01 " + firstEntityOffset, "uid01 " + firstEntityOffset ) );
            whoAmIList.add( new WhoAmI( "cid02 " + secondEntityOffset, "id02 " + secondEntityOffset, "uid02 " + secondEntityOffset ) );
            whoAmIList.add( new WhoAmI( "cid03 " + thirdEntityOffset, "id03 " + thirdEntityOffset, "uid03 " + thirdEntityOffset ) );
        }

        setupHolder.runInTransaction( session -> {
            companyList.forEach( session::persist );
            personList.forEach( session::persist );
            whoAmIList.forEach( session::persist );
        } );

        setupHolder.runInTransaction( entityManager -> {
            List<CompanyGroup> companyGroupList = new ArrayList<>();
            for ( int loopIndex = 0; loopIndex < INSTANCE_PER_ENTITY_TYPE; loopIndex += 3 ) {
                int firstEntityOffset = loopIndex;
                int secondEntityOffset = loopIndex + 1;
                int thirdEntityOffset = loopIndex + 2;
                companyGroupList.add( new CompanyGroup( "group" + firstEntityOffset, companyList.get( firstEntityOffset ) ) );
                companyGroupList.add( new CompanyGroup( "group" + secondEntityOffset, companyList.get( firstEntityOffset ), companyList.get( secondEntityOffset ) ) );
                companyGroupList.add( new CompanyGroup( "group" + thirdEntityOffset, companyList.get( thirdEntityOffset ) ) );
            }
            companyGroupList.forEach( entityManager::persist );
        } );
    }

    @Test
    public void simple()
            throws InterruptedException,
            IOException {
        List<Company> indexedCompanies = JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Google" );
        List<Person> indexedPeople = JobTestUtil.findIndexedResults( entityManagerFactory, Person.class, "firstName", "Linus" );
        List<WhoAmI> indexedWhoAmIs = JobTestUtil.findIndexedResults( entityManagerFactory, WhoAmI.class, "id", "id01" );
        assertEquals( 0, indexedCompanies.size() );
        assertEquals( 0, indexedPeople.size() );
        assertEquals( 0, indexedWhoAmIs.size() );

        JobExecution jobExecution = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( Company.class, Person.class, WhoAmI.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        .build()
        );
        assertProgress( jobExecution, Person.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( jobExecution, Company.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( jobExecution, WhoAmI.class, INSTANCE_PER_ENTITY_TYPE );

        indexedCompanies = JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Google" );
        indexedPeople = JobTestUtil.findIndexedResults( entityManagerFactory, Person.class, "firstName", "Linus" );
        indexedWhoAmIs = JobTestUtil.findIndexedResults( entityManagerFactory, WhoAmI.class, "id", "id01" );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, indexedCompanies.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, indexedPeople.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, indexedWhoAmIs.size() );
    }

    @Test
    public void simple_defaultCheckpointInterval()
            throws InterruptedException,
            IOException {
        List<Company> indexedCompanies = JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Google" );
        List<Person> indexedPeople = JobTestUtil.findIndexedResults( entityManagerFactory, Person.class, "firstName", "Linus" );
        List<WhoAmI> indexedWhoAmIs = JobTestUtil.findIndexedResults( entityManagerFactory, WhoAmI.class, "id", "id01" );
        assertEquals( 0, indexedCompanies.size() );
        assertEquals( 0, indexedPeople.size() );
        assertEquals( 0, indexedWhoAmIs.size() );

        JobExecution jobExecution = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( Company.class, Person.class, WhoAmI.class )
                        .build()
        );
        assertProgress( jobExecution, Person.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( jobExecution, Company.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( jobExecution, WhoAmI.class, INSTANCE_PER_ENTITY_TYPE );

        indexedCompanies = JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Google" );
        indexedPeople = JobTestUtil.findIndexedResults( entityManagerFactory, Person.class, "firstName", "Linus" );
        indexedWhoAmIs = JobTestUtil.findIndexedResults( entityManagerFactory, WhoAmI.class, "id", "id01" );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, indexedCompanies.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, indexedPeople.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, indexedWhoAmIs.size() );
    }

    @Test
    @TestForIssue(jiraKey = "HSEARCH-2637")
    public void indexedEmbeddedCollection() throws InterruptedException {
        List<CompanyGroup> groupsContainingGoogle =
                JobTestUtil.findIndexedResults( entityManagerFactory, CompanyGroup.class, "companies.name", "Google" );
        List<CompanyGroup> groupsContainingRedHat =
                JobTestUtil.findIndexedResults( entityManagerFactory, CompanyGroup.class, "companies.name", "Red Hat" );
        List<CompanyGroup> groupsContainingMicrosoft =
                JobTestUtil.findIndexedResults( entityManagerFactory, CompanyGroup.class, "companies.name", "Microsoft" );
        assertEquals( 0, groupsContainingGoogle.size() );
        assertEquals( 0, groupsContainingRedHat.size() );
        assertEquals( 0, groupsContainingMicrosoft.size() );

        JobExecution jobExecution = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( CompanyGroup.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        .build()
        );
        assertProgress( jobExecution, CompanyGroup.class, INSTANCE_PER_ENTITY_TYPE );

        groupsContainingGoogle = JobTestUtil.findIndexedResults( entityManagerFactory, CompanyGroup.class, "companies.name", "Google" );
        groupsContainingRedHat = JobTestUtil.findIndexedResults( entityManagerFactory, CompanyGroup.class, "companies.name", "Red Hat" );
        groupsContainingMicrosoft = JobTestUtil.findIndexedResults( entityManagerFactory, CompanyGroup.class, "companies.name", "Microsoft" );
        assertEquals( 2 * INSTANCES_PER_DATA_TEMPLATE, groupsContainingGoogle.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, groupsContainingRedHat.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, groupsContainingMicrosoft.size() );
    }

    @Test
    @TestForIssue(jiraKey = "HSEARCH-4487")
    public void indexedEmbeddedCollection_idFetchSize_entityFetchSize_mysql() throws InterruptedException {
        assumeTrue( "This test only makes sense on MySQL,"
                        + " which is the only JDBC driver that accepts (and, in a sense, requires)"
                        + " passing Integer.MIN_VALUE for the JDBC fetch size",
                entityManagerFactory.unwrap( SessionFactoryImplementor.class ).getJdbcServices()
                        .getJdbcEnvironment().getDialect() instanceof MySQLDialect );

        List<CompanyGroup> groupsContainingGoogle =
                JobTestUtil.findIndexedResults( entityManagerFactory, CompanyGroup.class, "companies.name", "Google" );
        List<CompanyGroup> groupsContainingRedHat =
                JobTestUtil.findIndexedResults( entityManagerFactory, CompanyGroup.class, "companies.name", "Red Hat" );
        List<CompanyGroup> groupsContainingMicrosoft =
                JobTestUtil.findIndexedResults( entityManagerFactory, CompanyGroup.class, "companies.name", "Microsoft" );
        assertEquals( 0, groupsContainingGoogle.size() );
        assertEquals( 0, groupsContainingRedHat.size() );
        assertEquals( 0, groupsContainingMicrosoft.size() );

        JobExecution jobExecution = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( CompanyGroup.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        // For MySQL, this is the only way to get proper scrolling
                        .idFetchSize( Integer.MIN_VALUE )
                        .build()
        );
        assertProgress( jobExecution, CompanyGroup.class, INSTANCE_PER_ENTITY_TYPE );

        groupsContainingGoogle = JobTestUtil.findIndexedResults( entityManagerFactory, CompanyGroup.class, "companies.name", "Google" );
        groupsContainingRedHat = JobTestUtil.findIndexedResults( entityManagerFactory, CompanyGroup.class, "companies.name", "Red Hat" );
        groupsContainingMicrosoft = JobTestUtil.findIndexedResults( entityManagerFactory, CompanyGroup.class, "companies.name", "Microsoft" );
        assertEquals( 2 * INSTANCES_PER_DATA_TEMPLATE, groupsContainingGoogle.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, groupsContainingRedHat.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, groupsContainingMicrosoft.size() );
    }

    @Test
    public void purge() throws InterruptedException, IOException {
        int expectedCount = 10;

        assertEquals( 0, JobTestUtil.nbDocumentsInIndex( entityManagerFactory, Company.class ) );
        indexSomeCompanies( expectedCount );
        assertEquals( expectedCount, JobTestUtil.nbDocumentsInIndex( entityManagerFactory, Company.class ) );

        /*
         * Request a mass indexing with a filter matching nothing,
         * which should effectively amount to a simple purge.
         */
        JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntity( Company.class )
                        .purgeAllOnStart( true )
                        .reindexOnly( "name like :name", Map.of( "name", "NEVER_MATCH" ) )
                        .build()
        );

        assertEquals( 0, JobTestUtil.nbDocumentsInIndex( entityManagerFactory, Company.class ) );
    }

    @Test
    public void noPurge() throws InterruptedException, IOException {
        int expectedCount = 10;

        assertEquals( 0, JobTestUtil.nbDocumentsInIndex( entityManagerFactory, Company.class ) );
        indexSomeCompanies( expectedCount );
        assertEquals( expectedCount, JobTestUtil.nbDocumentsInIndex( entityManagerFactory, Company.class ) );

        /*
         * Request a mass indexing with a filter matching nothing, and requesting no purge at all,
         * which should effectively amount to a no-op.
         */
        JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntity( Company.class )
                        .purgeAllOnStart( false )
                        .reindexOnly( "name like :name", Map.of( "name", "NEVER_MATCH" ) )
                        .build()
        );

        assertEquals( expectedCount, JobTestUtil.nbDocumentsInIndex( entityManagerFactory, Company.class ) );
    }

    @Test
    public void reindexOnly()
            throws InterruptedException,
            IOException {
        // searches before mass index,
        // expected no results for each search
        assertEquals( 0, JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Google" ).size() );
        assertEquals( 0, JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Red Hat" ).size() );
        assertEquals( 0, JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Microsoft" ).size() );

        JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntity( Company.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        .reindexOnly( "name like 'Google%' or name like 'Red Hat%'", Map.of() )
                        .build()
        );

        assertEquals( INSTANCES_PER_DATA_TEMPLATE,
                JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Google" ).size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE,
                JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Red Hat" ).size() );
        assertEquals( 0, JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Microsoft" ).size() );
    }

    @Test
    public void reindexOnly_maxResults()
            throws InterruptedException,
            IOException {
        // searches before mass index,
        // expected no results for each search
        assertEquals( 0, JobTestUtil.nbDocumentsInIndex( entityManagerFactory, Company.class ) );

        int maxResults = CHECKPOINT_INTERVAL + 1;

        JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntity( Company.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        .reindexOnly( "name like 'Google%' or name like 'Red Hat%'", Map.of() )
                        .maxResultsPerEntity( maxResults )
                        .build()
        );

        assertEquals( maxResults, JobTestUtil.nbDocumentsInIndex( entityManagerFactory, Company.class ) );
    }

    @Test
    public void partitioned()
            throws InterruptedException,
            IOException {
        List<Company> indexedCompanies = JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Google" );
        List<Person> indexedPeople = JobTestUtil.findIndexedResults( entityManagerFactory, Person.class, "firstName", "Linus" );
        List<WhoAmI> indexedWhoAmIs = JobTestUtil.findIndexedResults( entityManagerFactory, WhoAmI.class, "id", "id01" );
        assertEquals( 0, indexedCompanies.size() );
        assertEquals( 0, indexedPeople.size() );
        assertEquals( 0, indexedWhoAmIs.size() );

        JobExecution jobExecution = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( Company.class, Person.class, WhoAmI.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        .rowsPerPartition( INSTANCE_PER_ENTITY_TYPE - 1 )
                        .build()
        );
        assertProgress( jobExecution, Person.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( jobExecution, Company.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( jobExecution, WhoAmI.class, INSTANCE_PER_ENTITY_TYPE );

        StepProgress progress = getMainStepProgress( jobExecution );
        Map<Integer, Long> partitionProgress = progress.getPartitionProgress();
        assertThat( partitionProgress )
                .as( "Entities processed per partition" )
                .hasSize( 3 * 2 )
                .contains(
                        // First entity type
                        entry( 0, INSTANCE_PER_ENTITY_TYPE - 1L ), // Partition 1 for first entity type
                        entry( 1, 1L ), // Partition 2 for first entity type
                        // Second entity type
                        entry( 2, INSTANCE_PER_ENTITY_TYPE - 1L ), // Partition 1 for second entity type
                        entry( 3, 1L ), // Partition 2 for second entity type
                        // Third entity type
                        entry( 4, INSTANCE_PER_ENTITY_TYPE - 1L ), // Partition 1 for third entity type
                        entry( 5, 1L ) // Partition 2 for third entity type
                );

        indexedCompanies = JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Google" );
        indexedPeople = JobTestUtil.findIndexedResults( entityManagerFactory, Person.class, "firstName", "Linus" );
        indexedWhoAmIs = JobTestUtil.findIndexedResults( entityManagerFactory, WhoAmI.class, "id", "id01" );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, indexedCompanies.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, indexedPeople.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, indexedWhoAmIs.size() );
    }

    private void assertProgress(JobExecution jobExecution, Class<?> entityType, int expectedProgressValue) {
        /*
         * We cannot check the metrics, which in JBatch are set to 0
         * for partitioned steps (the metrics are handled separately for
         * each partition).
         * Thus we check our own object.
         */
        StepProgress progress = getMainStepProgress( jobExecution );
        assertEquals( Long.valueOf( expectedProgressValue ),
                progress.getEntityProgress().get( entityManagerFactory.getMetamodel().entity( entityType ).getName() ) );
    }

    private StepProgress getMainStepProgress(JobExecution jobExecution) {
        List<StepExecution> stepExecutions = JobTestUtil.getOperator()
                .getStepExecutions( jobExecution.getExecutionId() );
        for ( StepExecution stepExecution : stepExecutions ) {
            switch ( stepExecution.getStepName() ) {
                case MAIN_STEP_NAME:
                    return (StepProgress) stepExecution.getPersistentUserData();
                default:
                    break;
            }
        }
        throw new AssertionFailure( "Missing step progress for step '" + MAIN_STEP_NAME + "'" );
    }

    protected final void indexSomeCompanies(int count) {
        setupHolder.runInTransaction( entityManager -> {
            CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
            CriteriaQuery<Company> criteria = criteriaBuilder.createQuery( Company.class );
            Root<Company> root = criteria.from( Company.class );
            Path<Integer> companyIdPath = root.get( root.getModel().getId( int.class ) );
            criteria.orderBy( criteriaBuilder.asc( companyIdPath ) );
            List<Company> companies = entityManager.createQuery( criteria ).setMaxResults( count ).getResultList();
            SearchSession searchSession = Search.session( entityManager );

            SearchIndexingPlan indexingPlan = searchSession.indexingPlan();
            for ( Company company : companies ) {
                indexingPlan.addOrUpdate( company );
            }
        } );
    }
}