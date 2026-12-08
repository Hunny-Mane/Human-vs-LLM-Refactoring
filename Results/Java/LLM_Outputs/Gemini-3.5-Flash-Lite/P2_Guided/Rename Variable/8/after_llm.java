```java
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
        for ( int i = 0; i < INSTANCE_PER_ENTITY_TYPE; i += 3 ) {
            int index1 = i;
            int index2 = i + 1;
            int index3 = i + 2;
            companyList.add( new Company( "Google " + index1 ) );
            companyList.add( new Company( "Red Hat " + index2 ) );
            companyList.add( new Company( "Microsoft " + index3 ) );
            personList.add( new Person( "BG " + index1, "Bill", "Gates" ) );
            personList.add( new Person( "LT " + index2, "Linus", "Torvalds" ) );
            personList.add( new Person( "SJ " + index3, "Steven", "Jobs" ) );
            whoAmIList.add( new WhoAmI( "cid01 " + index1, "id01 " + index1, "uid01 " + index1 ) );
            whoAmIList.add( new WhoAmI( "cid02 " + index2, "id02 " + index2, "uid02 " + index2 ) );
            whoAmIList.add( new WhoAmI( "cid03 " + index3, "id03 " + index3, "uid03 " + index3 ) );
        }

        setupHolder.runInTransaction( session -> {
            companyList.forEach( session::persist );
            personList.forEach( session::persist );
            whoAmIList.forEach( session::persist );
        } );

        setupHolder.runInTransaction( em -> {
            List<CompanyGroup> groupList = new ArrayList<>();
            for ( int i = 0; i < INSTANCE_PER_ENTITY_TYPE; i += 3 ) {
                int index1 = i;
                int index2 = i + 1;
                int index3 = i + 2;
                groupList.add( new CompanyGroup( "group" + index1, companyList.get( index1 ) ) );
                groupList.add( new CompanyGroup( "group" + index2, companyList.get( index1 ), companyList.get( index2 ) ) );
                groupList.add( new CompanyGroup( "group" + index3, companyList.get( index3 ) ) );
            }
            groupList.forEach( em::persist );
        } );
    }

    @Test
    public void simple()
            throws InterruptedException,
            IOException {
        List<Company> companyList = JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Google" );
        List<Person> personList = JobTestUtil.findIndexedResults( entityManagerFactory, Person.class, "firstName", "Linus" );
        List<WhoAmI> whoAmIList = JobTestUtil.findIndexedResults( entityManagerFactory, WhoAmI.class, "id", "id01" );
        assertEquals( 0, companyList.size() );
        assertEquals( 0, personList.size() );
        assertEquals( 0, whoAmIList.size() );

        JobExecution executionId = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( Company.class, Person.class, WhoAmI.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        .build()
        );
        assertProgress( executionId, Person.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( executionId, Company.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( executionId, WhoAmI.class, INSTANCE_PER_ENTITY_TYPE );

        companyList = JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Google" );
        personList = JobTestUtil.findIndexedResults( entityManagerFactory, Person.class, "firstName", "Linus" );
        whoAmIList = JobTestUtil.findIndexedResults( entityManagerFactory, WhoAmI.class, "id", "id01" );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, companyList.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, personList.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, whoAmIList.size() );
    }

    @Test
    public void simple_defaultCheckpointInterval()
            throws InterruptedException,
            IOException {
        List<Company> companyList = JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Google" );
        List<Person> personList = JobTestUtil.findIndexedResults( entityManagerFactory, Person.class, "firstName", "Linus" );
        List<WhoAmI> whoAmIList = JobTestUtil.findIndexedResults( entityManagerFactory, WhoAmI.class, "id", "id01" );
        assertEquals( 0, companyList.size() );
        assertEquals( 0, personList.size() );
        assertEquals( 0, whoAmIList.size() );

        JobExecution execution = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( Company.class, Person.class, WhoAmI.class )
                        .build()
        );
        assertProgress( execution, Person.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( execution, Company.class, INSTANCE_PER_ENTITY_TYPE );
        assertProgress( execution, WhoAmI.class, INSTANCE_PER_ENTITY_TYPE );

        companyList = JobTestUtil.findIndexedResults( entityManagerFactory, Company.class, "name", "Google" );
        personList = JobTestUtil.findIndexedResults( entityManagerFactory, Person.class, "firstName", "Linus" );
        whoAmIList = JobTestUtil.findIndexedResults( entityManagerFactory, WhoAmI.class, "id", "id01" );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, companyList.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, personList.size() );
        assertEquals( INSTANCES_PER_DATA_TEMPLATE, whoAmIList.size() );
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

        JobExecution execution = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( CompanyGroup.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        .build()
        );
        assertProgress( execution, CompanyGroup.class, INSTANCE_PER_ENTITY_TYPE );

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

        JobExecution execution = JobTestUtil.startJobAndWaitForSuccessNoRetry(
                MassIndexingJob.parameters()
                        .forEntities( CompanyGroup.class )
                        .checkpointInterval( CHECKPOINT_INTERVAL )
                        // For MySQL, this is the only way to get proper scrolling
                        .idFetchSize( Integer.MIN_VALUE )
                        .build()
        );
        assertProgress( execution, CompanyGroup.class, INSTANCE_PER_ENTITY_TYPE );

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
         * which