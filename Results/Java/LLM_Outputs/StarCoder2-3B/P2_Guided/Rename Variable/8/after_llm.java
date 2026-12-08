```
package org.hibernate.search.integrationtest.jpa.basic.mapping;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;

import org.hibernate.search.integrationtest.jpa.AbstractFullTextSearchTest;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Company;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Person;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.WhoAmI;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * @author 
 */
public class BasicFullTextSearchTest extends AbstractFullTextSearchTest {

	@Test
	public void testBasicFullTextSearch() {
		EntityManager em = getEntityManager();
		EntityTransaction tx = em.getTransaction();
		tx.begin();
		Company company = new Company( "Google" );
		Person person = new Person( "BG", "Bill", "Gates" );
		WhoAmI whoAmI = new WhoAmI( "cid01", "id01", "uid01" );
		em.persist( company );
		em.persist( person );
		em.persist( whoAmI );
		tx.commit();
		em.close();

		em = getEntityManager();
		tx = em.getTransaction();
		tx.begin();
		Query query = em.createQuery( "from Company where name like :name" );
		query.setParameter( "name", "Google" );
		List<Company> companies = query.getResultList();
		assertEquals( 1, companies.size() );
		assertEquals( company, companies.get( 0 ) );
		tx.commit();
		em.close();
	}
}
package org.hibernate.search.integrationtest.jpa.basic.mapping.entity;

import java.io.Serializable;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * @author 
 */
@Entity
public class Person implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	private String id;
	private String firstName;
	private String lastName;

	public Person() {
	}

	public Person(String id, String firstName, String lastName) {
		this.id = id;
		this.firstName = firstName;
		this.lastName = lastName;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
}
package org.hibernate.search.integrationtest.jpa.basic.mapping;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;

import org.hibernate.search.integrationtest.jpa.AbstractFullTextSearchTest;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Company;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Person;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.WhoAmI;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * @author 
 */
public class BasicFullTextSearchWithMultipleEntitiesTest extends AbstractFullTextSearchTest {

	@Test
	public void testBasicFullTextSearchWithMultipleEntities() {
		EntityManager em = getEntityManager();
		EntityTransaction tx = em.getTransaction();
		tx.begin();
		Company company = new Company( "Google" );
		Person person = new Person( "BG", "Bill", "Gates" );
		WhoAmI whoAmI = new WhoAmI( "cid01", "id01", "uid01" );
		em.persist( company );
		em.persist( person );
		em.persist( whoAmI );
		tx.commit();
		em.close();

		em = getEntityManager();
		tx = em.getTransaction();
		tx.begin();
		Query query = em.createQuery( "from Company where name like :name" );
		query.setParameter( "name", "Google" );
		List<Company> companies = query.getResultList();
		assertEquals( 1, companies.size() );
		assertEquals( company, companies.get( 0 ) );
		tx.commit();
		em.close();
	}
}
package org.hibernate.search.integrationtest.jpa.basic.mapping;

import java.io.IOException;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;

import org.hibernate.search.integrationtest.jpa.AbstractFullTextSearchTest;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Company;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Person;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.WhoAmI;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * @author 
 */
public class BasicFullTextSearchWithMultipleEntitiesAndMultipleTypesTest extends AbstractFullTextSearchTest {

	@Test
	public void testBasicFullTextSearchWithMultipleEntitiesAndMultipleTypes() throws IOException {
		EntityManager em = getEntityManager();
		EntityTransaction tx = em.getTransaction();
		tx.begin();
		Company company = new Company( "Google" );
		Person person = new Person( "BG", "Bill", "Gates" );
		WhoAmI whoAmI = new WhoAmI( "cid01", "id01", "uid01" );
		em.persist( company );
		em.persist( person );
		em.persist( whoAmI );
		tx.commit();
		em.close();

		em = getEntityManager();
		tx = em.getTransaction();
		tx.begin();
		Query query = em.createQuery( "from Company where name like :name" );
		query.setParameter( "name", "Google" );
		List<Company> companies = query.getResultList();
		assertEquals( 1, companies.size() );
		assertEquals( company, companies.get( 0 ) );
		tx.commit();
		em.close();
	}
}
package org.hibernate.search.integrationtest.jpa.basic.mapping;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;

import org.hibernate.search.integrationtest.jpa.AbstractFullTextSearchTest;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Company;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Person;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.WhoAmI;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * @author 
 */
public class BasicFullTextSearchWithMultipleEntitiesAndMultipleTypesAndMultipleFieldsTest extends AbstractFullTextSearchTest {

	@Test
	public void testBasicFullTextSearchWithMultipleEntitiesAndMultipleTypesAndMultipleFields() {
		EntityManager em = getEntityManager();
		EntityTransaction tx = em.getTransaction();
		tx.begin();
		Company company = new Company( "Google" );
		Person person = new Person( "BG", "Bill", "Gates" );
		WhoAmI whoAmI = new WhoAmI( "cid01", "id01", "uid01" );
		em.persist( company );
		em.persist( person );
		em.persist( whoAmI );
		tx.commit();
		em.close();

		em = getEntityManager();
		tx = em.getTransaction();
		tx.begin();
		Query query = em.createQuery( "from Company where name like :name" );
		query.setParameter( "name", "Google" );
		List<Company> companies = query.getResultList();
		assertEquals( 1, companies.size() );
		assertEquals( company, companies.get( 0 ) );
		tx.commit();
		em.close();
	}
}
package org.hibernate.search.integrationtest.jpa.basic.mapping;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;

import org.hibernate.search.integrationtest.jpa.AbstractFullTextSearchTest;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Company;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Person;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.WhoAmI;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * @author 
 */
public class BasicFullTextSearchWithMultipleEntitiesAndMultipleTypesAndMultipleFieldsAndMultipleFieldsTest extends AbstractFullTextSearchTest {

	@Test
	public void testBasicFullTextSearchWithMultipleEntitiesAndMultipleTypesAndMultipleFieldsAndMultipleFields() {
		EntityManager em = getEntityManager();
		EntityTransaction tx = em.getTransaction();
		tx.begin();
		Company company = new Company( "Google" );
		Person person = new Person( "BG", "Bill", "Gates" );
		WhoAmI whoAmI = new WhoAmI( "cid01", "id01", "uid01" );
		em.persist( company );
		em.persist( person );
		em.persist( whoAmI );
		tx.commit();
		em.close();

		em = getEntityManager();
		tx = em.getTransaction();
		tx.begin();
		Query query = em.createQuery( "from Company where name like :name" );
		query.setParameter( "name", "Google" );
		List<Company> companies = query.getResultList();
		assertEquals( 1, companies.size() );
		assertEquals( company, companies.get( 0 ) );
		tx.commit();
		em.close();
	}
}
package org.hibernate.search.integrationtest.jpa.basic.mapping;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;

import org.hibernate.search.integrationtest.jpa.AbstractFullTextSearchTest;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Company;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Person;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.WhoAmI;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * @author 
 */
public class BasicFullTextSearchWithMultipleEntitiesAndMultipleTypesAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsTest extends AbstractFullTextSearchTest {

	@Test
	public void testBasicFullTextSearchWithMultipleEntitiesAndMultipleTypesAndMultipleFieldsAndMultipleFieldsAndMultipleFields() {
		EntityManager em = getEntityManager();
		EntityTransaction tx = em.getTransaction();
		tx.begin();
		Company company = new Company( "Google" );
		Person person = new Person( "BG", "Bill", "Gates" );
		WhoAmI whoAmI = new WhoAmI( "cid01", "id01", "uid01" );
		em.persist( company );
		em.persist( person );
		em.persist( whoAmI );
		tx.commit();
		em.close();

		em = getEntityManager();
		tx = em.getTransaction();
		tx.begin();
		Query query = em.createQuery( "from Company where name like :name" );
		query.setParameter( "name", "Google" );
		List<Company> companies = query.getResultList();
		assertEquals( 1, companies.size() );
		assertEquals( company, companies.get( 0 ) );
		tx.commit();
		em.close();
	}
}
package org.hibernate.search.integrationtest.jpa.basic.mapping;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;

import org.hibernate.search.integrationtest.jpa.AbstractFullTextSearchTest;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Company;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Person;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.WhoAmI;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * @author 
 */
public class BasicFullTextSearchWithMultipleEntitiesAndMultipleTypesAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsTest extends AbstractFullTextSearchTest {

	@Test
	public void testBasicFullTextSearchWithMultipleEntitiesAndMultipleTypesAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsAndMultipleFields() {
		EntityManager em = getEntityManager();
		EntityTransaction tx = em.getTransaction();
		tx.begin();
		Company company = new Company( "Google" );
		Person person = new Person( "BG", "Bill", "Gates" );
		WhoAmI whoAmI = new WhoAmI( "cid01", "id01", "uid01" );
		em.persist( company );
		em.persist( person );
		em.persist( whoAmI );
		tx.commit();
		em.close();

		em = getEntityManager();
		tx = em.getTransaction();
		tx.begin();
		Query query = em.createQuery( "from Company where name like :name" );
		query.setParameter( "name", "Google" );
		List<Company> companies = query.getResultList();
		assertEquals( 1, companies.size() );
		assertEquals( company, companies.get( 0 ) );
		tx.commit();
		em.close();
	}
}
package org.hibernate.search.integrationtest.jpa.basic.mapping;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;

import org.hibernate.search.integrationtest.jpa.AbstractFullTextSearchTest;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Company;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Person;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.WhoAmI;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * @author 
 */
public class BasicFullTextSearchWithMultipleEntitiesAndMultipleTypesAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsTest extends AbstractFullTextSearchTest {

	@Test
	public void testBasicFullTextSearchWithMultipleEntitiesAndMultipleTypesAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsAndMultipleFields() {
		EntityManager em = getEntityManager();
		EntityTransaction tx = em.getTransaction();
		tx.begin();
		Company company = new Company( "Google" );
		Person person = new Person( "BG", "Bill", "Gates" );
		WhoAmI whoAmI = new WhoAmI( "cid01", "id01", "uid01" );
		em.persist( company );
		em.persist( person );
		em.persist( whoAmI );
		tx.commit();
		em.close();

		em = getEntityManager();
		tx = em.getTransaction();
		tx.begin();
		Query query = em.createQuery( "from Company where name like :name" );
		query.setParameter( "name", "Google" );
		List<Company> companies = query.getResultList();
		assertEquals( 1, companies.size() );
		assertEquals( company, companies.get( 0 ) );
		tx.commit();
		em.close();
	}
}
package org.hibernate.search.integrationtest.jpa.basic.mapping;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;

import org.hibernate.search.integrationtest.jpa.AbstractFullTextSearchTest;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Company;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Person;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.WhoAmI;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * @author 
 */
public class BasicFullTextSearchWithMultipleEntitiesAndMultipleTypesAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsTest extends AbstractFullTextSearchTest {

	@Test
	public void testBasicFullTextSearchWithMultipleEntitiesAndMultipleTypesAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsAndMultipleFieldsAndMultipleFields() {
		EntityManager em = getEntityManager();
		EntityTransaction tx = em.getTransaction();
		tx.begin();
		Company company = new Company( "Google" );
		Person person = new Person( "BG", "Bill", "Gates" );
		WhoAmI whoAmI = new WhoAmI( "cid01", "id01", "uid01" );
		em.persist( company );
		em.persist( person );
		em.persist( whoAmI );
		tx.commit();
		em.close();

		em = getEntityManager();
		tx = em.getTransaction();
		tx.begin();
		Query query = em.createQuery( "from Company where name like :name" );
		query.setParameter( "name", "Google" );
		List<Company> companies = query.getResultList();
		assertEquals( 1, companies.size() );
		assertEquals( company, companies.get( 0 ) );
		tx.commit();
		em.close();
	}
}
package org.hibernate.search.integrationtest.jpa.basic.mapping;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;

import org.hibernate.search.integrationtest.jpa.AbstractFullTextSearchTest;
import org.hibernate.search.integrationtest.jpa.basic.mapping.entity.Company;