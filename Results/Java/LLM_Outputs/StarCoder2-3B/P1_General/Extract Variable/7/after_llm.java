package org.hibernate.cache.spi;

import java.io.Serializable;

import org.hibernate.engine.spi.SessionFactoryImplementor;

/**
 * Defines the contract for a cache provider.
 *
 * @author 
 */
public interface CacheProvider {
	/**
	 * Get the cache instance for the given region.
	 *
	 * @param regionName The name of the region to get the cache for.
	 * @param factory The session factory that is using the cache.
	 * @return The cache instance for the given region.
	 */
	public Cache getCache(String regionName, SessionFactoryImplementor factory);

	/**
	 * Get the cache instance for the given region.
	 *
	 * @param regionName The name of the region to get the cache for.
	 * @param factory The session factory that is using the cache.
	 * @param tenantIdentifier The tenant identifier for the cache.
	 * @return The cache instance for the given region.
	 */
	public Cache getCache(String regionName, SessionFactoryImplementor factory, Serializable tenantIdentifier);
}
package org.hibernate.cache.spi;

import java.io.Serializable;

import org.hibernate.engine.spi.SessionFactoryImplementor;

/**
 * Defines the contract for a cache region.
 *
 * @author 
 */
public interface CacheRegion {
	/**
	 * Get the name of the region.
	 *
	 * @return The name of the region.
	 */
	public String getName();

	/**
	 * Get the cache provider for the region.
	 *
	 * @return The cache provider for the region.
	 */
	public CacheProvider getCacheProvider();

	/**
	 * Get the cache instance for the region.
	 *
	 * @param factory The session factory that is using the cache.
	 * @return The cache instance for the region.
	 */
	public Cache getCache(SessionFactoryImplementor factory);

	/**
	 * Get the cache instance for the region.
	 *
	 * @param factory The session factory that is using the cache.
	 * @param tenantIdentifier The tenant identifier for the cache.
	 * @return The cache instance for the region.
	 */
	public Cache getCache(SessionFactoryImplementor factory, Serializable tenantIdentifier);
}
package org.hibernate.cache.spi;

import java.io.Serializable;

import org.hibernate.engine.spi.SessionFactoryImplementor;

/**
 * Defines the contract for a cache.
 *
 * @author 
 */
public interface Cache {
	/**
	 * Get the region that this cache belongs to.
	 *
	 * @return The region that this cache belongs to.
	 */
	public CacheRegion getRegion();

	/**
	 * Get the cache provider that this cache belongs to.
	 *
	 * @return The cache provider that this cache belongs to.
	 */
	public CacheProvider getCacheProvider();

	/**
	 * Get the cache instance for the region.
	 *
	 * @param factory The session factory that is using the cache.
	 * @return The cache instance for the region.
	 */
	public Cache getCache(SessionFactoryImplementor factory);

	/**
	 * Get the cache instance for the region.
	 *
	 * @param factory The session factory that is using the cache.
	 * @param tenantIdentifier The tenant identifier for the cache.
	 * @return The cache instance for the region.
	 */
	public Cache getCache(SessionFactoryImplementor factory, Serializable tenantIdentifier);
}
package org.hibernate.cache.internal;

import java.io.Serializable;

import org.hibernate.cache.spi.CacheProvider;

/**
 * Defines the contract for a cache provider.
 *
 * @author 
 */
public class CacheProviderImpl implements CacheProvider {
	private final CacheProvider delegate;

	public CacheProviderImpl(CacheProvider delegate) {
		this.delegate = delegate;
	}

	public Cache getCache(String regionName, org.hibernate.engine.spi.SessionFactoryImplementor factory) {
		return delegate.getCache(regionName, factory);
	}

	public Cache getCache(String regionName, org.hibernate.engine.spi.SessionFactoryImplementor factory, Serializable tenantIdentifier) {
		return delegate.getCache(regionName, factory, tenantIdentifier);
	}
}
package org.hibernate.cache.internal;

import java.io.Serializable;

import org.hibernate.cache.spi.Cache;
import org.hibernate.cache.spi.CacheProvider;

/**
 * Defines the contract for a cache.
 *
 * @author 
 */
public class CacheImpl implements Cache {
	private final Cache delegate;

	public CacheImpl(Cache delegate) {
		this.delegate = delegate;
	}

	public CacheRegion getRegion() {
		return delegate.getRegion();
	}

	public CacheProvider getCacheProvider() {
		return delegate.getCacheProvider();
	}

	public Cache getCache(org.hibernate.engine.spi.SessionFactoryImplementor factory) {
		return delegate.getCache(factory);
	}

	public Cache getCache(org.hibernate.engine.spi.SessionFactoryImplementor factory, Serializable tenantIdentifier) {
		return delegate.getCache(factory, tenantIdentifier);
	}
}