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
        List<WhoAmI> whoAmIEntities = new ArrayList<>();
        
        for ( int i = 0; i < INSTANCE_PER_ENTITY_TYPE; i += 3 ) {
            int first = i;
            int second = i + 1;
            int third = i + 2;
            companies.add( new Company( "Google " + first ) );
            companies.add( new Company( "Red Hat " + second ) );
            companies.add( new Company( "Microsoft " + third ) );
            people.add( new Person( "BG " + first, "Bill", "Gates" ) );
            people.add( new Person( "LT " + second, "Linus", "Torvalds" ) );
            people.add( new Person( "SJ " + third, "Steven", "Jobs" ) );
            whoAmIEntities.add( new WhoAmI( "cid01 " + first, "id01 " + first, "uid01 " + first ) );
            whoAmIEntities.add( new WhoAmI( "cid02 " + second, "id02 " + second, "uid02 " + second ) );
            whoAmIEntities.add( new WhoAmI( "cid03 " + third, "id03 " + third, "uid03 " + third ) );
        }

        setupHolder.runInTransaction( session -> {
            companies.forEach( session::persist );
            people.forEach( session::persist );
            whoAmIEntities.forEach( session::persist );
        } );

        setupHolder.runInTransaction( em -> {
            List<CompanyGroup> groups = new ArrayList<>();
            for ( int i = 0; i < INSTANCE_PER_ENTITY_TYPE; i += 3 ) {
                groups.add( new CompanyGroup( "group" + i, companies.get( i ) ) );
                groups.add( new CompanyGroup( "group" + (i + 1), companies.get( i ), companies.get( i + 1 ) ) );
                groups.add( new CompanyGroup( "group" + (i + 2), companies.get( i + 2 ) ) );
            }
            groups.forEach( em::persist );
        } );
    }

    @Test
    public void simple() throws InterruptedException, IOException {
        List<Company> companies = JobTestUtil.findIndexedResults( emf, Company.class, "name", "Google" );
        List<Person> people = JobTestUtil.findIndexedResults( emf, Person.class, "firstName", "Linus" );
        List<WhoAmI> whoAmIEntities = JobTestUtil.findIndexedResults( emf, WhoAmI.class, "id", "id01" );
        assertEquals( 0, companies.size() );
        assertEquals( 0, people.size() );
        assertEquals( 0, whoAmIEntities.size() );

        JobExecution jobExecution = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( Company.class, Person.class, WhoAmI.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        .build()
        );
        assertProgress( jobExecution, Person.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( jobExecution, Company.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( jobExecution, WhoAmI.class, INSTANCE_PER_ENTITY_TYPE );

        companies = JobTestUtil.findIndexedResults( emf, Company.class, "name", "Google" );
        people = JobTestUtil.findIndexedResults( emf, Person.class, "firstName", "Linus" );
        whoAmIEntities = JobTestUtil.findIndexedResults( emf, WhoAmI.class, "id", "id01" );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, companies.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, people.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, whoAmIEntities.size() );
    }

    @Test
    public void simple_defaultCheckpointInterval() throws InterruptedException, IOException {
        List<Company> companies = JobTestUtil.findIndexedResults( emf, Company.class, "name", "Google" );
        List<Person> people = JobTestUtil.findIndexedResults( emf, Person.class, "firstName", "Linus" );
        List<WhoAmI> whoAmIEntities = JobTestUtil.findIndexedResults( emf, WhoAmI.class, "id", "id01" );
        assertEquals( 0, companies.size() );
        assertEquals( 0, people.size() );
        assertEquals( 0, whoAmIEntities.size() );

        JobExecution jobExecution = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( Company.class, Person.class, WhoAmI.class )
                        .build()
        );
        assertProgress( jobExecution, Person.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( jobExecution, Company.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( jobExecution, WhoAmI.class, INSTANCE_PER_ENTITY_TYPE );

        companies = JobTestUtil.findIndexedResults( emf, Company.class, "name", "Google" );
        people = JobTestUtil.findIndexedResults( emf, Person.class, "firstName", "Linus" );
        whoAmIEntities = JobTestUtil.findIndexedResults( emf, WhoAmI.class, "id", "id01" );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, companies.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, people.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, whoAmIEntities.size() );
    }

    @Test
    @TestForIssue(jiraKey = "HSEARCH-2637")
    public void indexedEmbeddedCollection() throws InterruptedException {
        List<CompanyGroup> groupsContainingGoogle = JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Google" );
        List<CompanyGroup> groupsContainingRedHat = JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Red Hat" );
        List<CompanyGroup> groupsContainingMicrosoft = JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Microsoft" );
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

        groupsContainingGoogle = JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Google" );
        groupsContainingRedHat = JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Red Hat" );
        groupsContainingMicrosoft = JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Microsoft" );
        assertEquals( 2 * INSTANCES_PER_DATA_TEMPLATE, groupsContainingGoogle.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, groupsContainingRedHat.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, groupsContainingMicrosoft.size() );
    }

    @Test
    @TestForIssue(jiraKey = "HSEARCH-4487")
    public void indexedEmbeddedCollection_idFetchSize_entityFetchSize_mysql() throws InterruptedException {
        assumeTrue( "This test only makes sense on MySQL",
                emf.unwrap( SessionFactoryImplementor.class ).getJdbcServices()
                        .getJdbcEnvironment().getDialect() instanceof MySQLDialect );

        List<CompanyGroup> groupsContainingGoogle = JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Google" );
        List<CompanyGroup> groupsContainingRedHat = JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Red Hat" );
        List<CompanyGroup> groupsContainingMicrosoft = JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Microsoft" );
        assertEquals( 0, groupsContainingGoogle.size() );
        assertEquals( 0, groupsContainingRedHat.size() );
        assertEquals( 0, groupsContainingMicrosoft.size() );

        JobExecution jobExecution = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( CompanyGroup.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        .idFetchSize( Integer.MIN_VALUE )
                        .build()
        );
        assertProgress( jobExecution, CompanyGroup.class, INSTANCE_PER_ENTITY_TYPE );

        groupsContainingGoogle = JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Google" );
        groupsContainingRedHat = JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Red Hat" );
        groupsContainingMicrosoft = JobTestUtil.findIndexedResults( emf, CompanyGroup.class, "companies.name", "Microsoft" );
        assertEquals( 2 * INSTANCES_PER_DATA_TEMPLATE, groupsContainingGoogle.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, groupsContainingRedHat.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, groupsContainingMicrosoft.size() );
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
        assertEquals( 0, JobTestUtil.findIndexedResults( emf, Company.class, "name", "Google" ).size() );
        assertEquals( 0, JobTestUtil.findIndexedResults( emf, Company.class, "name", "Red Hat" ).size() );
        assertEquals( 0, JobTestUtil.findIndexedResults( emf, Company.class, "name", "Microsoft" ).size() );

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
        assertEquals( 0, JobTestUtil.nbDocumentsInIndex( emf, Company.class ) );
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
        List<Company> companies = JobTestUtil.findIndexedResults( emf, Company.class, "name", "Google" );
        List<Person> people = JobTestUtil.findIndexedResults( emf, Person.class, "firstName", "Linus" );
        List<WhoAmI> whoAmIEntities = JobTestUtil.findIndexedResults( emf, WhoAmI.class, "id", "id01" );
        assertEquals( 0, companies.size() );
        assertEquals( 0, people.size() );
        assertEquals( 0, whoAmIEntities.size() );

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
                        entry( 0, INSTANCE_PER_ENTITY_TYPE - 1L ),
                        entry( 1, 1L ),
                        entry( 2, INSTANCE_PER_ENTITY_TYPE - 1L ),
                        entry( 3, 1L ),
                        entry( 4, INSTANCE_PER_ENTITY_TYPE - 1L ),
                        entry( 5, 1L )
                );

        companies = JobTestUtil.findIndexedResults( emf, Company.class, "name", "Google" );
        people = JobTestUtil.findIndexedResults( emf, Person.class, "firstName", "Linus" );
        whoAmIEntities = JobTestUtil.findIndexedResults( emf, WhoAmI.class, "id", "id01" );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, companies.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, people.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, whoAmIEntities.size() );
    }

    private void assertProgress(JobExecution jobExecution, Class<?> entityType, int progressValue) {
        StepProgress progress = getMainStepProgress( jobExecution );
        assertEquals( Long.valueOf( progressValue ),
                progress.getEntityProgress().get( emf.getMetamodel().entity( entityType ).getName() ) );
    }

    private StepProgress getMainStepProgress(JobExecution jobExecution) {
        List<StepExecution> stepExecutions = JobTestUtil.getOperator()
                .getStepExecutions( jobExecution.getExecutionId() );
        for ( StepExecution stepExecution : stepExecutions ) {
            if ( MAIN_STEP_NAME.equals( stepExecution.getStepName() ) ) {
                return (StepProgress) stepExecution.getPersistentUserData();
            }
        }
        throw new AssertionFailure( "Missing step progress for step '" + MAIN_STEP_NAME + "'" );
    }

    protected final void indexSomeCompanies(int count) {
        setupHolder.runInTransaction( em -> {
            CriteriaBuilder criteriaBuilder = em.getCriteriaBuilder();
            CriteriaQuery<Company> criteria = criteriaBuilder.createQuery( Company.class );
            Root<Company> root = criteria.from( Company.class );
            Path<Integer> id = root.get( root.getModel().getId( int.class ) );
            criteria.orderBy( criteriaBuilder.asc( id ) );
            List<Company> companies = em.createQuery( criteria ).setMaxResults( count ).getResultList();
            SearchSession session = Search.session( em );

            SearchIndexingPlan indexingPlan = session.indexingPlan();
            for ( Company company : companies ) {
                indexingPlan.addOrUpdate( company );
            }
        } );
    }
}